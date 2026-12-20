package com.example.engine

/**
 * Raw item extracted from a menu/receipt line or spoken voice note.
 */
data class ParsedLineItem(
    val label: String,
    val amount: Double,
    val currencyCode: String,
    val rawLine: String
)

/**
 * Pure Kotlin multi-currency regex price parser & voice expense parser.
 * Handles US decimals (12.50), EU comma decimals (12,50), Japanese/Korean integer prices (¥1,200),
 * and filters common non-price numbers (dates, phone numbers, table numbers).
 */
object PriceParser {

    private val symbolToCurrency = mapOf(
        "$" to "USD",
        "US$" to "USD",
        "C$" to "CAD",
        "A$" to "AUD",
        "S$" to "SGD",
        "MX$" to "MXN",
        "€" to "EUR",
        "£" to "GBP",
        "¥" to "JPY",
        "￥" to "JPY",
        "₹" to "INR",
        "₩" to "KRW",
        "฿" to "THB"
    )

    private val wordToCurrency = mapOf(
        "usd" to "USD", "dollar" to "USD", "dollars" to "USD", "bucks" to "USD",
        "eur" to "EUR", "euro" to "EUR", "euros" to "EUR",
        "gbp" to "GBP", "pound" to "GBP", "pounds" to "GBP",
        "jpy" to "JPY", "yen" to "JPY",
        "inr" to "INR", "rupee" to "INR", "rupees" to "INR",
        "cad" to "CAD",
        "aud" to "AUD",
        "chf" to "CHF", "franc" to "CHF", "francs" to "CHF",
        "krw" to "KRW", "won" to "KRW",
        "thb" to "THB", "baht" to "THB",
        "mxn" to "MXN", "peso" to "MXN", "pesos" to "MXN",
        "sgd" to "SGD"
    )

    // Matches: €12.50, $14, ¥1,200, 12,50 €, 18.00 EUR, CHF 24.50, etc.
    private val prefixPriceRegex = Regex(
        """(?i)(US\$|MX\$|C\$|A\$|S\$|[\$€£¥￥₹₩฿]|USD|EUR|GBP|JPY|INR|CAD|AUD|CHF|KRW|THB|MXN|SGD)\s*([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)"""
    )
    private val suffixPriceRegex = Regex(
        """(?i)([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)\s*([\$€£¥￥₹₩฿]|USD|EUR|GBP|JPY|INR|CAD|AUD|CHF|KRW|THB|MXN|SGD)\b"""
    )
    private val trailingDecimalPriceRegex = Regex(
        """(?<!\d)([0-9]{1,5}[.,][0-9]{2})(?!\d)"""
    )
    private val dateLikeRegex = Regex("""\b\d{1,4}[/-]\d{1,2}[/-]\d{1,4}\b""")
    private val phoneLikeRegex = Regex("""\d{3,}[-.\s]\d{3,}[-.\s]\d{2,}""")

    /**
     * Extracts structured item-price pairs from multi-line OCR text.
     */
    fun parseMenuText(rawText: String, fallbackCurrency: String): List<ParsedLineItem> {
        val results = mutableListOf<ParsedLineItem>()
        val lines = rawText
            .lines()
            .map { it.trim() }
            .filter { it.length >= 2 }

        for (i in lines.indices) {
            val line = lines[i]
            if (phoneLikeRegex.containsMatchIn(line) || dateLikeRegex.containsMatchIn(line)) continue

            val extracted = extractPriceFromLine(line, fallbackCurrency)
            if (extracted != null) {
                val (amount, currency, matchedSpan) = extracted
                if (amount <= 0.0 || amount > 1_000_000.0) continue

                var label = line.replace(matchedSpan, " ")
                    .replace(Regex("""[._·•\-]{2,}"""), " ")
                    .replace(Regex("""\s+"""), " ")
                    .trim(' ', '-', ':', '•', '.')

                // If price sits alone on its own column line, borrow the preceding line as its label
                if (label.length < 2 && i > 0) {
                    val prev = lines[i - 1]
                    if (extractPriceFromLine(prev, fallbackCurrency) == null && prev.length in 2..48) {
                        label = prev.trim()
                    }
                }
                if (label.isEmpty()) label = "Item"

                results.add(
                    ParsedLineItem(
                        label = label.take(64),
                        amount = amount,
                        currencyCode = currency,
                        rawLine = line
                    )
                )
            }
        }
        return results
    }

    /**
     * Parses short spoken phrases such as:
     * - "15 dollars lunch"
     * - "ramen 1200 yen"
     * - "coffee €4.50"
     * - "20 taxi"
     */
    fun parseVoiceExpense(transcript: String, defaultCurrency: String): ParsedLineItem? {
        val clean = transcript.trim()
        if (clean.isEmpty()) return null

        // Check symbol/code price first
        val structured = extractPriceFromLine(clean, defaultCurrency)
        if (structured != null) {
            val (amount, currency, span) = structured
            val title = clean.replace(span, " ")
                .replace(Regex("""(?i)\b(spent|paid|logged|add|log|for|on|a|an|the)\b"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .replaceFirstChar { it.uppercase() }
                .ifEmpty { "Voice expense" }
            return ParsedLineItem(title, amount, currency, clean)
        }

        // Check spoken number + optional currency word
        val numRegex = Regex("""([0-9]+(?:[.,][0-9]{1,2})?)""")
        val numMatch = numRegex.find(clean) ?: return null
        val amount = normalizeNumber(numMatch.groupValues[1]) ?: return null
        if (amount <= 0.0) return null

        var detectedCurrency = defaultCurrency.uppercase()
        val tokens = clean.lowercase().split(Regex("""\s+"""))
        var matchedCurrencyWord: String? = null
        for (token in tokens) {
            val stripped = token.trim(',', '.', '!', '?')
            val mapped = wordToCurrency[stripped]
            if (mapped != null) {
                detectedCurrency = mapped
                matchedCurrencyWord = stripped
                break
            }
        }

        var label = clean.replace(numMatch.value, " ")
        if (matchedCurrencyWord != null) {
            label = label.replace(Regex("""(?i)\b$matchedCurrencyWord\b"""), " ")
        }
        label = label
            .replace(Regex("""(?i)\b(spent|paid|logged|add|log|for|on|a|an|the)\b"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .replaceFirstChar { it.uppercase() }
            .ifEmpty { "Voice expense" }

        return ParsedLineItem(label, amount, detectedCurrency, clean)
    }

    private fun extractPriceFromLine(
        line: String,
        fallbackCurrency: String
    ): Triple<Double, String, String>? {
        prefixPriceRegex.find(line)?.let { match ->
            val token = match.groupValues[1]
            val number = normalizeNumber(match.groupValues[2]) ?: return@let
            val currency = resolveCurrencyToken(token) ?: fallbackCurrency
            return Triple(number, currency, match.value)
        }
        suffixPriceRegex.find(line)?.let { match ->
            val number = normalizeNumber(match.groupValues[1]) ?: return@let
            val token = match.groupValues[2]
            val currency = resolveCurrencyToken(token) ?: fallbackCurrency
            return Triple(number, currency, match.value)
        }
        trailingDecimalPriceRegex.findAll(line).lastOrNull()?.let { match ->
            val number = normalizeNumber(match.groupValues[1]) ?: return@let
            return Triple(number, fallbackCurrency.uppercase(), match.value)
        }
        return null
    }

    private fun resolveCurrencyToken(token: String): String? {
        symbolToCurrency[token]?.let { return it }
        symbolToCurrency[token.uppercase()]?.let { return it }
        return wordToCurrency[token.lowercase()]
    }

    /**
     * Converts either US ("1,234.50") or European ("1.234,50" / "12,50") number strings to Double.
     */
    internal fun normalizeNumber(raw: String): Double? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return null
        val lastComma = cleaned.lastIndexOf(',')
        val lastDot = cleaned.lastIndexOf('.')

        val normalized = when {
            lastComma > lastDot && lastDot >= 0 -> {
                // European thousands '.' and decimal ','
                cleaned.replace(".", "").replace(",", ".")
            }
            lastDot > lastComma && lastComma >= 0 -> {
                // US thousands ',' and decimal '.'
                cleaned.replace(",", "")
            }
            lastComma >= 0 -> {
                val afterComma = cleaned.length - lastComma - 1
                if (afterComma == 2 || afterComma == 1) {
                    cleaned.replace(",", ".")
                } else {
                    cleaned.replace(",", "")
                }
            }
            else -> cleaned
        }
        return normalized.toDoubleOrNull()
    }
}
