package com.example.data.repository

import android.content.Context
import com.example.data.local.CurrencyPreferences
import com.example.data.local.ExpenseDao
import com.example.data.local.GroupDao
import com.example.data.local.QuickPocketDatabase
import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntity
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
import com.example.data.model.MemberContact
import com.example.data.model.MemberContactCodec
import com.example.data.model.RateSnapshot
import com.example.data.remote.CurrencyApiClient
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Single source of truth coordinating Room multi-group trackers, expenses,
 * DataStore cached FX rates (default INR), and real-time exchange rate updates.
 */
class QuickPocketRepository(
    private val groupDao: GroupDao,
    private val expenseDao: ExpenseDao,
    private val preferences: CurrencyPreferences,
    private val apiClient: CurrencyApiClient = CurrencyApiClient()
) {
    val groupsFlow: Flow<List<GroupEntity>> = groupDao.observeAllGroups()
    val activeExpensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeActiveExpenses()
    val allExpensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeAllExpenses()
    val rateSnapshotFlow: Flow<RateSnapshot> = preferences.rateSnapshotFlow
    val homeCurrencyFlow: Flow<String> = preferences.homeCurrencyFlow
    val foreignCurrencyFlow: Flow<String> = preferences.foreignCurrencyFlow
    val sourceLangFlow: Flow<String> = preferences.sourceLangFlow
    val targetLangFlow: Flow<String> = preferences.targetLangFlow
    val activeGroupIdFlow: Flow<Long> = preferences.activeGroupIdFlow
    val groupMembersFlow: Flow<List<String>> = preferences.groupMembersFlow
    val appThemeFlow: Flow<String> = preferences.appThemeFlow
    val appearanceModeFlow: Flow<String> = preferences.appearanceModeFlow
    val secretUnlockedFlow: Flow<Boolean> = preferences.secretUnlockedFlow
    val monthEndAutoEnabledFlow: Flow<Boolean> = preferences.monthEndAutoEnabledFlow

    fun observeDailyTotal(): Flow<Double> = expenseDao.observeDailyTotal(startOfTodayMillis())

    suspend fun getDailyTotalOnce(): Double = expenseDao.getDailyTotalOnce(startOfTodayMillis())

    /**
     * Ensures at least one Personal ("Self") tracker exists on first launch.
     */
    suspend fun ensureDefaultPersonalGroup(defaultCurrency: String): Long {
        if (groupDao.countGroups() > 0) {
            return 0L
        }
        val personal = GroupEntity(
            name = "Personal (Self)",
            emoji = "👤",
            isPersonal = true,
            currency = defaultCurrency,
            membersCsv = "You",
            joinCode = "SELF"
        )
        val id = groupDao.insertGroup(personal)
        preferences.setActiveGroupId(id)
        return id
    }

    suspend fun createGroup(
        name: String,
        emoji: String,
        isPersonal: Boolean,
        currency: String,
        members: List<String>
    ): Long {
        val cleanMembers = if (isPersonal) {
            listOf("You")
        } else {
            val base = members.map { it.trim() }.filter { it.isNotEmpty() }.distinct().toMutableList()
            if (base.none { it.equals("You", ignoreCase = true) }) base.add(0, "You")
            base
        }
        val group = GroupEntity(
            name = name.trim().ifEmpty { if (isPersonal) "Personal Tracker" else "New Group" },
            emoji = emoji.ifEmpty { if (isPersonal) "👤" else "👥" },
            isPersonal = isPersonal,
            currency = currency.uppercase(),
            membersCsv = cleanMembers.joinToString(","),
            joinCode = if (isPersonal) "SELF-${GroupInviteCodec.generateCode().takeLast(3)}"
            else GroupInviteCodec.generateCode()
        )
        val id = groupDao.insertGroup(group)
        preferences.setActiveGroupId(id)
        return id
    }

    /**
     * Parses a friend's invite code or full offline QR invite payload and adds it locally,
     * registering the joining member's mandatory Email and WhatsApp contact.
     */
    suspend fun joinGroupByInvite(
        rawInput: String,
        fallbackCurrency: String,
        memberName: String,
        email: String,
        whatsapp: String
    ): Result<GroupEntity> {
        val cleanName = memberName.trim()
        val cleanEmail = email.trim()
        val cleanWa = MemberContactCodec.normalizeWhatsAppDigits(whatsapp)

        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your name to join."))
        }
        if (!MemberContactCodec.isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid email address for monthly reports."))
        }
        if (!MemberContactCodec.isValidWhatsApp(cleanWa)) {
            return Result.failure(IllegalArgumentException("Enter a valid WhatsApp number (8–15 digits with country code)."))
        }

        val parsed = GroupInviteCodec.parseJoinInput(rawInput, fallbackCurrency)
            ?: return Result.failure(IllegalArgumentException("Enter a valid invite code (e.g. QP-7K4M) or paste an invite link."))

        val newContact = MemberContact(name = cleanName, email = cleanEmail, whatsapp = cleanWa)
        val existing = groupDao.findByJoinCode(parsed.joinCode)
        if (existing != null) {
            val updatedMembers = (existing.members + cleanName).distinctBy { it.lowercase() }
            val updatedContacts = MemberContactCodec.decode(existing.memberContactsJson)
                .filterNot { it.name.equals(cleanName, ignoreCase = true) } + newContact
            val encodedContacts = MemberContactCodec.encode(updatedContacts)
            val membersCsv = updatedMembers.joinToString(",")
            groupDao.updateMemberContacts(existing.id, membersCsv, encodedContacts)
            preferences.setActiveGroupId(existing.id)
            return Result.success(existing.copy(membersCsv = membersCsv, memberContactsJson = encodedContacts))
        }

        val updatedMembers = (parsed.members + cleanName).distinctBy { it.lowercase() }
        val encodedContacts = MemberContactCodec.encode(listOf(newContact))
        val groupWithMember = parsed.copy(
            membersCsv = updatedMembers.joinToString(","),
            memberContactsJson = encodedContacts
        )
        val id = groupDao.insertGroup(groupWithMember)
        preferences.setActiveGroupId(id)
        return Result.success(groupWithMember.copy(id = id))
    }

    suspend fun addMemberContact(group: GroupEntity, contact: MemberContact): Result<Unit> {
        val cleanName = contact.name.trim()
        val cleanEmail = contact.email.trim()
        val cleanWa = MemberContactCodec.normalizeWhatsAppDigits(contact.whatsapp)

        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Member name is required."))
        }
        if (!MemberContactCodec.isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Valid email is required for monthly reports."))
        }
        if (!MemberContactCodec.isValidWhatsApp(cleanWa)) {
            return Result.failure(IllegalArgumentException("Valid WhatsApp number (8–15 digits) is required."))
        }

        val updatedMembers = (group.members + cleanName).distinctBy { it.lowercase() }
        val updatedContacts = MemberContactCodec.decode(group.memberContactsJson)
            .filterNot { it.name.equals(cleanName, ignoreCase = true) } +
            MemberContact(name = cleanName, email = cleanEmail, whatsapp = cleanWa)

        groupDao.updateMemberContacts(
            id = group.id,
            membersCsv = updatedMembers.joinToString(","),
            memberContactsJson = MemberContactCodec.encode(updatedContacts)
        )
        return Result.success(Unit)
    }

    suspend fun removeMemberContact(group: GroupEntity, memberName: String) {
        val updatedMembers = group.members.filterNot { it.equals(memberName, ignoreCase = true) }
            .ifEmpty { listOf("You") }
        val updatedContacts = MemberContactCodec.decode(group.memberContactsJson)
            .filterNot { it.name.equals(memberName, ignoreCase = true) }
        groupDao.updateMemberContacts(
            id = group.id,
            membersCsv = updatedMembers.joinToString(","),
            memberContactsJson = MemberContactCodec.encode(updatedContacts)
        )
    }

    suspend fun updateGroupMembers(groupId: Long, members: List<String>) {
        val clean = members.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        groupDao.updateMembers(groupId, clean.ifEmpty { listOf("You") }.joinToString(","))
    }

    suspend fun updateGroupCurrency(groupId: Long, currency: String) {
        groupDao.updateCurrency(groupId, currency.uppercase())
    }

    suspend fun deleteGroup(groupId: Long) {
        expenseDao.deleteByGroupId(groupId)
        groupDao.deleteGroupById(groupId)
    }

    suspend fun setActiveGroupId(groupId: Long) = preferences.setActiveGroupId(groupId)

    suspend fun addExpense(
        title: String,
        originalAmount: Double,
        originalCurrency: String,
        homeCurrency: String,
        ratesFromUsd: Map<String, Double>,
        category: ExpenseCategory = ExpenseCategory.OTHER,
        paidBy: String = "You",
        splitWith: List<String> = emptyList(),
        groupId: Long = 1L
    ): Long {
        val homeAmount = convert(originalAmount, originalCurrency, homeCurrency, ratesFromUsd)
        val isSplit = splitWith.size >= 2
        val entity = ExpenseEntity(
            groupId = groupId,
            title = title.trim().ifEmpty { "Quick expense" },
            homeAmount = homeAmount,
            homeCurrency = homeCurrency.uppercase(),
            originalAmount = originalAmount,
            originalCurrency = originalCurrency.uppercase(),
            category = category.name,
            paidBy = paidBy,
            splitWithCsv = if (isSplit) splitWith.joinToString(",") else "",
            isSplit = isSplit,
            isArchived = false,
            createdAt = System.currentTimeMillis()
        )
        return expenseDao.insertExpense(entity)
    }

    suspend fun setArchived(id: Long, archived: Boolean) = expenseDao.setArchived(id, archived)

    suspend fun updateSplit(id: Long, participants: List<String>) {
        val clean = participants.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        expenseDao.updateSplit(
            id = id,
            isSplit = clean.size >= 2,
            splitWithCsv = if (clean.size >= 2) clean.joinToString(",") else ""
        )
    }

    suspend fun deleteExpense(id: Long) = expenseDao.deleteById(id)

    /**
     * Loads realistic INR-first multi-group sample trackers inspired by Splitwise, Settle Up, and Wexpense.
     */
    suspend fun loadSampleTrackers(homeCurrency: String) {
        val now = System.currentTimeMillis()
        val goaMembers = listOf("You", "Aarav", "Priya", "Rohan")
        val flatMembers = listOf("You", "Kabir", "Neha")

        val goaId = groupDao.insertGroup(
            GroupEntity(
                name = "Goa Weekend",
                emoji = "🏖️",
                isPersonal = false,
                currency = homeCurrency,
                membersCsv = goaMembers.joinToString(","),
                joinCode = "QP-GOA4",
                createdAt = now - 86_400_000L
            )
        )
        val flatId = groupDao.insertGroup(
            GroupEntity(
                name = "Flatmates",
                emoji = "🏠",
                isPersonal = false,
                currency = homeCurrency,
                membersCsv = flatMembers.joinToString(","),
                joinCode = "QP-FLT2",
                createdAt = now - 172_800_000L
            )
        )

        val sampleExpenses = listOf(
            // Goa Weekend (Splitwise style)
            ExpenseEntity(
                groupId = goaId,
                title = "Beach Shack Dinner",
                homeAmount = 4800.0,
                homeCurrency = homeCurrency,
                originalAmount = 4800.0,
                originalCurrency = homeCurrency,
                category = ExpenseCategory.FOOD.name,
                paidBy = "You",
                splitWithCsv = goaMembers.joinToString(","),
                isSplit = true,
                createdAt = now - 600_000L
            ),
            ExpenseEntity(
                groupId = goaId,
                title = "Scooter Rentals (x4)",
                homeAmount = 2400.0,
                homeCurrency = homeCurrency,
                originalAmount = 2400.0,
                originalCurrency = homeCurrency,
                category = ExpenseCategory.TRANSIT.name,
                paidBy = "Aarav",
                splitWithCsv = goaMembers.joinToString(","),
                isSplit = true,
                createdAt = now - 2_400_000L
            ),
            ExpenseEntity(
                groupId = goaId,
                title = "Villa Deposit",
                homeAmount = 12000.0,
                homeCurrency = homeCurrency,
                originalAmount = 12000.0,
                originalCurrency = homeCurrency,
                category = ExpenseCategory.STAY.name,
                paidBy = "Priya",
                splitWithCsv = goaMembers.joinToString(","),
                isSplit = true,
                createdAt = now - 5_400_000L
            ),
            // Flatmates (Settle Up / Wexpense style)
            ExpenseEntity(
                groupId = flatId,
                title = "Wi-Fi & Electricity",
                homeAmount = 3600.0,
                homeCurrency = homeCurrency,
                originalAmount = 3600.0,
                originalCurrency = homeCurrency,
                category = ExpenseCategory.OTHER.name,
                paidBy = "You",
                splitWithCsv = flatMembers.joinToString(","),
                isSplit = true,
                createdAt = now - 7_200_000L
            ),
            ExpenseEntity(
                groupId = flatId,
                title = "Weekly Groceries",
                homeAmount = 2100.0,
                homeCurrency = homeCurrency,
                originalAmount = 2100.0,
                originalCurrency = homeCurrency,
                category = ExpenseCategory.SHOPPING.name,
                paidBy = "Kabir",
                splitWithCsv = flatMembers.joinToString(","),
                isSplit = true,
                createdAt = now - 10_800_000L
            )
        )
        expenseDao.insertAll(sampleExpenses)
        preferences.setActiveGroupId(goaId)
    }

    suspend fun refreshExchangeRates(): Result<RateSnapshot> {
        val result = apiClient.fetchLatestUsdRates()
        return result.map { fetched ->
            preferences.saveRates(fetched.ratesFromUsd, fetched.sourceLabel)
            RateSnapshot(
                ratesFromUsd = fetched.ratesFromUsd,
                updatedAtMillis = System.currentTimeMillis(),
                isLive = true,
                sourceLabel = fetched.sourceLabel
            )
        }
    }

    suspend fun setHomeCurrency(code: String) = preferences.setHomeCurrency(code)
    suspend fun setForeignCurrency(code: String) = preferences.setForeignCurrency(code)
    suspend fun setLanguages(source: String, target: String) = preferences.setLanguages(source, target)
    suspend fun setGroupMembers(members: List<String>) = preferences.setGroupMembers(members)
    suspend fun setAppTheme(themeId: String) = preferences.setAppTheme(themeId)
    suspend fun setAppearanceMode(modeId: String) = preferences.setAppearanceMode(modeId)
    suspend fun unlockSecretTheme() = preferences.unlockSecretTheme()
    suspend fun setMonthEndAutoEnabled(enabled: Boolean) = preferences.setMonthEndAutoEnabled(enabled)

    companion object {
        @Volatile
        private var instance: QuickPocketRepository? = null

        fun getInstance(context: Context): QuickPocketRepository {
            return instance ?: synchronized(this) {
                val appContext = context.applicationContext
                val db = QuickPocketDatabase.getInstance(appContext)
                QuickPocketRepository(
                    groupDao = db.groupDao(),
                    expenseDao = db.expenseDao(),
                    preferences = CurrencyPreferences(appContext)
                ).also { instance = it }
            }
        }

        /**
         * Pure cross-currency converter using USD-anchored rates map.
         */
        fun convert(
            amount: Double,
            fromCurrency: String,
            toCurrency: String,
            ratesFromUsd: Map<String, Double>
        ): Double {
            if (fromCurrency.equals(toCurrency, ignoreCase = true)) return amount
            val fromRate = ratesFromUsd[fromCurrency.uppercase()]
                ?: CurrencyMeta.byCode(fromCurrency).defaultUsdRate
            val toRate = ratesFromUsd[toCurrency.uppercase()]
                ?: CurrencyMeta.byCode(toCurrency).defaultUsdRate
            if (fromRate <= 0.0) return amount
            val inUsd = amount / fromRate
            return inUsd * toRate
        }

        fun formatMoney(amount: Double, currencyCode: String): String {
            val meta = CurrencyMeta.byCode(currencyCode)
            val decimals = when {
                currencyCode.equals("JPY", true) || currencyCode.equals("KRW", true) -> 0
                currencyCode.equals("INR", true) && abs(amount) >= 100.0 && amount % 1.0 == 0.0 -> 0
                else -> 2
            }
            val pattern = if (decimals == 0) "%s%,.0f" else "%s%,.2f"
            val sign = if (amount < 0) "-" else ""
            val space = if (meta.symbol.length > 1 && !meta.symbol.endsWith("$")) " " else ""
            return sign + String.format(Locale.US, pattern, meta.symbol + space, abs(amount))
        }

        fun startOfTodayMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
    }
}
