package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.core.AppConstants
import com.example.core.FormatUtils
import com.example.data.BillEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595  // A4 pt
    private const val PAGE_HEIGHT = 842 // A4 pt
    private const val MARGIN = 32f

    private val navyColor = Color.rgb(11, 45, 107)
    private val skyLightColor = Color.rgb(230, 242, 255)
    private val borderColor = Color.rgb(205, 222, 242)
    private val textDark = Color.rgb(14, 27, 51)
    private val textMuted = Color.rgb(74, 95, 130)
    private val paidColor = Color.rgb(14, 159, 110)
    private val pendingColor = Color.rgb(217, 119, 6)

    fun writeDailyReportPdf(
        outputStream: OutputStream,
        dateKey: String,
        bills: List<BillEntity>
    ) {
        val total = bills.sumOf { it.billAmount }
        val customersCount = bills.map { it.customerId }.distinct().size
        val handedOverTotal = bills.filter { it.isHandedOver }.sumOf { it.billAmount }
        val pendingTotal = total - handedOverTotal
        generateBillsPdf(
            outputStream = outputStream,
            title = "Bill Collect — Daily Report",
            subtitle = "তারিখ: ${FormatUtils.displayDateBn(dateKey)} ($dateKey)",
            bills = bills,
            totalAmount = total,
            uniqueCustomers = customersCount,
            handedOverAmount = handedOverTotal,
            pendingAmount = pendingTotal
        )
    }

    fun writeMonthlyReportPdf(
        outputStream: OutputStream,
        year: Int,
        month: Int,
        bills: List<BillEntity>
    ) {
        val monthKey = FormatUtils.formatMonthKey(year, month)
        val total = bills.sumOf { it.billAmount }
        val customersCount = bills.map { it.customerId }.distinct().size
        val handedOverTotal = bills.filter { it.isHandedOver }.sumOf { it.billAmount }
        val pendingTotal = total - handedOverTotal
        generateBillsPdf(
            outputStream = outputStream,
            title = "Bill Collect — Monthly Report",
            subtitle = "মাস: ${FormatUtils.displayMonthBn(year, month)} (${FormatUtils.displayMonthEn(monthKey)})",
            bills = bills,
            totalAmount = total,
            uniqueCustomers = customersCount,
            handedOverAmount = handedOverTotal,
            pendingAmount = pendingTotal
        )
    }

    fun generateDailyReportCacheFile(context: Context, dateKey: String, bills: List<BillEntity>): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "BillCollect_Daily_$dateKey.pdf")
        FileOutputStream(file).use { writeDailyReportPdf(it, dateKey, bills) }
        return file
    }

    fun generateMonthlyReportCacheFile(
        context: Context,
        year: Int,
        month: Int,
        bills: List<BillEntity>
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val key = FormatUtils.formatMonthKey(year, month)
        val file = File(dir, "BillCollect_Monthly_$key.pdf")
        FileOutputStream(file).use { writeMonthlyReportPdf(it, year, month, bills) }
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun generateBillsPdf(
        outputStream: OutputStream,
        title: String,
        subtitle: String,
        bills: List<BillEntity>,
        totalAmount: Int,
        uniqueCustomers: Int,
        handedOverAmount: Int,
        pendingAmount: Int
    ) {
        val doc = PdfDocument()
        val contentWidth = PAGE_WIDTH - MARGIN * 2

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 0.8f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(207, 230, 255)
            textSize = 10.5f
        }
        val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textDark
            textSize = 8.5f
        }
        val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textDark
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 8f
        }

        // Column widths summing to contentWidth (531f)
        val colWidths = floatArrayOf(60f, 100f, 105f, 58f, 68f, 65f, 75f)
        val headers = listOf("ID", "Customer Name", "Address", "Amount", "Prev. Pay", "Date", "Handover")

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, bgPaint, titlePaint, subtitlePaint, title, subtitle, contentWidth)
        y = drawSummaryBoxes(canvas, bgPaint, cellBoldPaint, footerPaint, y, contentWidth, uniqueCustomers, totalAmount, handedOverAmount, pendingAmount)
        y = drawTableHeader(canvas, bgPaint, linePaint, headerTextPaint, y, colWidths, headers)

        if (bills.isEmpty()) {
            val emptyLayout = buildLayout("এই সময়ের কোনো বিল রেকর্ড পাওয়া যায়নি। (No bills recorded)", cellPaint, contentWidth.toInt())
            canvas.save()
            canvas.translate(MARGIN, y + 12f)
            emptyLayout.draw(canvas)
            canvas.restore()
            y += emptyLayout.height + 24f
        } else {
            bills.forEachIndexed { index, bill ->
                val rowValues = listOf(
                    bill.customerId + if (bill.isDuplicate) "\n(Dup)" else "",
                    bill.customerName,
                    bill.address,
                    FormatUtils.formatTaka(bill.billAmount),
                    bill.previousPaymentLabelBn,
                    bill.collectionDate,
                    if (bill.isHandedOver) "জমা হয়েছে" else "বাকি আছে"
                )
                val layouts = rowValues.mapIndexed { colIdx, text ->
                    val paint = when {
                        colIdx == 0 || colIdx == 3 -> cellBoldPaint
                        colIdx == 6 -> TextPaint(cellBoldPaint).apply {
                            color = if (bill.isHandedOver) paidColor else pendingColor
                        }
                        else -> cellPaint
                    }
                    buildLayout(text, paint, (colWidths[colIdx] - 8f).toInt().coerceAtLeast(10))
                }
                val rowHeight = (layouts.maxOf { it.height } + 10f).coerceAtLeast(22f)

                if (y + rowHeight > PAGE_HEIGHT - 58f) {
                    drawFooter(canvas, linePaint, footerPaint, pageNum)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawTableHeader(canvas, bgPaint, linePaint, headerTextPaint, y, colWidths, headers)
                }

                if (index % 2 == 1) {
                    bgPaint.color = Color.rgb(245, 249, 254)
                    canvas.drawRect(MARGIN, y, MARGIN + contentWidth, y + rowHeight, bgPaint)
                }

                var x = MARGIN
                layouts.forEachIndexed { colIdx, layout ->
                    canvas.save()
                    canvas.translate(x + 4f, y + 5f)
                    layout.draw(canvas)
                    canvas.restore()
                    x += colWidths[colIdx]
                }
                canvas.drawLine(MARGIN, y + rowHeight, MARGIN + contentWidth, y + rowHeight, linePaint)
                y += rowHeight
            }
        }

        drawFooter(canvas, linePaint, footerPaint, pageNum)
        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }

    private fun drawHeader(
        canvas: Canvas,
        bgPaint: Paint,
        titlePaint: TextPaint,
        subtitlePaint: TextPaint,
        title: String,
        subtitle: String,
        contentWidth: Float
    ): Float {
        val headerRect = RectF(MARGIN, MARGIN, MARGIN + contentWidth, MARGIN + 68f)
        bgPaint.color = navyColor
        canvas.drawRoundRect(headerRect, 10f, 10f, bgPaint)
        canvas.drawText(title, MARGIN + 16f, MARGIN + 29f, titlePaint)
        val subLayout = buildLayout(subtitle, subtitlePaint, (contentWidth - 32f).toInt())
        canvas.save()
        canvas.translate(MARGIN + 16f, MARGIN + 38f)
        subLayout.draw(canvas)
        canvas.restore()
        return MARGIN + 80f
    }

    private fun drawSummaryBoxes(
        canvas: Canvas,
        bgPaint: Paint,
        valuePaint: TextPaint,
        labelPaint: TextPaint,
        y: Float,
        contentWidth: Float,
        uniqueCustomers: Int,
        totalAmount: Int,
        handedOverAmount: Int,
        pendingAmount: Int
    ): Float {
        val items = listOf(
            "মোট গ্রাহক" to "$uniqueCustomers জন",
            "সর্বমোট সংগ্রহ" to FormatUtils.formatTaka(totalAmount),
            "অফিসে জমা" to FormatUtils.formatTaka(handedOverAmount),
            "বাকি টাকা" to FormatUtils.formatTaka(pendingAmount)
        )
        val gap = 8f
        val boxW = (contentWidth - gap * 3) / 4f
        val boxH = 44f
        items.forEachIndexed { i, (label, value) ->
            val left = MARGIN + i * (boxW + gap)
            bgPaint.color = skyLightColor
            canvas.drawRoundRect(RectF(left, y, left + boxW, y + boxH), 6f, 6f, bgPaint)
            val lLayout = buildLayout(label, labelPaint, (boxW - 12f).toInt())
            canvas.save()
            canvas.translate(left + 8f, y + 6f)
            lLayout.draw(canvas)
            canvas.restore()
            val vPaint = TextPaint(valuePaint).apply {
                textSize = 11f
                color = when (i) {
                    2 -> paidColor
                    3 -> if (pendingAmount > 0) pendingColor else navyColor
                    else -> navyColor
                }
            }
            val vLayout = buildLayout(value, vPaint, (boxW - 12f).toInt())
            canvas.save()
            canvas.translate(left + 8f, y + 22f)
            vLayout.draw(canvas)
            canvas.restore()
        }
        return y + boxH + 12f
    }

    private fun drawTableHeader(
        canvas: Canvas,
        bgPaint: Paint,
        linePaint: Paint,
        headerPaint: TextPaint,
        y: Float,
        colWidths: FloatArray,
        headers: List<String>
    ): Float {
        val totalW = colWidths.sum()
        val h = 22f
        bgPaint.color = skyLightColor
        canvas.drawRect(MARGIN, y, MARGIN + totalW, y + h, bgPaint)
        var x = MARGIN
        headers.forEachIndexed { i, text ->
            canvas.drawText(text, x + 4f, y + 14.5f, headerPaint)
            x += colWidths[i]
        }
        canvas.drawLine(MARGIN, y + h, MARGIN + totalW, y + h, linePaint)
        return y + h
    }

    private fun drawFooter(canvas: Canvas, linePaint: Paint, footerPaint: TextPaint, pageNum: Int) {
        val fy = PAGE_HEIGHT - 40f
        canvas.drawLine(MARGIN, fy, PAGE_WIDTH - MARGIN, fy, linePaint)
        val leftText = "${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME} | ${AppConstants.DEVELOPER_CONTACT}"
        canvas.drawText(leftText, MARGIN, fy + 14f, footerPaint)
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN - 36f, fy + 14f, footerPaint)
    }

    private fun buildLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
    }
}
