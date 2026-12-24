package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.ExpenseEntity
import com.example.data.model.GroupEntity
import com.example.data.model.MemberContactCodec
import com.example.data.model.SettlementTransfer
import com.example.data.repository.QuickPocketRepository
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lightweight, zero-dependency on-device exporter for WorldPulse reports.
 * Generates styled PDF documents via Android's built-in PdfDocument and
 * Excel-compatible SpreadsheetML XML (.xls) files without bloating the APK.
 */
object ReportExporter {

    private const val EXPORTS_DIR = "exports"
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val LINE_HEIGHT = 18f

    fun currentMonthLabel(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("MMM yyyy", Locale.US).format(Date(nowMillis))

    fun currentMonthSlug(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy_MM", Locale.US).format(Date(nowMillis))

    fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, EXPORTS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getShareUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun exportToPdf(
        context: Context,
        group: GroupEntity,
        expenses: List<ExpenseEntity>,
        transfers: List<SettlementTransfer>,
        homeCurrency: String,
        monthLabel: String = currentMonthLabel()
    ): File {
        val fileName = "${sanitizeFileName(group.name)}_${currentMonthSlug()}.pdf"
        val outFile = File(exportDir(context), fileName)

        val document = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#081B38") }
        val accentPaint = Paint().apply { color = Color.parseColor("#38BDF8") }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BAE6FD")
            textSize = 11f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Top brand banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 92f, headerBg)
        canvas.drawRect(0f, 88f, PAGE_WIDTH.toFloat(), 92f, accentPaint)
        canvas.drawText("WorldPulse Monthly Report", MARGIN, 38f, titlePaint)
        canvas.drawText(
            "${group.name}  •  $monthLabel  •  Code: ${group.joinCode}",
            MARGIN,
            60f,
            subHeaderPaint
        )
        val totalSpend = expenses.sumOf { it.homeAmount }
        val totalFormatted = QuickPocketRepository.formatMoney(totalSpend, homeCurrency)
        canvas.drawText("Total spend: $totalFormatted (${expenses.size} entries)", MARGIN, 77f, subHeaderPaint)

        var y = 120f

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 44f) {
                canvas.drawText("WorldPulse • Page $pageNumber", MARGIN, PAGE_HEIGHT - 20f, mutedPaint)
                document.finishPage(page)
                pageNumber += 1
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 48f
            }
        }

        // Members section
        ensureSpace(36f)
        canvas.drawText("Registered Members", MARGIN, y, sectionPaint)
        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 16f
        group.memberContacts.forEach { member ->
            ensureSpace(LINE_HEIGHT)
            val emailText = member.email.ifBlank { "No email" }
            val waText = if (member.whatsapp.isNotBlank()) "+${member.whatsapp}" else "No WhatsApp"
            canvas.drawText(member.name.take(20), MARGIN, y, boldBodyPaint)
            canvas.drawText(emailText.take(34), MARGIN + 120f, y, bodyPaint)
            canvas.drawText(waText.take(18), MARGIN + 350f, y, mutedPaint)
            y += LINE_HEIGHT
        }

        // Settlement summary
        y += 12f
        ensureSpace(40f)
        canvas.drawText("Settlement Summary", MARGIN, y, sectionPaint)
        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 16f
        if (transfers.isEmpty()) {
            canvas.drawText("Everyone is settled up — no pending transfers.", MARGIN, y, bodyPaint)
            y += LINE_HEIGHT
        } else {
            transfers.forEach { t ->
                ensureSpace(LINE_HEIGHT)
                canvas.drawText("${t.from} pays ${t.to}", MARGIN, y, bodyPaint)
                canvas.drawText(
                    QuickPocketRepository.formatMoney(t.amount, t.currency),
                    PAGE_WIDTH - MARGIN - 110f,
                    y,
                    boldBodyPaint
                )
                y += LINE_HEIGHT
            }
        }

        // Itemized expenses
        y += 12f
        ensureSpace(44f)
        canvas.drawText("Expenses (${expenses.size})", MARGIN, y, sectionPaint)
        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 16f
        canvas.drawText("Date", MARGIN, y, boldBodyPaint)
        canvas.drawText("Title", MARGIN + 72f, y, boldBodyPaint)
        canvas.drawText("Paid By", MARGIN + 265f, y, boldBodyPaint)
        canvas.drawText("Split", MARGIN + 355f, y, boldBodyPaint)
        canvas.drawText("Amount", PAGE_WIDTH - MARGIN - 75f, y, boldBodyPaint)
        y += 14f

        val dateFmt = SimpleDateFormat("dd MMM", Locale.US)
        if (expenses.isEmpty()) {
            canvas.drawText("No expenses recorded in this group yet.", MARGIN, y, mutedPaint)
            y += LINE_HEIGHT
        } else {
            expenses.sortedByDescending { it.createdAt }.forEach { exp ->
                ensureSpace(LINE_HEIGHT)
                canvas.drawText(dateFmt.format(Date(exp.createdAt)), MARGIN, y, mutedPaint)
                canvas.drawText(exp.title.take(28), MARGIN + 72f, y, bodyPaint)
                canvas.drawText(exp.paidBy.take(14), MARGIN + 265f, y, bodyPaint)
                canvas.drawText(if (exp.isSplit) "${exp.participants.size} ppl" else "Solo", MARGIN + 355f, y, mutedPaint)
                canvas.drawText(
                    QuickPocketRepository.formatMoney(exp.homeAmount, homeCurrency),
                    PAGE_WIDTH - MARGIN - 75f,
                    y,
                    boldBodyPaint
                )
                y += LINE_HEIGHT
            }
        }

        val generatedAt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        canvas.drawText(
            "Generated by WorldPulse on $generatedAt • Page $pageNumber",
            MARGIN,
            PAGE_HEIGHT - 20f,
            mutedPaint
        )
        document.finishPage(page)

        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return outFile
    }

    /**
     * Generates a clean Excel-compatible SpreadsheetML 2003 XML workbook string (.xls)
     * with three worksheets: Expenses, Settlement, and Members.
     * Opens natively in Microsoft Excel, Google Sheets, and LibreOffice Calc.
     */
    fun buildExcelXml(
        group: GroupEntity,
        expenses: List<ExpenseEntity>,
        transfers: List<SettlementTransfer>,
        homeCurrency: String,
        monthLabel: String = currentMonthLabel()
    ): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8"?>""").append('\n')
        sb.append("""<?mso-application progid="Excel.Sheet"?>""").append('\n')
        sb.append("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" """)
            .append("""xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">""").append('\n')
        sb.append("""<Styles>""")
            .append("""<Style ss:ID="header"><Font ss:Bold="1" ss:Color="#FFFFFF"/>""")
            .append("""<Interior ss:Color="#081B38" ss:Pattern="Solid"/></Style>""")
            .append("""<Style ss:ID="title"><Font ss:Bold="1" ss:Size="13"/></Style>""")
            .append("""</Styles>""").append('\n')

        // Sheet 1: Expenses
        sb.append("""<Worksheet ss:Name="Expenses"><Table>""")
        sb.append(xmlRow(listOf("WorldPulse — ${group.name} ($monthLabel)", "Currency: $homeCurrency", "Total: ${String.format(Locale.US, "%.2f", expenses.sumOf { it.homeAmount })}"), styleId = "title"))
        sb.append(xmlRow(listOf("Date", "Title", "Category", "Paid By", "Split With", "Original Amount", "Original Currency", "Home Amount ($homeCurrency)", "Archived"), styleId = "header"))
        expenses.sortedByDescending { it.createdAt }.forEach { exp ->
            sb.append(
                xmlRow(
                    listOf(
                        dateFmt.format(Date(exp.createdAt)),
                        exp.title,
                        exp.category,
                        exp.paidBy,
                        if (exp.isSplit) exp.participants.joinToString(", ") else "Solo",
                        String.format(Locale.US, "%.2f", exp.originalAmount),
                        exp.originalCurrency,
                        String.format(Locale.US, "%.2f", exp.homeAmount),
                        if (exp.isArchived) "Yes" else "No"
                    ),
                    numericColumns = setOf(5, 7)
                )
            )
        }
        sb.append("</Table></Worksheet>\n")

        // Sheet 2: Settlement
        sb.append("""<Worksheet ss:Name="Settlement"><Table>""")
        sb.append(xmlRow(listOf("From", "To", "Amount", "Currency"), styleId = "header"))
        if (transfers.isEmpty()) {
            sb.append(xmlRow(listOf("All settled up", "-", "0.00", homeCurrency)))
        } else {
            transfers.forEach { t ->
                sb.append(
                    xmlRow(
                        listOf(t.from, t.to, String.format(Locale.US, "%.2f", t.amount), t.currency),
                        numericColumns = setOf(2)
                    )
                )
            }
        }
        sb.append("</Table></Worksheet>\n")

        // Sheet 3: Members
        sb.append("""<Worksheet ss:Name="Members"><Table>""")
        sb.append(xmlRow(listOf("Member Name", "Email", "WhatsApp Number"), styleId = "header"))
        group.memberContacts.forEach { member ->
            sb.append(xmlRow(listOf(member.name, member.email, member.whatsapp)))
        }
        sb.append("</Table></Worksheet>\n")

        sb.append("</Workbook>")
        return sb.toString()
    }

    fun exportToExcel(
        context: Context,
        group: GroupEntity,
        expenses: List<ExpenseEntity>,
        transfers: List<SettlementTransfer>,
        homeCurrency: String,
        monthLabel: String = currentMonthLabel()
    ): File {
        val fileName = "${sanitizeFileName(group.name)}_${currentMonthSlug()}.xls"
        val outFile = File(exportDir(context), fileName)
        val xml = buildExcelXml(group, expenses, transfers, homeCurrency, monthLabel)
        outFile.writeText(xml, Charsets.UTF_8)
        return outFile
    }

    fun buildSummaryMessage(
        group: GroupEntity,
        transfers: List<SettlementTransfer>,
        totalSpend: Double,
        homeCurrency: String,
        monthLabel: String = currentMonthLabel()
    ): String = buildString {
        append("WorldPulse Monthly Statement\n")
        append("Group: ${group.name} (${group.joinCode})\n")
        append("Month: $monthLabel\n")
        append("Total spend: ${QuickPocketRepository.formatMoney(totalSpend, homeCurrency)}\n\n")
        if (transfers.isEmpty()) {
            append("Everyone is settled up!")
        } else {
            append("Pending settlements:\n")
            transfers.forEach { t ->
                append("• ${t.from} pays ${t.to}: ${QuickPocketRepository.formatMoney(t.amount, t.currency)}\n")
            }
        }
        append("\nSent via WorldPulse")
    }

    fun shareSingleFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun shareReportViaEmail(
        context: Context,
        files: List<File>,
        recipientEmails: List<String>,
        subject: String,
        body: String
    ) {
        val uris = ArrayList(files.map { getShareUri(context, it) })
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "*/*"
            if (recipientEmails.isNotEmpty()) {
                putExtra(Intent.EXTRA_EMAIL, recipientEmails.distinct().toTypedArray())
            }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, "Email Monthly PDF & Excel Report")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun openWhatsAppForMember(context: Context, whatsappNumber: String, message: String): Boolean {
        val digits = MemberContactCodec.normalizeWhatsAppDigits(whatsappNumber)
        if (digits.length < 8) return false
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$digits?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun xmlRow(
        cells: List<String>,
        styleId: String? = null,
        numericColumns: Set<Int> = emptySet()
    ): String {
        val styleAttr = if (styleId != null) """ ss:StyleID="$styleId"""" else ""
        val sb = StringBuilder("<Row>")
        cells.forEachIndexed { idx, value ->
            val type = if (idx in numericColumns) "Number" else "String"
            sb.append("""<Cell$styleAttr><Data ss:Type="$type">${escapeXml(value)}</Data></Cell>""")
        }
        sb.append("</Row>\n")
        return sb.toString()
    }

    private fun escapeXml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun sanitizeFileName(raw: String): String =
        raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "worldpulse_report" }
}
