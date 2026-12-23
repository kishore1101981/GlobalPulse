package com.example

import com.example.data.model.CurrencyMeta
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
import com.example.data.model.LanguageOption
import com.example.ui.theme.AppThemeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupInviteCodecTest {

    @Test
    fun defaultCurrency_isInr() {
        assertEquals("INR", CurrencyMeta.DEFAULT_HOME_CURRENCY)
        assertEquals("₹", CurrencyMeta.byCode("INR").symbol)
    }

    @Test
    fun encodeAndParseInvite_roundTripsGroupDetails() {
        val original = GroupEntity(
            name = "Goa Weekend",
            emoji = "🏖️",
            isPersonal = false,
            currency = "INR",
            membersCsv = "You,Aarav,Priya",
            joinCode = "QP-GOA4"
        )
        val encoded = GroupInviteCodec.encodeInvite(original)
        val decoded = GroupInviteCodec.parseJoinInput(encoded, fallbackCurrency = "INR")

        assertNotNull(decoded)
        assertEquals("Goa Weekend", decoded!!.name)
        assertEquals("INR", decoded.currency)
        assertEquals("QP-GOA4", decoded.joinCode)
        assertEquals("🏖️", decoded.emoji)
        assertTrue(decoded.members.contains("Aarav"))
        assertTrue(decoded.members.contains("You"))
    }

    @Test
    fun buildJoinLink_roundTripsThroughParseJoinInput() {
        val original = GroupEntity(
            name = "Bangkok Trip",
            emoji = "🇹🇭",
            isPersonal = false,
            currency = "THB",
            membersCsv = "You,Karthik,Senthil",
            joinCode = "QP-BKK9"
        )
        val link = GroupInviteCodec.buildJoinLink(original)
        assertTrue(link.startsWith(GroupInviteCodec.JOIN_LINK_BASE))

        val decoded = GroupInviteCodec.parseJoinInput(link, fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("Bangkok Trip", decoded!!.name)
        assertEquals("THB", decoded.currency)
        assertEquals("QP-BKK9", decoded.joinCode)
        assertTrue(decoded.members.contains("Karthik"))
    }

    @Test
    fun parseJoinInput_acceptsShortInviteCode() {
        val decoded = GroupInviteCodec.parseJoinInput("flt2ab", fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("QP-FLT2AB", decoded!!.joinCode)
        assertEquals("INR", decoded.currency)
    }

    @Test
    fun translateLanguagesIncludeThai() {
        val thai = LanguageOption.supported.firstOrNull { it.code == "th" }
        assertNotNull(thai)
        assertEquals("Thai", thai!!.label)
        assertEquals("th-TH", thai.bcp47)
    }

    @Test
    fun galaxyThemesIncludeLocalGroupNeighbors() {
        assertTrue("Expected at least 15 galaxy themes", AppThemeOption.entries.size >= 15)
        assertEquals(AppThemeOption.entries.size, AppThemeOption.entries.map { it.id }.toSet().size)
    }
}
