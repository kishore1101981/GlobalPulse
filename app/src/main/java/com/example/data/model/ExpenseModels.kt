package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.random.Random

/**
 * The five thumb-reachable glass modes of QuickPocket's unified workspace.
 */
enum class AppMode(val routeKey: String) {
    FLIGHTS("flights"),
    GROUPS("groups"),
    SPLIT("split"),
    CONVERT("convert"),
    TRANSLATE("translate"),
    SCAN("scan");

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
    val defaultUsdRate: Double
) {
    companion object {
        const val DEFAULT_HOME_CURRENCY = "INR"
        const val DEFAULT_FOREIGN_CURRENCY = "USD"

        val supported: List<CurrencyMeta> = listOf(
            CurrencyMeta("INR", "₹", "Indian Rupee", "🇮🇳", 84.9),
            CurrencyMeta("USD", "$", "US Dollar", "🇺🇸", 1.0),
            CurrencyMeta("EUR", "€", "Euro", "🇪🇺", 0.92),
            CurrencyMeta("GBP", "£", "British Pound", "🇬🇧", 0.79),
            CurrencyMeta("AED", "AED", "UAE Dirham", "🇦🇪", 3.67),
            CurrencyMeta("SGD", "S$", "Singapore Dollar", "🇸🇬", 1.34),
            CurrencyMeta("JPY", "¥", "Japanese Yen", "🇯🇵", 154.0),
            CurrencyMeta("THB", "฿", "Thai Baht", "🇹🇭", 34.4),
            CurrencyMeta("AUD", "A$", "Australian Dollar", "🇦🇺", 1.53),
            CurrencyMeta("CAD", "C$", "Canadian Dollar", "🇨🇦", 1.39),
            CurrencyMeta("CHF", "CHF", "Swiss Franc", "🇨🇭", 0.88),
            CurrencyMeta("KRW", "₩", "Korean Won", "🇰🇷", 1390.0),
            CurrencyMeta("MXN", "MX$", "Mexican Peso", "🇲🇽", 20.1)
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

    const val JOIN_LINK_BASE = "https://paypannu.app/join?code="

    fun buildJoinLink(group: GroupEntity): String {
        val encoded = java.net.URLEncoder.encode(encodeInvite(group), "UTF-8")
        return "$JOIN_LINK_BASE$encoded"
    }

    fun parseJoinInput(rawInput: String, fallbackCurrency: String): GroupEntity? {
        var clean = rawInput.trim()
        if (clean.isEmpty()) return null

        // Unwrap shareable https://paypannu.app/join?code=... or quickpocket://join?code=... links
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
