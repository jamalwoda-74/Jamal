package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.CarlogEntry
import com.example.data.CarlogFormatters
import java.io.File
import java.io.FileOutputStream

object CarlogPdfExporter {
    // A4 Landscape in PostScript points (72 dpi)
    private const val PAGE_WIDTH = 842
    private const val PAGE_HEIGHT = 595
    private const val MARGIN_X = 28f
    private const val MARGIN_TOP = 28f

    fun exportAndShare(context: Context, data: CarlogSheetData): Result<Unit> {
        return try {
            val pdfFile = generatePdfFile(context, data)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "CARLOG FORM - PT. Kencana Makmur Lestari (${data.month.displayLabel})"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Bagikan Carlog Form PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generatePdfFile(context: Context, data: CarlogSheetData): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "Carlog_${data.month.sheetId}.pdf")

        val document = PdfDocument()
        val entriesPerPage = 16
        val chunks = if (data.entries.isEmpty()) {
            listOf(emptyList())
        } else {
            data.entries.chunked(entriesPerPage)
        }

        chunks.forEachIndexed { pageIndex, pageEntries ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            drawPage(
                canvas = page.canvas,
                data = data,
                pageEntries = pageEntries,
                isLastPage = pageIndex == chunks.lastIndex,
                pageNumber = pageIndex + 1,
                totalPages = chunks.size
            )
            document.finishPage(page)
        }

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        return file
    }

    private fun drawPage(
        canvas: Canvas,
        data: CarlogSheetData,
        pageEntries: List<CarlogEntry>,
        isLastPage: Boolean,
        pageNumber: Int,
        totalPages: Int
    ) {
        canvas.drawColor(Color.WHITE)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val headerFillPaint = Paint().apply {
            color = Color.parseColor("#EEF3EE")
            style = Paint.Style.FILL
        }
        val totalFillPaint = Paint().apply {
            color = Color.parseColor("#FAF3DE")
            style = Paint.Style.FILL
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9C7A26")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B4332")
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#222222")
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111111")
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111111")
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val cellRightPaint = Paint(cellTextPaint).apply {
            textAlign = Paint.Align.RIGHT
        }
        val cellCenterPaint = Paint(cellTextPaint).apply {
            textAlign = Paint.Align.CENTER
        }

        // Top Form Header matching reference photo
        canvas.drawText("kencana lestari", MARGIN_X, MARGIN_TOP + 10f, brandPaint)
        canvas.drawText("CARLOG FORM", MARGIN_X + 105f, MARGIN_TOP + 10f, titlePaint)
        canvas.drawText("PT. KENCANA MAKMUR LESTARI", MARGIN_X + 105f, MARGIN_TOP + 22f, titlePaint)

        canvas.drawText(
            "Lokasi Kerja : ${data.sheet.lokasiKerja.ifBlank { "-" }}",
            MARGIN_X + 105f,
            MARGIN_TOP + 36f,
            labelPaint
        )
        canvas.drawText(
            "Nama Driver  : ${data.sheet.namaDriver.ifBlank { "-" }}",
            MARGIN_X + 105f,
            MARGIN_TOP + 48f,
            labelPaint
        )
        canvas.drawText(
            "Bulan : ${data.month.displayLabel}",
            PAGE_WIDTH - MARGIN_X - 180f,
            MARGIN_TOP + 48f,
            labelPaint
        )
        if (totalPages > 1) {
            canvas.drawText(
                "Hal. $pageNumber/$totalPages",
                PAGE_WIDTH - MARGIN_X - 45f,
                MARGIN_TOP + 12f,
                labelPaint
            )
        }

        // Table Geometry (total width = 786pt)
        val tableTop = MARGIN_TOP + 60f
        val colWidths = floatArrayOf(
            78f, // Hari/Tanggal
            68f, // No. Kendaraan
            42f, // Berangkat Jam
            54f, // Berangkat KM
            42f, // Tiba Jam
            54f, // Tiba KM
            116f, // Destinasi Dari
            116f, // Destinasi Ke
            68f, // Biaya Tol
            68f, // Biaya Parkir
            80f  // Nama User
        )
        val tableWidth = colWidths.sum()
        val headerRowHeight = 16f
        val totalHeaderHeight = headerRowHeight * 2f

        val colStarts = FloatArray(colWidths.size + 1)
        colStarts[0] = MARGIN_X
        for (i in colWidths.indices) {
            colStarts[i + 1] = colStarts[i] + colWidths[i]
        }

        // Draw Table Header Background
        canvas.drawRect(MARGIN_X, tableTop, MARGIN_X + tableWidth, tableTop + totalHeaderHeight, headerFillPaint)
        canvas.drawRect(MARGIN_X, tableTop, MARGIN_X + tableWidth, tableTop + totalHeaderHeight, borderPaint)

        // Merged vertical headers: Hari/Tanggal (0), No. Kendaraan (1), Nama User (10)
        drawCenteredText(canvas, "Hari/Tanggal", colStarts[0], colStarts[1], tableTop, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "No. Kendaraan", colStarts[1], colStarts[2], tableTop, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Nama User", colStarts[10], colStarts[11], tableTop, tableTop + totalHeaderHeight, boldCenterPaint)

        // Vertical dividers across full header
        for (idx in listOf(1, 2, 4, 6, 8, 9, 10)) {
            canvas.drawLine(colStarts[idx], tableTop, colStarts[idx], tableTop + totalHeaderHeight, borderPaint)
        }

        // Sub-header horizontal divider from col 2 to col 10
        val midY = tableTop + headerRowHeight
        canvas.drawLine(colStarts[2], midY, colStarts[10], midY, borderPaint)

        // Sub-column dividers
        for (idx in listOf(3, 5, 7)) {
            canvas.drawLine(colStarts[idx], midY, colStarts[idx], tableTop + totalHeaderHeight, borderPaint)
        }

        // Group Headers
        drawCenteredText(canvas, "Berangkat", colStarts[2], colStarts[4], tableTop, midY, boldCenterPaint)
        drawCenteredText(canvas, "Tiba", colStarts[4], colStarts[6], tableTop, midY, boldCenterPaint)
        drawCenteredText(canvas, "Destinasi", colStarts[6], colStarts[8], tableTop, midY, boldCenterPaint)
        drawCenteredText(canvas, "Biaya Tol", colStarts[8], colStarts[9], tableTop, midY, boldCenterPaint)
        drawCenteredText(canvas, "Biaya Parkir", colStarts[9], colStarts[10], tableTop, midY, boldCenterPaint)

        // Sub-headers
        drawCenteredText(canvas, "Jam", colStarts[2], colStarts[3], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "KM", colStarts[3], colStarts[4], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Jam", colStarts[4], colStarts[5], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "KM", colStarts[5], colStarts[6], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Dari", colStarts[6], colStarts[7], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Ke", colStarts[7], colStarts[8], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Rp.", colStarts[8], colStarts[9], midY, tableTop + totalHeaderHeight, boldCenterPaint)
        drawCenteredText(canvas, "Rp.", colStarts[9], colStarts[10], midY, tableTop + totalHeaderHeight, boldCenterPaint)

        // Data Rows
        val rowHeight = 20f
        var currentY = tableTop + totalHeaderHeight
        val minDisplayRows = 16
        val totalRowsToDraw = maxOf(pageEntries.size, minDisplayRows)

        for (r in 0 until totalRowsToDraw) {
            val rowBottom = currentY + rowHeight
            canvas.drawRect(MARGIN_X, currentY, MARGIN_X + tableWidth, rowBottom, borderPaint)
            for (c in 1 until colWidths.size) {
                canvas.drawLine(colStarts[c], currentY, colStarts[c], rowBottom, borderPaint)
            }

            val entry = pageEntries.getOrNull(r)
            if (entry != null) {
                val textY = currentY + 13f
                canvas.drawText(fitText(entry.hariTanggal, colWidths[0] - 6f, cellTextPaint), colStarts[0] + 3f, textY, cellTextPaint)
                canvas.drawText(fitText(entry.noKendaraan, colWidths[1] - 4f, cellCenterPaint), (colStarts[1] + colStarts[2]) / 2f, textY, cellCenterPaint)
                canvas.drawText(entry.jamBerangkat.ifBlank { "-" }, (colStarts[2] + colStarts[3]) / 2f, textY, cellCenterPaint)
                canvas.drawText(CarlogFormatters.formatNumber(entry.kmBerangkat), colStarts[4] - 3f, textY, cellRightPaint)
                canvas.drawText(entry.jamTiba.ifBlank { "-" }, (colStarts[4] + colStarts[5]) / 2f, textY, cellCenterPaint)
                canvas.drawText(CarlogFormatters.formatNumber(entry.kmTiba), colStarts[6] - 3f, textY, cellRightPaint)
                canvas.drawText(fitText(entry.destinasiDari, colWidths[6] - 6f, cellTextPaint), colStarts[6] + 3f, textY, cellTextPaint)
                canvas.drawText(fitText(entry.destinasiKe, colWidths[7] - 6f, cellTextPaint), colStarts[7] + 3f, textY, cellTextPaint)
                val tolStr = if (entry.biayaTol > 0) CarlogFormatters.formatNumber(entry.biayaTol) else "-"
                val parkirStr = if (entry.biayaParkir > 0) CarlogFormatters.formatNumber(entry.biayaParkir) else "-"
                canvas.drawText(tolStr, colStarts[9] - 3f, textY, cellRightPaint)
                canvas.drawText(parkirStr, colStarts[10] - 3f, textY, cellRightPaint)
                canvas.drawText(fitText(entry.namaUser, colWidths[10] - 6f, cellTextPaint), colStarts[10] + 3f, textY, cellTextPaint)
            }
            currentY = rowBottom
        }

        // Totals Row on last page
        if (isLastPage) {
            val totalRowBottom = currentY + rowHeight
            canvas.drawRect(MARGIN_X, currentY, MARGIN_X + tableWidth, totalRowBottom, totalFillPaint)
            canvas.drawRect(MARGIN_X, currentY, MARGIN_X + tableWidth, totalRowBottom, borderPaint)
            for (c in listOf(8, 9, 10)) {
                canvas.drawLine(colStarts[c], currentY, colStarts[c], totalRowBottom, borderPaint)
            }
            val textY = currentY + 13f
            val summaryLabel = "TOTAL (${data.totalPerjalanan} Perjalanan, ${CarlogFormatters.formatNumber(data.totalJarakKm)} KM)"
            val rightAlignedSummary = Paint(boldCenterPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(summaryLabel, colStarts[8] - 6f, textY, rightAlignedSummary)
            canvas.drawText(CarlogFormatters.formatNumber(data.totalBiayaTol), colStarts[9] - 3f, textY, rightAlignedSummary)
            canvas.drawText(CarlogFormatters.formatNumber(data.totalBiayaParkir), colStarts[10] - 3f, textY, rightAlignedSummary)
            canvas.drawText(CarlogFormatters.formatRupiah(data.totalBiayaTol + data.totalBiayaParkir), colStarts[11] - 3f, textY, rightAlignedSummary)
            currentY = totalRowBottom
        }

        // Bottom Signature / Approval Block matching photo
        val sigTop = currentY + 18f
        val sigColW = 100f
        val sigHeaderH = 16f
        val sigBodyH = 44f
        val sigLabels = listOf("Dibuat Oleh", "Diperiksa Oleh", "Disetujui Oleh")
        val sigRoles = listOf("Driver", "Admin", "Koordinator")
        val sigNames = listOf(data.sheet.dibuatOleh, data.sheet.diperiksaOleh, data.sheet.disetujuiOleh)

        for (i in 0..2) {
            val left = MARGIN_X + i * sigColW
            val right = left + sigColW
            canvas.drawRect(left, sigTop, right, sigTop + sigHeaderH, headerFillPaint)
            canvas.drawRect(left, sigTop, right, sigTop + sigHeaderH, borderPaint)
            drawCenteredText(canvas, sigLabels[i], left, right, sigTop, sigTop + sigHeaderH, boldCenterPaint)

            canvas.drawRect(left, sigTop + sigHeaderH, right, sigTop + sigHeaderH + sigBodyH, borderPaint)
            if (sigNames[i].isNotBlank()) {
                drawCenteredText(
                    canvas,
                    fitText(sigNames[i], sigColW - 8f, cellCenterPaint),
                    left,
                    right,
                    sigTop + sigHeaderH + 4f,
                    sigTop + sigHeaderH + sigBodyH - 14f,
                    cellCenterPaint
                )
            }
            drawCenteredText(
                canvas,
                sigRoles[i],
                left,
                right,
                sigTop + sigHeaderH + sigBodyH - 16f,
                sigTop + sigHeaderH + sigBodyH,
                boldCenterPaint
            )
        }
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float,
        paint: Paint
    ) {
        val x = (left + right) / 2f
        val fm = paint.fontMetrics
        val y = (top + bottom) / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, x, y, paint)
    }

    private fun fitText(text: String, maxWidth: Float, paint: Paint): String {
        if (paint.measureText(text) <= maxWidth) return text
        var trimmed = text
        while (trimmed.isNotEmpty() && paint.measureText("$trimmed…") > maxWidth) {
            trimmed = trimmed.dropLast(1)
        }
        return if (trimmed.isEmpty()) "" else "$trimmed…"
    }
}
