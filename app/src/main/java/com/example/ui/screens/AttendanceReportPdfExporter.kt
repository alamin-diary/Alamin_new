package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream

data class DailyPdfRow(
  val roll: String,
  val name: String,
  val statusText: String,
  val isPresent: Boolean?,
)

data class SummaryPdfRow(
  val roll: String,
  val name: String,
  val presentText: String,
  val absentText: String,
  val rateText: String,
)

sealed interface AttendanceReportPdfPayload {
  val fileBaseName: String
  val title: String
  val subtitle: String
  val classLabel: String
  val instituteHeader: String
  val teacherFooter: String

  data class Daily(
    override val fileBaseName: String,
    override val title: String,
    override val subtitle: String,
    override val classLabel: String,
    override val instituteHeader: String,
    override val teacherFooter: String,
    val dateDisplay: String,
    val timeDisplay: String?,
    val rows: List<DailyPdfRow>,
  ) : AttendanceReportPdfPayload

  data class SummaryLedger(
    override val fileBaseName: String,
    override val title: String,
    override val subtitle: String,
    override val classLabel: String,
    override val instituteHeader: String,
    override val teacherFooter: String,
    val periodDisplay: String,
    val workingDaysLabel: String,
    val workingDaysValue: String,
    val avgRateLabel: String,
    val avgRateValue: String,
    val rows: List<SummaryPdfRow>,
  ) : AttendanceReportPdfPayload
}

internal fun openReportPrintPreviewAndDownload(
  context: Context,
  payload: AttendanceReportPdfPayload,
  strings: AppStrings,
): Result<Unit> {
  return runCatching {
    val printManager =
      context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        ?: error("Print service unavailable")
    val safeJobName =
      payload.fileBaseName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "attendance_report" }
    val adapter =
      object : PrintDocumentAdapter() {
        override fun onLayout(
          oldAttributes: PrintAttributes?,
          newAttributes: PrintAttributes?,
          cancellationSignal: CancellationSignal?,
          callback: LayoutResultCallback,
          extras: Bundle?,
        ) {
          if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
          }
          val info =
            PrintDocumentInfo.Builder("$safeJobName.pdf")
              .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
              .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
              .build()
          callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
          pages: Array<out PageRange>?,
          destination: ParcelFileDescriptor,
          cancellationSignal: CancellationSignal?,
          callback: WriteResultCallback,
        ) {
          val pdfDoc = buildPdfDocument(context, payload, strings)
          try {
            if (cancellationSignal?.isCanceled == true) {
              callback.onWriteCancelled()
              return
            }
            FileOutputStream(destination.fileDescriptor).use { out ->
              pdfDoc.writeTo(out)
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
          } catch (e: Exception) {
            callback.onWriteFailed(e.localizedMessage ?: "PDF write failed")
          } finally {
            pdfDoc.close()
          }
        }
      }
    printManager.print(safeJobName, adapter, PrintAttributes.Builder().build())
  }
}

internal fun shareReportPdfFile(
  context: Context,
  payload: AttendanceReportPdfPayload,
  strings: AppStrings,
): Result<Unit> {
  return runCatching {
    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val safeName =
      payload.fileBaseName.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "attendance_report" }
    val file = File(dir, "$safeName.pdf")
    val pdfDoc = buildPdfDocument(context, payload, strings)
    try {
      FileOutputStream(file).use { out -> pdfDoc.writeTo(out) }
    } finally {
      pdfDoc.close()
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "${payload.title} - ${payload.classLabel}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, strings.reportSharePdfDesc))
  }
}

private fun buildPdfDocument(
  context: Context,
  payload: AttendanceReportPdfPayload,
  strings: AppStrings,
): PdfDocument {
  val doc = PdfDocument()
  val pageWidth = 595
  val pageHeight = 842
  val margin = 36f
  val contentWidth = pageWidth - margin * 2

  val baseTypeface =
    runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull()
      ?: Typeface.DEFAULT
  val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

  val titlePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldTypeface
      textSize = 18f
      color = Color.rgb(15, 23, 42)
    }
  val subTitlePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = baseTypeface
      textSize = 12f
      color = Color.rgb(71, 85, 105)
    }
  val headerBgPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(226, 238, 234)
    }
  val rowAltPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(248, 250, 252)
    }
  val borderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(203, 213, 225)
      strokeWidth = 1f
      style = Paint.Style.STROKE
    }
  val tableHeaderTextPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldTypeface
      textSize = 11.5f
      color = Color.rgb(15, 76, 58)
    }
  val cellPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = baseTypeface
      textSize = 11.5f
      color = Color.rgb(30, 41, 59)
    }
  val greenPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldTypeface
      textSize = 11.5f
      color = Color.rgb(21, 128, 61)
    }
  val redPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldTypeface
      textSize = 11.5f
      color = Color.rgb(185, 28, 28)
    }
  val mutedPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = baseTypeface
      textSize = 10f
      color = Color.rgb(100, 116, 139)
    }

  var pageNumber = 1
  var currentPage = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
  var canvas = currentPage.canvas
  var y = margin + 16f

  fun drawHeaderOnPage(isFirstPage: Boolean) {
    canvas.drawText(payload.instituteHeader, margin, y, titlePaint)
    y += 18f
    canvas.drawText("${payload.title} • ${payload.classLabel}", margin, y, subTitlePaint)
    y += 16f
    when (payload) {
      is AttendanceReportPdfPayload.Daily -> {
        val dateTimeLine =
          if (!payload.timeDisplay.isNullOrBlank()) {
            "${payload.dateDisplay}  |  ${strings.reportTimePrefix} ${payload.timeDisplay}"
          } else {
            payload.dateDisplay
          }
        canvas.drawText(dateTimeLine, margin, y, subTitlePaint)
        y += 16f
      }
      is AttendanceReportPdfPayload.SummaryLedger -> {
        canvas.drawText(payload.periodDisplay, margin, y, subTitlePaint)
        y += 18f
        if (isFirstPage) {
          canvas.drawRect(margin, y, margin + contentWidth, y + 34f, headerBgPaint)
          canvas.drawRect(margin, y, margin + contentWidth, y + 34f, borderPaint)
          canvas.drawText(
            "${payload.workingDaysLabel}: ${payload.workingDaysValue}",
            margin + 12f,
            y + 21f,
            tableHeaderTextPaint,
          )
          canvas.drawText(
            "${payload.avgRateLabel}: ${payload.avgRateValue}",
            margin + contentWidth * 0.52f,
            y + 21f,
            tableHeaderTextPaint,
          )
          y += 44f
        }
      }
    }
  }

  fun startNewPage() {
    canvas.drawText(payload.teacherFooter, margin, pageHeight - 24f, mutedPaint)
    doc.finishPage(currentPage)
    pageNumber++
    currentPage = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
    canvas = currentPage.canvas
    y = margin + 16f
    drawHeaderOnPage(isFirstPage = false)
  }

  fun fitText(text: String, paint: Paint, maxW: Float): String {
    if (paint.measureText(text) <= maxW) return text
    var end = text.length
    while (end > 1 && paint.measureText("${text.substring(0, end)}…") > maxW) {
      end--
    }
    return "${text.substring(0, end)}…"
  }

  drawHeaderOnPage(isFirstPage = true)

  val rowHeight = 26f
  val headerHeight = 28f

  when (payload) {
    is AttendanceReportPdfPayload.Daily -> {
      fun drawDailyTableHeader() {
        canvas.drawRect(margin, y, margin + contentWidth, y + headerHeight, headerBgPaint)
        canvas.drawRect(margin, y, margin + contentWidth, y + headerHeight, borderPaint)
        canvas.drawText(strings.reportColumnRoll, margin + 10f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.reportColumnName, margin + 82f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.reportColumnStatus, margin + 400f, y + 18f, tableHeaderTextPaint)
        y += headerHeight
      }

      drawDailyTableHeader()
      payload.rows.forEachIndexed { idx, row ->
        if (y + rowHeight > pageHeight - 48f) {
          startNewPage()
          drawDailyTableHeader()
        }
        if (idx % 2 == 1) {
          canvas.drawRect(margin, y, margin + contentWidth, y + rowHeight, rowAltPaint)
        }
        canvas.drawRect(margin, y, margin + contentWidth, y + rowHeight, borderPaint)
        canvas.drawText(fitText(row.roll.ifBlank { "-" }, cellPaint, 60f), margin + 10f, y + 17f, cellPaint)
        canvas.drawText(fitText(row.name, cellPaint, 300f), margin + 82f, y + 17f, cellPaint)
        val statusPaint =
          when (row.isPresent) {
            true -> greenPaint
            false -> redPaint
            null -> mutedPaint
          }
        canvas.drawText(fitText(row.statusText, statusPaint, 110f), margin + 400f, y + 17f, statusPaint)
        y += rowHeight
      }
    }

    is AttendanceReportPdfPayload.SummaryLedger -> {
      fun drawSummaryTableHeader() {
        canvas.drawRect(margin, y, margin + contentWidth, y + headerHeight, headerBgPaint)
        canvas.drawRect(margin, y, margin + contentWidth, y + headerHeight, borderPaint)
        canvas.drawText(strings.reportColumnRoll, margin + 8f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.reportColumnName, margin + 62f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.presentLabel, margin + 275f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.absentLabel, margin + 355f, y + 18f, tableHeaderTextPaint)
        canvas.drawText(strings.reportColumnRate, margin + 448f, y + 18f, tableHeaderTextPaint)
        y += headerHeight
      }

      drawSummaryTableHeader()
      payload.rows.forEachIndexed { idx, row ->
        if (y + rowHeight > pageHeight - 48f) {
          startNewPage()
          drawSummaryTableHeader()
        }
        if (idx % 2 == 1) {
          canvas.drawRect(margin, y, margin + contentWidth, y + rowHeight, rowAltPaint)
        }
        canvas.drawRect(margin, y, margin + contentWidth, y + rowHeight, borderPaint)
        canvas.drawText(fitText(row.roll.ifBlank { "-" }, cellPaint, 48f), margin + 8f, y + 17f, cellPaint)
        canvas.drawText(fitText(row.name, cellPaint, 200f), margin + 62f, y + 17f, cellPaint)
        canvas.drawText(row.presentText, margin + 282f, y + 17f, greenPaint)
        canvas.drawText(row.absentText, margin + 365f, y + 17f, redPaint)
        canvas.drawText(row.rateText, margin + 448f, y + 17f, cellPaint)
        y += rowHeight
      }
    }
  }

  canvas.drawText(payload.teacherFooter, margin, pageHeight - 24f, mutedPaint)
  doc.finishPage(currentPage)
  return doc
}
