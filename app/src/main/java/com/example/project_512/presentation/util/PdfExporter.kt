package com.example.project_512.presentation.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.project_512.domain.model.ScheduleReportModel

object PdfExporter {

    /**
     * Экспортирует данные расписания в PDF файл через системный сервис печати.
     * @param title Заголовок документа (например, "Расписание: Иванов И.И.")
     * @param data Список ячеек расписания
     */
    fun exportScheduleToPdf(context: Context, title: String, data: List<ScheduleReportModel>) {
        // 1. Генерируем HTML контент на основе данных
        val htmlContent = generateHtml(title, data)

        // 2. Создаем WebView для рендеринга HTML (он не будет виден на экране)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                // 3. Как только HTML отрисован, вызываем менеджер печати
                createWebPrintJob(context, view, title)
            }
        }

        // Загружаем контент
        webView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null)
    }

    private fun createWebPrintJob(context: Context, webView: WebView, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        printManager?.let {
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            val builder = PrintAttributes.Builder()

            // Настраиваем параметры страницы (A4)
            builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4)

            // Запускаем процесс печати. Пользователь увидит системный диалог,
            // где сможет выбрать "Сохранить как PDF".
            it.print(
                jobName,
                printAdapter,
                builder.build()
            )
        }
    }

    private fun generateHtml(title: String, data: List<ScheduleReportModel>): String {
        val timeSlots = data.distinctBy { it.timeSlotId }.sortedBy { it.timeSlotId }
        val days = listOf(1, 2, 3, 4, 5, 6)
        val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
        val scheduleMap = data.associateBy { "${it.timeSlotId}-${it.dayOfWeekId}" }
        val css = """
            <style>
                body { font-family: Roboto, sans-serif; padding: 20px; color: #333; }
                h1 { text-align: center; color: #2c3e50; font-size: 24px; margin-bottom: 5px; }
                .subtitle { text-align: center; color: #7f8c8d; font-size: 14px; margin-bottom: 20px; }
                
                table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 12px; }
                
                th, td { 
                    border: 1px solid #bdc3c7; 
                    padding: 8px; 
                    text-align: center; 
                    vertical-align: middle;
                }
                
                th { 
                    background-color: #ecf0f1; 
                    font-weight: bold; 
                    color: #2c3e50;
                }
                
                /* Колонка времени */
                .time-col { 
                    background-color: #f9f9f9; 
                    font-weight: bold; 
                    width: 80px; 
                    color: #555;
                }
                
                /* Статусы */
                .busy { 
                    background-color: #FFEBEE; /* Светло-красный фон */
                    color: #C62828;            /* Темно-красный текст */
                    font-weight: bold;
                }
                
                .free { 
                    background-color: #E8F5E9; /* Светло-зеленый фон */
                    color: #2E7D32;            /* Темно-зеленый текст */
                }
                
                .stats-container {
                    margin-top: 30px;
                    padding: 15px;
                    background-color: #f8f9fa;
                    border-radius: 8px;
                    text-align: center;
                }
                
                .footer {
                    margin-top: 30px;
                    text-align: right;
                    font-size: 10px;
                    color: #999;
                }
            </style>
        """.trimIndent()
        val sb = StringBuilder()
        sb.append("<html><head>$css</head><body>")
        sb.append("<h1>$title</h1>")
        sb.append("<div class='subtitle'>Отчет о загруженности</div>")

        sb.append("<table>")


        sb.append("<tr><th>Время</th>")
        dayNames.forEach { sb.append("<th>$it</th>") }
        sb.append("</tr>")

        // Строки (Временные слоты)
        timeSlots.forEach { slot ->
            sb.append("<tr>")
            // Ячейка времени (используем display name если есть, или ID)
            val timeText = slot.timeSlotDisplay ?: "${slot.timeSlotId} пара"
            sb.append("<td class='time-col'>$timeText</td>")

            // Ячейки дней
            days.forEach { dayId ->
                val item = scheduleMap["${slot.timeSlotId}-$dayId"]
                val isBusy = item?.isBusy ?: false

                if (isBusy) {
                    // Если есть доп. инфо (предмет, группа), можно вывести её
                    // В простой модели отчета это может быть просто флаг
                    sb.append("<td class='busy'>✕ Занято</td>")
                } else {
                    sb.append("<td class='free'>✓ Свободно</td>")
                }
            }
            sb.append("</tr>")
        }
        sb.append("</table>")


        val totalCells = timeSlots.size * days.size
        val busyCount = data.count { it.isBusy }
        val freeCount = totalCells - busyCount
        val busyPercent = if (totalCells > 0) (busyCount.toDouble() / totalCells * 100) else 0.0

        sb.append("""
            <div class='stats-container'>
                <p><b>Статистика:</b> Занято слотов: $busyCount, Свободно: $freeCount</p>
                <p>Общая загруженность: <b>${"%.1f".format(busyPercent)}%</b></p>
            </div>
            <div class='footer'>Сгенерировано приложением SmartSchedule</div>
        """.trimIndent())

        sb.append("</body></html>")
        return sb.toString()
    }
}