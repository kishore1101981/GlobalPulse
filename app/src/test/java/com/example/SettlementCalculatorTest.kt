package com.example

import com.example.data.model.ExpenseEntity
import com.example.data.repository.QuickPocketRepository
import com.example.data.settlement.SettlementCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementCalculatorTest {

    @Test
    fun computeTransfers_minimizesDebtBetweenThreeMembers() {
        val group = listOf("You", "Maya", "Leo")
        val expenses = listOf(
            ExpenseEntity(
                id = 1,
                title = "Dinner",
                homeAmount = 90.0,
                homeCurrency = "USD",
                paidBy = "You",
                splitWithCsv = group.joinToString(","),
                isSplit = true
            )
        )

        val transfers = SettlementCalculator.computeTransfers(expenses, group, "USD")
        assertEquals(2, transfers.size)
        assertTrue(transfers.all { it.to == "You" && kotlin.math.abs(it.amount - 30.0) < 0.01 })

        val summary = SettlementCalculator.formatSummaryText(transfers, 90.0, "USD")
        assertTrue(summary.contains("Maya pays You"))
        assertTrue(summary.contains("Leo pays You"))
    }

    @Test
    fun encodeQrMatrix_generatesValidNonEmptyMatrix() {
        val matrix = SettlementCalculator.encodeQrMatrix("QuickPocket: Maya pays You $30.00", size = 32)
        assertNotNull(matrix)
        assertTrue(matrix!!.width >= 32)
    }

    @Test
    fun convertCurrency_crossConvertsAccurately() {
        val rates = mapOf("USD" to 1.0, "EUR" to 0.90, "JPY" to 150.0)
        // 1500 JPY -> 10 USD -> 9 EUR
        val eur = QuickPocketRepository.convert(1500.0, "JPY", "EUR", rates)
        assertEquals(9.0, eur, 0.001)
    }
}
