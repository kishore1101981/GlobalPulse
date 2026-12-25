package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.random.Random

/**
 * The five thumb-reachable glass modes of QuickPocket's unified workspace.
 */
enum class AppMode(val routeKey: String) {
    FLIGHTS("flights"),
    LIVE_MAP("live_map"),
    TIME("time"),
    CONVERT("convert"),
    TRANSLATE("translate"),
    SETTINGS("settings");

    companion object {
        fun fromKey(key: String?): AppMode =
            entries.firstOrNull { it.routeKey.equals(key, ignoreCase = true) } ?: FLIGHTS
    }
}

/**
 * Lightweight expense category used for visual scanning and quick icons.
 */
enum class ExpenseCategory(val label: String) {
    FOOD("Food"),
    COFFEE("Coffee"),
    TRANSIT("Transit"),
    STAY("Stay"),
    SHOPPING("Shopping"),
    OTHER("Other")
}

/**
 * Registered contact details required when a new member joins a group,
 * used for month-end PDF/Excel Email & WhatsApp report distribution.
 */
data class MemberContact(
    val name: String,
    val email: String = "",
    val whatsapp: String = ""
) {
    val hasValidEmail: Boolean
        get() = MemberContactCodec.isValidEmail(email)

    val hasValidWhatsApp: Boolean
        get() = MemberContactCodec.isValidWhatsApp(whatsapp)
}

/**
 * Lightweight zero-dependency JSON codec and validator for MemberContact lists.
 */
object MemberContactCodec {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean =
        EMAIL_REGEX.matches(email.trim())

    fun normalizeWhatsAppDigits(raw: String): String =
        raw.filter { it.isDigit() }

    fun isValidWhatsApp(raw: String): Boolean =
        normalizeWhatsAppDigits(raw).length in 8..15

    fun encode(contacts: List<MemberContact>): String {
        val sb = StringBuilder("[")
        contacts.forEachIndexed { index, contact ->
            if (index > 0) sb.append(",")
            sb.append("{")
                .append("\"name\":\"").append(escapeJson(contact.name.trim())).append("\",")
                .append("\"email\":\"").append(escapeJson(contact.email.trim())).append("\",")
                .append("\"whatsapp\":\"").append(escapeJson(normalizeWhatsAppDigits(contact.whatsapp))).append("\"")
                .append("}")
        }
        sb.append("]")
        return sb.toString()
    }

    fun decode(rawJson: String): List<MemberContact> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || trimmed == "[]") return emptyList()
        val results = mutableListOf<MemberContact>()
        val objRegex = Regex("\\{([^{}]*)\\}")
        val pairRegex = Regex("\"(name|email|whatsapp)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
        for (match in objRegex.findAll(trimmed)) {
            val fields = mutableMapOf<String, String>()
            for (pair in pairRegex.findAll(match.groupValues[1])) {
                fields[pair.groupValues[1]] = unescapeJson(pair.groupValues[2])
            }
            val name = fields["name"].orEmpty().trim()
            if (name.isNotEmpty()) {
                results.add(
                    MemberContact(
                        name = name,
                        email = fields["email"].orEmpty().trim(),
                        whatsapp = fields["whatsapp"].orEmpty().trim()
                    )
                )
            }
        }
        return results
    }

    private fun escapeJson(value: String): String = buildString {
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun unescapeJson(value: String): String = buildString {
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (value[i + 1]) {
                    '\\' -> append('\\')
                    '"' -> append('"')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    else -> append(value[i + 1])
                }
                i += 2
            } else {
                append(ch)
                i += 1
            }
        }
    }
}

/**
 * Represents either a Personal ("Self") expense tracker or a shared Friends Group tracker
 * inspired by Splitwise, Settle Up, and Wexpense.
 */
@Entity(tableName = "expense_groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String = "🧳",
    /** True for solo personal trackers (Self mode), false for friend/roommate groups. */
    val isPersonal: Boolean = false,
    val currency: String = CurrencyMeta.DEFAULT_HOME_CURRENCY,
    /** Comma-separated members list (e.g., "You,Aarav,Priya"). */
    val membersCsv: String = "You",
    /** JSON array of MemberContact records storing registered Email & WhatsApp numbers. */
    val memberContactsJson: String = "[]",
    /** Shareable invite code (e.g., "QP-7K4M") used for joining groups offline. */
    val joinCode: String = GroupInviteCodec.generateCode(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val members: List<String>
        get() = membersCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("You") }

    val memberContacts: List<MemberContact>
        get() {
            val decoded = MemberContactCodec.decode(memberContactsJson)
            return members.map { memberName ->
                decoded.firstOrNull { it.name.equals(memberName, ignoreCase = true) }
                    ?: MemberContact(name = memberName)
            }
        }

    fun contactFor(name: String): MemberContact? =
        MemberContactCodec.decode(memberContactsJson)
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
}

/**
 * Local Room entity representing a logged expense inside a Personal tracker or shared Group.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    /** Links this expense to a GroupEntity tracker (personal or shared group). */
    val groupId: Long = 1L,
    val title: String,
    /** Amount normalized into the tracker's / user's home currency for daily totals & settlements. */
    val homeAmount: Double,
    val homeCurrency: String,
    /** Original foreign amount if logged from Convert, Scan, or voice parsing. */
    val originalAmount: Double = homeAmount,
    val originalCurrency: String = homeCurrency,
    val category: String = ExpenseCategory.OTHER.name,
    /** Who fronted the bill (matches an entry in the group members list). */
    val paidBy: String = "You",
    /** Comma-separated list of participant names when split. Empty means personal only. */
    val splitWithCsv: String = "",
    val isSplit: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val participants: List<String>
        get() = splitWithCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

/**
 * Represents a currency supported by QuickPocket's real-time & cached FX table.
 * Default home currency is INR (₹).
 */
data class CurrencyMeta(
    val code: String,
    val symbol: String,
    val name: String,
    val flag: String,
    val defaultUsdRate: Double,
    val country: String = "",
    val centralBank: String = "",
    val subunit: String = "100 Cents",
    val commonNotes: String = ""
) {
    companion object {
        const val DEFAULT_HOME_CURRENCY = "INR"
        const val DEFAULT_FOREIGN_CURRENCY = "USD"

        val supported: List<CurrencyMeta> = listOf(
            CurrencyMeta("INR", "₹", "Indian Rupee", "🇮🇳", 84.9, "India", "Reserve Bank of India (RBI)", "100 Paise", "₹10, ₹20, ₹50, ₹100, ₹200, ₹500"),
            CurrencyMeta("USD", "$", "US Dollar", "🇺🇸", 1.0, "United States", "Federal Reserve", "100 Cents", "$1, $5, $10, $20, $50, $100"),
            CurrencyMeta("EUR", "€", "Euro", "🇪🇺", 0.92, "Eurozone (20 countries)", "European Central Bank (ECB)", "100 Euro Cents", "€5, €10, €20, €50, €100, €200"),
            CurrencyMeta("GBP", "£", "British Pound", "🇬🇧", 0.79, "United Kingdom", "Bank of England", "100 Pence", "£5, £10, £20, £50"),
            CurrencyMeta("AED", "AED", "UAE Dirham", "🇦🇪", 3.67, "United Arab Emirates", "Central Bank of the UAE", "100 Fils", "5, 10, 20, 50, 100, 200, 500, 1000"),
            CurrencyMeta("SGD", "S$", "Singapore Dollar", "🇸🇬", 1.34, "Singapore", "Monetary Authority of Singapore", "100 Cents", "S$2, S$5, S$10, S$50, S$100"),
            CurrencyMeta("JPY", "¥", "Japanese Yen", "🇯🇵", 154.0, "Japan", "Bank of Japan (BoJ)", "No active subunit", "¥1000, ¥2000, ¥5000, ¥10000"),
            CurrencyMeta("THB", "฿", "Thai Baht", "🇹🇭", 34.4, "Thailand", "Bank of Thailand", "100 Satang", "฿20, ฿50, ฿100, ฿500, ฿1000"),
            CurrencyMeta("MYR", "RM", "Malaysian Ringgit", "🇲🇾", 4.45, "Malaysia", "Bank Negara Malaysia", "100 Sen", "RM1, RM5, RM10, RM20, RM50, RM100"),
            CurrencyMeta("IDR", "Rp", "Indonesian Rupiah", "🇮🇩", 16200.0, "Indonesia", "Bank Indonesia", "100 Sen (unused)", "Rp2000, Rp5000, Rp10000, Rp50000, Rp100000"),
            CurrencyMeta("VND", "₫", "Vietnamese Dong", "🇻🇳", 25400.0, "Vietnam", "State Bank of Vietnam", "10 Hào (unused)", "₫10k, ₫20k, ₫50k, ₫100k, ₫200k, ₫500k"),
            CurrencyMeta("PHP", "₱", "Philippine Peso", "🇵🇭", 58.6, "Philippines", "Bangko Sentral ng Pilipinas", "100 Sentimo", "₱20, ₱50, ₱100, ₱200, ₱500, ₱1000"),
            CurrencyMeta("LKR", "Rs", "Sri Lankan Rupee", "🇱🇰", 295.0, "Sri Lanka", "Central Bank of Sri Lanka", "100 Cents", "Rs20, Rs50, Rs100, Rs500, Rs1000, Rs5000"),
            CurrencyMeta("NPR", "रू", "Nepalese Rupee", "🇳🇵", 135.8, "Nepal", "Nepal Rastra Bank", "100 Paisa", "Rs10, Rs20, Rs50, Rs100, Rs500, Rs1000"),
            CurrencyMeta("BDT", "৳", "Bangladeshi Taka", "🇧🇩", 119.5, "Bangladesh", "Bangladesh Bank", "100 Poisha", "৳10, ৳20, ৳50, ৳100, ৳500, ৳1000"),
            CurrencyMeta("PKR", "Rs", "Pakistani Rupee", "🇵🇰", 278.0, "Pakistan", "State Bank of Pakistan", "100 Paisa", "Rs20, Rs50, Rs100, Rs500, Rs1000, Rs5000"),
            CurrencyMeta("CNY", "¥", "Chinese Yuan", "🇨🇳", 7.28, "China", "People's Bank of China", "10 Jiao / 100 Fen", "¥1, ¥5, ¥10, ¥20, ¥50, ¥100"),
            CurrencyMeta("HKD", "HK$", "Hong Kong Dollar", "🇭🇰", 7.78, "Hong Kong", "HK Monetary Authority", "100 Cents", "HK$20, HK$50, HK$100, HK$500, HK$1000"),
            CurrencyMeta("TWD", "NT$", "New Taiwan Dollar", "🇹🇼", 32.7, "Taiwan", "Central Bank of ROC", "100 Cents", "NT$100, NT$200, NT$500, NT$1000"),
            CurrencyMeta("KRW", "₩", "Korean Won", "🇰🇷", 1390.0, "South Korea", "Bank of Korea", "100 Jeon (unused)", "₩1000, ₩5000, ₩10000, ₩50000"),
            CurrencyMeta("AUD", "A$", "Australian Dollar", "🇦🇺", 1.53, "Australia", "Reserve Bank of Australia", "100 Cents", "A$5, A$10, A$20, A$50, A$100"),
            CurrencyMeta("NZD", "NZ$", "New Zealand Dollar", "🇳🇿", 1.75, "New Zealand", "Reserve Bank of NZ", "100 Cents", "NZ$5, NZ$10, NZ$20, NZ$50, NZ$100"),
            CurrencyMeta("CAD", "C$", "Canadian Dollar", "🇨🇦", 1.39, "Canada", "Bank of Canada", "100 Cents", "C$5, C$10, C$20, C$50, C$100"),
            CurrencyMeta("CHF", "CHF", "Swiss Franc", "🇨🇭", 0.88, "Switzerland & Liechtenstein", "Swiss National Bank", "100 Rappen", "10, 20, 50, 100, 200, 1000 CHF"),
            CurrencyMeta("SAR", "SAR", "Saudi Riyal", "🇸🇦", 3.75, "Saudi Arabia", "Saudi Central Bank (SAMA)", "100 Halala", "5, 10, 50, 100, 200, 500 SAR"),
            CurrencyMeta("QAR", "QAR", "Qatari Riyal", "🇶🇦", 3.64, "Qatar", "Qatar Central Bank", "100 Dirham", "1, 5, 10, 50, 100, 200, 500 QAR"),
            CurrencyMeta("KWD", "KD", "Kuwaiti Dinar", "🇰🇼", 0.308, "Kuwait", "Central Bank of Kuwait", "1000 Fils", "¼, ½, 1, 5, 10, 20 KD"),
            CurrencyMeta("OMR", "OMR", "Omani Rial", "🇴🇲", 0.385, "Oman", "Central Bank of Oman", "1000 Baisa", "½, 1, 5, 10, 20, 50 OMR"),
            CurrencyMeta("ZAR", "R", "South African Rand", "🇿🇦", 18.6, "South Africa", "SA Reserve Bank", "100 Cents", "R10, R20, R50, R100, R200"),
            CurrencyMeta("BRL", "R$", "Brazilian Real", "🇧🇷", 6.1, "Brazil", "Central Bank of Brazil", "100 Centavos", "R$2, R$5, R$10, R$20, R$50, R$100, R$200"),
            CurrencyMeta("MXN", "MX$", "Mexican Peso", "🇲🇽", 20.1, "Mexico", "Bank of Mexico (Banxico)", "100 Centavos", "MX$20, MX$50, MX$100, MX$200, MX$500, MX$1000"),
            CurrencyMeta("TRY", "₺", "Turkish Lira", "🇹🇷", 35.2, "Turkey", "Central Bank of Turkey", "100 Kuruş", "₺5, ₺10, ₺20, ₺50, ₺100, ₺200"),
            CurrencyMeta("SEK", "kr", "Swedish Krona", "🇸🇪", 10.9, "Sweden", "Sveriges Riksbank", "100 Öre", "20, 50, 100, 200, 500, 1000 kr"),
            CurrencyMeta("NOK", "kr", "Norwegian Krone", "🇳🇴", 11.2, "Norway", "Norges Bank", "100 Øre", "50, 100, 200, 500, 1000 kr"),
            CurrencyMeta("DKK", "kr", "Danish Krone", "🇩🇰", 6.9, "Denmark", "Danmarks Nationalbank", "100 Øre", "50, 100, 200, 500, 1000 kr"),
            CurrencyMeta("PLN", "zł", "Polish Zloty", "🇵🇱", 4.08, "Poland", "National Bank of Poland", "100 Groszy", "10, 20, 50, 100, 200, 500 zł"),
            CurrencyMeta("CZK", "Kč", "Czech Koruna", "🇨🇿", 23.8, "Czechia", "Czech National Bank", "100 Haléřů", "100, 200, 500, 1000, 2000, 5000 Kč"),
            CurrencyMeta("HUF", "Ft", "Hungarian Forint", "🇭🇺", 392.0, "Hungary", "Hungarian National Bank", "100 Fillér (unused)", "500, 1000, 2000, 5000, 10000, 20000 Ft"),
            CurrencyMeta("RON", "lei", "Romanian Leu", "🇷🇴", 4.65, "Romania", "National Bank of Romania", "100 Bani", "1, 5, 10, 50, 100, 200, 500 lei"),
            CurrencyMeta("RUB", "₽", "Russian Ruble", "🇷🇺", 101.0, "Russia", "Bank of Russia", "100 Kopeks", "50, 100, 200, 500, 1000, 2000, 5000 ₽"),
            CurrencyMeta("UAH", "₴", "Ukrainian Hryvnia", "🇺🇦", 41.8, "Ukraine", "National Bank of Ukraine", "100 Kopiyok", "20, 50, 100, 200, 500, 1000 ₴"),
            CurrencyMeta("BHD", "BD", "Bahraini Dinar", "🇧🇭", 0.376, "Bahrain", "Central Bank of Bahrain", "1000 Fils", "½, 1, 5, 10, 20 BD"),
            CurrencyMeta("JOD", "JD", "Jordanian Dinar", "🇯🇴", 0.709, "Jordan", "Central Bank of Jordan", "1000 Fils", "1, 5, 10, 20, 50 JD"),
            CurrencyMeta("ILS", "₪", "Israeli New Shekel", "🇮🇱", 3.65, "Israel", "Bank of Israel", "100 Agorot", "₪20, ₪50, ₪100, ₪200"),
            CurrencyMeta("EGP", "E£", "Egyptian Pound", "🇪🇬", 50.8, "Egypt", "Central Bank of Egypt", "100 Piastres", "5, 10, 20, 50, 100, 200 E£"),
            CurrencyMeta("MAD", "MAD", "Moroccan Dirham", "🇲🇦", 10.0, "Morocco", "Bank Al-Maghrib", "100 Santimat", "20, 50, 100, 200 MAD"),
            CurrencyMeta("KES", "KSh", "Kenyan Shilling", "🇰🇪", 129.0, "Kenya", "Central Bank of Kenya", "100 Cents", "50, 100, 200, 500, 1000 KSh"),
            CurrencyMeta("NGN", "₦", "Nigerian Naira", "🇳🇬", 1550.0, "Nigeria", "Central Bank of Nigeria", "100 Kobo", "₦50, ₦100, ₦200, ₦500, ₦1000"),
            CurrencyMeta("MUR", "Rs", "Mauritian Rupee", "🇲🇺", 46.5, "Mauritius", "Bank of Mauritius", "100 Cents", "25, 50, 100, 200, 500, 1000, 2000 Rs"),
            CurrencyMeta("MVR", "Rf", "Maldivian Rufiyaa", "🇲🇻", 15.4, "Maldives", "Maldives Monetary Authority", "100 Laari", "5, 10, 20, 50, 100, 500, 1000 Rf"),
            CurrencyMeta("KZT", "₸", "Kazakhstani Tenge", "🇰🇿", 522.0, "Kazakhstan", "National Bank of Kazakhstan", "100 Tiyn", "500, 1000, 2000, 5000, 10000, 20000 ₸"),
            CurrencyMeta("CLP", "CLP$", "Chilean Peso", "🇨🇱", 990.0, "Chile", "Central Bank of Chile", "100 Centavos (unused)", "1000, 2000, 5000, 10000, 20000 CLP$"),
            CurrencyMeta("COP", "COL$", "Colombian Peso", "🇨🇴", 4350.0, "Colombia", "Bank of the Republic", "100 Centavos (unused)", "2k, 5k, 10k, 20k, 50k, 100k COL$"),
            CurrencyMeta("PEN", "S/", "Peruvian Sol", "🇵🇪", 3.74, "Peru", "Central Reserve Bank of Peru", "100 Céntimos", "S/10, S/20, S/50, S/100, S/200"),
            CurrencyMeta("ARS", "AR$", "Argentine Peso", "🇦🇷", 1020.0, "Argentina", "Central Bank of Argentina", "100 Centavos", "1000, 2000, 10000, 20000 AR$")
        )

        fun byCode(code: String): CurrencyMeta =
            supported.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: supported.first()

        val defaultRatesFromUsd: Map<String, Double> =
            supported.associate { it.code to it.defaultUsdRate }
    }
}

/**
 * Encodes and parses shareable group invite codes & offline payloads
 * (format: "QP1|name|currency|member1,member2|CODE|emoji").
 */
object GroupInviteCodec {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateCode(): String {
        val suffix = (1..4).map { ALPHABET[Random.nextInt(ALPHABET.length)] }.joinToString("")
        return "QP-$suffix"
    }

    fun encodeInvite(group: GroupEntity): String {
        val safeName = group.name.replace("|", " ").trim()
        val safeMembers = group.members.joinToString(",")
        return "QP1|$safeName|${group.currency}|$safeMembers|${group.joinCode}|${group.emoji}"
    }

    const val JOIN_LINK_BASE = "https://worldpulse.app/join?code="

    fun buildJoinLink(group: GroupEntity): String {
        val encoded = java.net.URLEncoder.encode(encodeInvite(group), "UTF-8")
        return "$JOIN_LINK_BASE$encoded"
    }

    fun parseJoinInput(rawInput: String, fallbackCurrency: String): GroupEntity? {
        var clean = rawInput.trim()
        if (clean.isEmpty()) return null

        // Unwrap shareable https://worldpulse.app/join?code=... or quickpocket://join?code=... links
        if (clean.startsWith("http://", ignoreCase = true) ||
            clean.startsWith("https://", ignoreCase = true) ||
            clean.startsWith("quickpocket://", ignoreCase = true)
        ) {
            val queryPart = clean.substringAfter("?", "")
            val codeParam = queryPart.split("&")
                .firstOrNull { it.startsWith("code=", ignoreCase = true) }
                ?.substringAfter("=")
                .orEmpty()
            if (codeParam.isNotEmpty()) {
                clean = runCatching { java.net.URLDecoder.decode(codeParam, "UTF-8") }
                    .getOrDefault(codeParam)
                    .trim()
            }
        }

        // Full shareable payload pasted from friend's message or QR scan
        if (clean.startsWith("QP1|")) {
            val parts = clean.split("|")
            if (parts.size >= 5) {
                val name = parts[1].trim().ifEmpty { "Joined Group" }
                val currency = parts[2].trim().uppercase().ifEmpty { fallbackCurrency }
                val parsedMembers = parts[3]
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toMutableList()
                if (parsedMembers.none { it.equals("You", ignoreCase = true) }) {
                    parsedMembers.add(0, "You")
                }
                val code = parts[4].trim().uppercase().ifEmpty { generateCode() }
                val emoji = parts.getOrNull(5)?.trim().orEmpty().ifEmpty { "👥" }
                return GroupEntity(
                    name = name,
                    emoji = emoji,
                    isPersonal = false,
                    currency = currency,
                    membersCsv = parsedMembers.distinct().joinToString(","),
                    joinCode = code
                )
            }
        }

        // Short invite code (e.g., "QP-7K4M" or "GOA2026")
        val normalizedCode = clean.uppercase().replace(" ", "")
        if (normalizedCode.length in 4..12) {
            val displayCode = if (normalizedCode.startsWith("QP-")) normalizedCode else "QP-${normalizedCode.take(6)}"
            return GroupEntity(
                name = "Group $displayCode",
                emoji = "👥",
                isPersonal = false,
                currency = fallbackCurrency,
                membersCsv = "You,Friend 1,Friend 2",
                joinCode = displayCode
            )
        }
        return null
    }
}

/**
 * Represents a language supported by ML Kit On-Device Translation & SpeechRecognizer.
 */
data class LanguageOption(
    val code: String,
    val label: String,
    val shortCode: String,
    val bcp47: String
) {
    companion object {
        val supported: List<LanguageOption> = listOf(
            LanguageOption("en", "English", "EN", "en-US"),
            LanguageOption("hi", "Hindi", "HI", "hi-IN"),
            LanguageOption("es", "Spanish", "ES", "es-ES"),
            LanguageOption("fr", "French", "FR", "fr-FR"),
            LanguageOption("de", "German", "DE", "de-DE"),
            LanguageOption("ja", "Japanese", "JA", "ja-JP"),
            LanguageOption("it", "Italian", "IT", "it-IT"),
            LanguageOption("ko", "Korean", "KO", "ko-KR"),
            LanguageOption("zh", "Chinese", "ZH", "zh-CN"),
            LanguageOption("pt", "Portuguese", "PT", "pt-PT"),
            LanguageOption("th", "Thai", "TH", "th-TH")
        )

        fun byCode(code: String): LanguageOption =
            supported.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: supported.first()
    }
}

/**
 * An interactive OCR-detected item pairing translated name and converted home currency price.
 */
data class ScannedItem(
    val id: String,
    val originalText: String,
    val translatedText: String,
    val detectedPrice: Double,
    val detectedCurrency: String,
    val convertedHomePrice: Double,
    val homeCurrency: String,
    val logged: Boolean = false
)

/**
 * One minimal transfer needed to settle a group trip with zero accounts.
 */
data class SettlementTransfer(
    val from: String,
    val to: String,
    val amount: Double,
    val currency: String
)

/**
 * Cached currency exchange rate snapshot stored in DataStore.
 */
data class RateSnapshot(
    /** Rates keyed by uppercase ISO code relative to USD = 1.0. */
    val ratesFromUsd: Map<String, Double>,
    val updatedAtMillis: Long,
    val isLive: Boolean,
    val sourceLabel: String
)
