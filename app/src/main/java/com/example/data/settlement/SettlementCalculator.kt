package com.example.data.settlement

import com.example.data.model.CurrencyMeta
import com.example.data.model.ExpenseEntity
import com.example.data.model.SettlementTransfer
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Zero-account group expense settlement engine.
 * Computes minimal cash-flow transfers and encodes an offline QR payload via ZXing Core.
 */
object SettlementCalculator {

    /**
     * Returns net balances per person (positive = should receive money, negative = owes money).
     */
    fun computeBalances(
        expenses: List<ExpenseEntity>,
        defaultGroup: List<String>
    ): Map<String, Double> {
        val balances = linkedMapOf<String, Double>()
        defaultGroup.forEach { balances[it] = 0.0 }

        for (expense in expenses) {
            if (!expense.isSplit) continue
            val group = expense.participants.ifEmpty { defaultGroup }.distinct()
            if (group.size < 2) continue

            val share = expense.homeAmount / group.size
            balances[expense.paidBy] = (balances[expense.paidBy] ?: 0.0) + expense.homeAmount
            for (member in group) {
                balances[member] = (balances[member] ?: 0.0) - share
            }
        }
        return balances
    }

    /**
     * Greedily matches largest debtors to largest creditors for minimum transfer count.
     */
    fun computeTransfers(
        expenses: List<ExpenseEntity>,
        defaultGroup: List<String>,
        homeCurrency: String
    ): List<SettlementTransfer> {
        val balances = computeBalances(expenses, defaultGroup)
        val debtors = mutableListOf<Pair<String, Double>>()
        val creditors = mutableListOf<Pair<String, Double>>()

        balances.forEach { (name, balance) ->
            when {
                balance < -0.01 -> debtors.add(name to -balance)
                balance > 0.01 -> creditors.add(name to balance)
            }
        }

        debtors.sortByDescending { it.second }
        creditors.sortByDescending { it.second }

        val transfers = mutableListOf<SettlementTransfer>()
        var dIdx = 0
        var cIdx = 0
        while (dIdx < debtors.size && cIdx < creditors.size) {
            val (debtor, debtAmt) = debtors[dIdx]
            val (creditor, creditAmt) = creditors[cIdx]
            val settleAmt = min(debtAmt, creditAmt)
            if (settleAmt > 0.01) {
                transfers.add(
                    SettlementTransfer(
                        from = debtor,
                        to = creditor,
                        amount = settleAmt,
                        currency = homeCurrency
                    )
                )
            }
            val newDebt = debtAmt - settleAmt
            val newCredit = creditAmt - settleAmt
            if (abs(newDebt) <= 0.01) dIdx++ else debtors[dIdx] = debtor to newDebt
            if (abs(newCredit) <= 0.01) cIdx++ else creditors[cIdx] = creditor to newCredit
        }
        return transfers
    }

    fun formatSummaryText(
        transfers: List<SettlementTransfer>,
        totalSplitSpend: Double,
        homeCurrency: String
    ): String {
        val symbol = CurrencyMeta.byCode(homeCurrency).symbol
        val header = String.format(
            Locale.US,
            "WorldPulse Trip Split — Total: %s%.2f %s",
            symbol,
            totalSplitSpend,
            homeCurrency
        )
        if (transfers.isEmpty()) return "$header\nEveryone is settled up!"

        val lines = transfers.joinToString("\n") { transfer ->
            val s = CurrencyMeta.byCode(transfer.currency).symbol
            String.format(
                Locale.US,
                "• %s pays %s: %s%.2f",
                transfer.from,
                transfer.to,
                s,
                transfer.amount
            )
        }
        return "$header\n$lines"
    }

    /**
     * Generates an offline QR BitMatrix for Canvas drawing inside Compose.
     */
    fun encodeQrMatrix(payload: String, size: Int = 64): BitMatrix? {
        return runCatching {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            QRCodeWriter().encode(
                payload.ifBlank { "QuickPocket" },
                BarcodeFormat.QR_CODE,
                size,
                size,
                hints
            )
        }.getOrNull()
    }
}
