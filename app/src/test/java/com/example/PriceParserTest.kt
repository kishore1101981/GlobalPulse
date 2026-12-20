package com.example

import com.example.engine.PriceParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceParserTest {

    @Test
    fun parseMenuText_extractsEuroAndYenAndUsdPrices() {
        val sampleMenu = """
            Shoyu Ramen ¥1,200
            Matcha Latte   €4,50
            Truffle Fries   $9.25
            Open 2026-12-20
            Call 555-123-4567
        """.trimIndent()

        val items = PriceParser.parseMenuText(sampleMenu, fallbackCurrency = "EUR")
        assertEquals(3, items.size)

        assertEquals("Shoyu Ramen", items[0].label)
        assertEquals(1200.0, items[0].amount, 0.01)
        assertEquals("JPY", items[0].currencyCode)

        assertEquals("Matcha Latte", items[1].label)
        assertEquals(4.50, items[1].amount, 0.01)
        assertEquals("EUR", items[1].currencyCode)

        assertEquals("Truffle Fries", items[2].label)
        assertEquals(9.25, items[2].amount, 0.01)
        assertEquals("USD", items[2].currencyCode)
    }

    @Test
    fun parseMenuText_handlesStandalonePriceLineUsingPreviousLabel() {
        val receipt = """
            Margherita Pizza
            12,50 €
        """.trimIndent()

        val items = PriceParser.parseMenuText(receipt, fallbackCurrency = "EUR")
        assertEquals(1, items.size)
        assertEquals("Margherita Pizza", items[0].label)
        assertEquals(12.50, items[0].amount, 0.01)
        assertEquals("EUR", items[0].currencyCode)
    }

    @Test
    fun parseVoiceExpense_extractsCurrencyWordsAndTitle() {
        val parsed = PriceParser.parseVoiceExpense("spent 1200 yen on ramen", defaultCurrency = "USD")
        assertNotNull(parsed)
        assertEquals(1200.0, parsed!!.amount, 0.01)
        assertEquals("JPY", parsed.currencyCode)
        assertTrue(parsed.label.contains("Ramen", ignoreCase = true))
    }

    @Test
    fun parseVoiceExpense_usesDefaultCurrencyWhenOmitted() {
        val parsed = PriceParser.parseVoiceExpense("15 lunch", defaultCurrency = "EUR")
        assertNotNull(parsed)
        assertEquals(15.0, parsed!!.amount, 0.01)
        assertEquals("EUR", parsed.currencyCode)
        assertEquals("Lunch", parsed.label)
    }
}
