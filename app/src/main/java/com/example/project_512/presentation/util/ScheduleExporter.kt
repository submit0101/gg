package com.example.project_512.presentation.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.View.MeasureSpec
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.project_512.domain.model.Schedule
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

object HtmlScheduleExporter {

    private const val A4_WIDTH = 1122
    private const val A4_HEIGHT = 793

    fun exportAndShare(context: Context, schedule: Schedule, title: String) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            generatePdf(context, schedule, title)
        } else {
            Handler(Looper.getMainLooper()).post {
                generatePdf(context, schedule, title)
            }
        }
    }

    private fun generatePdf(context: Context, schedule: Schedule, title: String) {
        val webView = WebView(context)


        webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)

        val htmlContent = buildHtml(schedule, title)

        webView.settings.apply {
            javaScriptEnabled = false
            loadWithOverviewMode = true
            useWideViewPort = true
            domStorageEnabled = true
            textZoom = 80
        }
        webView.layout(0, 0, A4_WIDTH, A4_HEIGHT)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                Handler(Looper.getMainLooper()).postDelayed({
                    createPdfFromWebView(context, view)
                }, 400)
            }
        }

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
    }

    private fun createPdfFromWebView(context: Context, view: WebView) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val widthSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)

        view.measure(widthSpec, heightSpec)

        val contentWidth = view.measuredWidth
        val contentHeight = view.measuredHeight


        view.layout(0, 0, contentWidth, contentHeight)


        val scaleX = A4_WIDTH.toFloat() / contentWidth.toFloat()


        val scaleY = if (contentHeight > A4_HEIGHT) {
            A4_HEIGHT.toFloat() / contentHeight.toFloat()
        } else {
            1f
        }


        val finalScale = min(scaleX, scaleY)

        canvas.save()
        canvas.scale(finalScale, finalScale)

        view.draw(canvas)
        canvas.restore()

        pdfDocument.finishPage(page)
        saveAndShare(context, pdfDocument)
    }

    private fun buildHtml(schedule: Schedule, title: String): String {
        val sb = StringBuilder()

        sb.append("""
            <html>
            <head>
            <meta name="viewport" content="width=1122, initial-scale=1.0">
            <style>
                @page { size: landscape; margin: 0; }
                body { 
                    font-family: Roboto, sans-serif; 
                    margin: 10px; 
                    background-color: white;
                    -webkit-print-color-adjust: exact;
                }
                h1 { color: #1e40af; font-size: 24px; margin-bottom: 10px; padding-left: 10px; }
                
                /* ГЛАВНЫЙ ФИКС: Минимальная ширина таблицы */
                table { 
                    width: 100%; 
                    min-width: 1000px; /* Принудительно широкая таблица! */
                    border-collapse: collapse; 
                    table-layout: fixed; 
                    border: 1px solid #cbd5e1;
                }
                
                th { 
                    background-color: #64748b; 
                    color: white; 
                    padding: 4px; 
                    font-size: 14px; 
                    border: 1px solid #94a3b8;
                }
                
                .time-col { 
                    width: 75px; /* Фикс ширины времени */
                    background-color: #f1f5f9; 
                    font-weight: bold; 
                    font-size: 11px; 
                    text-align: center; 
                    vertical-align: middle; 
                    border: 1px solid #cbd5e1;
                    white-space: nowrap; 
                }
                
                td { 
                    border: 1px solid #cbd5e1; 
                    vertical-align: top; 
                    padding: 2px; 
                    height: 90px; 
                    background-color: white;
                    overflow: hidden;
                }
                
                .lesson-card {
                    padding: 2px 4px;
                    margin-bottom: 1px;
                    border-radius: 4px;
                    background-color: #f8fafc;
                    border-left: 4px solid #cbd5e1;
                    font-size: 10px;
                    box-shadow: 0 1px 2px rgba(0,0,0,0.1);
                    page-break-inside: avoid;
                }
                
                .subject { font-weight: bold; font-size: 11px; color: #1e293b; display: block; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
                .teacher { font-size: 10px; color: #475569; margin-top: 1px; }
                .room { font-size: 9px; color: #64748b; text-align: right; margin-top: 0px; font-weight: 600;}

                .w-num { border-left-color: #059669; background-color: #ecfdf5; }
                .w-den { border-left-color: #2563eb; background-color: #eff6ff; }
                .w-all { border-left-color: #f59e0b; background-color: #fffbeb; }
            </style>
            </head>
            <body>
        """)

        sb.append("<h1>$title</h1>")
        sb.append("<table>")

        sb.append("<tr><th style='width:75px'>Время</th>")
        val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
        days.forEach { sb.append("<th>$it</th>") }
        sb.append("</tr>")

        var maxPairs = 4
        // Проверяем все дни
        for (i in 1..6) {
            val count = schedule.schedule[i]?.size ?: 0
            if (count > maxPairs) maxPairs = count
        }

        for (slotIdx in 0 until maxPairs) {
            sb.append("<tr>")

            val time = findTime(schedule, slotIdx + 1)
            sb.append("<td class='time-col'>${time}</td>")

            for (dayId in 1..6) {
                sb.append("<td>")
                val lessons = schedule.schedule[dayId]?.getOrNull(slotIdx)?.lessons ?: emptyList()

                lessons.forEach { lesson ->
                    val styleClass = when(lesson.weekTypeId) {
                        1 -> "w-num"
                        2 -> "w-den"
                        else -> "w-all"
                    }
                    val teacherShort = getShortName(lesson.teacherFullName)
                    val building = if (lesson.buildingName?.isNotEmpty() == true) "(${lesson.buildingName})" else ""

                    sb.append("""
                        <div class="lesson-card $styleClass">
                            <span class="subject">${lesson.subjectTitle}</span>
                            <div class="teacher">$teacherShort</div>
                            <div class="room">Каб. ${lesson.cabinetNumber} $building</div>
                        </div>
                    """)
                }
                sb.append("</td>")
            }
            sb.append("</tr>")
        }

        sb.append("</table></body></html>")
        return sb.toString()
    }

    private fun findTime(schedule: Schedule, slotId: Int): String {
        for (dayId in 1..6) {
            val slots = schedule.schedule[dayId] ?: continue
            if (slotId <= slots.size) return slots[slotId - 1].timeSlotDisplay
        }
        return ""
    }

    private fun getShortName(full: String): String {
        if (full.isEmpty()) return ""
        val parts = full.split(" ")
        return if (parts.size > 1) "${parts[0]} ${parts[1].take(1)}." else parts[0]
    }

    private fun saveAndShare(context: Context, document: PdfDocument) {
        val fileName = "Schedule_Report_${System.currentTimeMillis()}.pdf"
        val file = File(context.cacheDir, fileName)

        try { document.writeTo(FileOutputStream(file)) }
        catch (e: Exception) { e.printStackTrace() }
        finally { document.close() }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Отчет (PDF)"))
    }
}