package com.example

import com.example.data.model.ExpenseEntity
import com.example.data.model.GroupEntity
import com.example.data.model.MemberContact
import com.example.data.model.MemberContactCodec
import com.example.data.model.SettlementTransfer
import com.example.export.MonthEndReportScheduler
import com.example.export.ReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReportAndContactsTest {

    @Test
    fun memberContactCodec_roundTripsAndNormalizesDigits() {
        val original = listOf(
            MemberContact(name = "Aarav", email = "aarav@example.com", whatsapp = "+91 98765-43210"),
            MemberContact(name = "Priya", email = "priya.k@test.in", whatsapp = "919988776655")
        )
        val json = MemberContactCodec.encode(original)
        val decoded = MemberContactCodec.decode(json)

        assertEquals(2, decoded.size)
        assertEquals("Aarav", decoded[0].name)
        assertEquals("aarav@example.com", decoded[0].email)
        assertEquals("919876543210", decoded[0].whatsapp)
        assertEquals("Priya", decoded[1].name)
        assertTrue(decoded[0].hasValidEmail)
        assertTrue(decoded[0].hasValidWhatsApp)
    }

    @Test
    fun memberContactValidation_rejectsInvalidEmailAndShortPhone() {
        assertFalse(MemberContactCodec.isValidEmail("not-an-email"))
        assertFalse(MemberContactCodec.isValidEmail("user@domain"))
        assertTrue(MemberContactCodec.isValidEmail("macha@worldpulse.app"))

        assertFalse(MemberContactCodec.isValidWhatsApp("12345"))
        assertFalse(MemberContactCodec.isValidWhatsApp("abcde"))
        assertTrue(MemberContactCodec.isValidWhatsApp("+91 98765 43210"))
    }

    @Test
    fun buildExcelXml_containsAllWorksheetsAndEscapesSpecialChars() {
        val group = GroupEntity(
            id = 1L,
            name = "Goa & Beach <Trip>",
            currency = "INR",
            membersCsv = "You,Aarav",
            memberContactsJson = MemberContactCodec.encode(
                listOf(MemberContact("Aarav", "aarav@example.com", "919876543210"))
            ),
            joinCode = "QP-GOA4"
        )
        val expenses = listOf(
            ExpenseEntity(
                id = 10L,
                groupId = 1L,
                title = "Fish & Chips",
                homeAmount = 1250.5,
                homeCurrency = "INR",
                originalAmount = 1250.5,
                originalCurrency = "INR",
                paidBy = "You",
                splitWithCsv = "You,Aarav",
                isSplit = true
            )
        )
        val transfers = listOf(SettlementTransfer(from = "Aarav", to = "You", amount = 625.25, currency = "INR"))

        val xml = ReportExporter.buildExcelXml(group, expenses, transfers, "INR", "Dec 2026")

        assertTrue(xml.contains("""<Worksheet ss:Name="Expenses">"""))
        assertTrue(xml.contains("""<Worksheet ss:Name="Settlement">"""))
        assertTrue(xml.contains("""<Worksheet ss:Name="Members">"""))
        assertTrue(xml.contains("Goa &amp; Beach &lt;Trip&gt;"))
        assertTrue(xml.contains("Fish &amp; Chips"))
        assertTrue(xml.contains("aarav@example.com"))
        assertTrue(xml.contains("919876543210"))
        assertTrue(xml.contains("625.25"))
    }

    @Test
    fun nextMonthEndTriggerMillis_landsOnLastDayAt2359() {
        val tz = TimeZone.getTimeZone("UTC")
        // Mid-February 2026 (non-leap year -> last day is Feb 28)
        val midFeb = Calendar.getInstance(tz).apply {
            set(2026, Calendar.FEBRUARY, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val trigger = MonthEndReportScheduler.nextMonthEndTriggerMillis(midFeb, tz)
        val result = Calendar.getInstance(tz).apply { timeInMillis = trigger }

        assertEquals(2026, result.get(Calendar.YEAR))
        assertEquals(Calendar.FEBRUARY, result.get(Calendar.MONTH))
        assertEquals(28, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, result.get(Calendar.MINUTE))
        assertEquals(0, result.get(Calendar.SECOND))

        // Already at Dec 31 23:59:30 -> must roll over to Jan 31 next year 23:59:00
        val afterCutoff = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 31, 23, 59, 30)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextTrigger = MonthEndReportScheduler.nextMonthEndTriggerMillis(afterCutoff, tz)
        val nextResult = Calendar.getInstance(tz).apply { timeInMillis = nextTrigger }

        assertEquals(2027, nextResult.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, nextResult.get(Calendar.MONTH))
        assertEquals(31, nextResult.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, nextResult.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, nextResult.get(Calendar.MINUTE))
    }
}
