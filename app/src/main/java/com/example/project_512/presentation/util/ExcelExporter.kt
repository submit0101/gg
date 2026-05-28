package com.example.project_512.presentation.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.model.CabinetUsageReportModel
import com.example.project_512.domain.model.GroupUsageReportModel
import com.example.project_512.domain.model.TeacherUsageReportModel
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

object ExcelExporter {

    // --- ЭКСПОРТ ГРУПП ---
    fun exportGroups(context: Context, data: List<GroupUsageReportModel>) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Отчет по группам")

        // Создаем стили
        val headerStyle = createHeaderStyle(workbook)
        val normalStyle = createNormalStyle(workbook)
        val redStyle = createColorStyle(workbook, IndexedColors.RED)
        val greenStyle = createColorStyle(workbook, IndexedColors.GREEN)

        // Заголовки
        val headers = listOf("Группа", "Занято пар", "Всего слотов", "Загруженность %")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(title)
            cell.cellStyle = headerStyle
        }

        // Данные
        data.forEachIndexed { index, item ->
            val row = sheet.createRow(index + 1)

            createCell(row, 0, item.groupName, normalStyle)
            createCell(row, 1, item.totalScheduledLessons.toString(), normalStyle)
            createCell(row, 2, item.maxPossibleLessons.toString(), normalStyle)

            // Цветной процент
            val percentStyle = if (item.usagePercentage > 80) redStyle else greenStyle
            createCell(row, 3, "${"%.1f".format(item.usagePercentage)}%", percentStyle)
        }

        // 🔥 ИСПРАВЛЕНИЕ: Используем фиксированную ширину вместо autoSizeColumn
        setFixedColumns(sheet, headers.size)
        shareFile(context, workbook, "groups_report")
    }

    // --- ЭКСПОРТ ПРЕПОДАВАТЕЛЕЙ ---
    fun exportTeachers(context: Context, data: List<TeacherUsageReportModel>) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Отчет по преподавателям")
        val headerStyle = createHeaderStyle(workbook)
        val normalStyle = createNormalStyle(workbook)
        val redStyle = createColorStyle(workbook, IndexedColors.RED)
        val greenStyle = createColorStyle(workbook, IndexedColors.GREEN)

        val headers = listOf("Преподаватель", "Пар", "Максимум", "Нагрузка %")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(title)
            cell.cellStyle = headerStyle
        }

        data.forEachIndexed { index, item ->
            val row = sheet.createRow(index + 1)
            createCell(row, 0, item.teacherFullName, normalStyle)
            createCell(row, 1, item.totalLessons.toString(), normalStyle)
            createCell(row, 2, item.maxPossibleLessons.toString(), normalStyle)

            val percentStyle = if (item.usagePercentage > 80) redStyle else greenStyle
            createCell(row, 3, "${"%.1f".format(item.usagePercentage)}%", percentStyle)
        }

        setFixedColumns(sheet, headers.size)
        shareFile(context, workbook, "teachers_report")
    }

    // --- ЭКСПОРТ КАБИНЕТОВ (ЗАНЯТОСТЬ) ---
    fun exportCabinetsUsage(context: Context, data: List<CabinetUsageReportModel>) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Занятость кабинетов")
        val headerStyle = createHeaderStyle(workbook)
        val normalStyle = createNormalStyle(workbook)
        val redStyle = createColorStyle(workbook, IndexedColors.RED)
        val greenStyle = createColorStyle(workbook, IndexedColors.GREEN)

        val headers = listOf("Номер", "Корпус", "Пар", "Загруженность %")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(title)
            cell.cellStyle = headerStyle
        }

        data.forEachIndexed { index, item ->
            val row = sheet.createRow(index + 1)
            createCell(row, 0, item.cabinetNumber, normalStyle)
            createCell(row, 1, item.buildingName ?: "-", normalStyle)
            createCell(row, 2, item.totalLessons.toString(), normalStyle)

            val percentStyle = if (item.usagePercentage > 80) redStyle else greenStyle
            createCell(row, 3, "${"%.1f".format(item.usagePercentage)}%", percentStyle)
        }

        setFixedColumns(sheet, headers.size)
        shareFile(context, workbook, "cabinets_usage")
    }

    // --- ЭКСПОРТ СВОБОДНЫХ КАБИНЕТОВ ---
    fun exportFreeCabinets(context: Context, data: List<Cabinet>) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Свободные кабинеты")
        val headerStyle = createHeaderStyle(workbook)
        val normalStyle = createNormalStyle(workbook)

        val headers = listOf("Номер", "Корпус", "Вместимость", "Оборудование")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(title)
            cell.cellStyle = headerStyle
        }

        data.forEachIndexed { index, item ->
            val row = sheet.createRow(index + 1)
            createCell(row, 0, item.number, normalStyle)
            createCell(row, 1, item.buildingName ?: "Не указан", normalStyle)
            createCell(row, 2, item.capacity?.toString() ?: "0", normalStyle)
            createCell(row, 3, item.equipment ?: "-", normalStyle)
        }

        setFixedColumns(sheet, headers.size)
        shareFile(context, workbook, "free_cabinets")
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ ---

    private fun createCell(row: org.apache.poi.ss.usermodel.Row, index: Int, value: String, style: org.apache.poi.ss.usermodel.CellStyle) {
        val cell = row.createCell(index)
        cell.setCellValue(value)
        cell.cellStyle = style
    }

    private fun createHeaderStyle(wb: XSSFWorkbook): XSSFCellStyle {
        val style = wb.createCellStyle()
        val font = wb.createFont()
        font.bold = true
        font.fontHeightInPoints = 12.toShort()
        font.color = IndexedColors.WHITE.index
        style.setFont(font)

        style.fillForegroundColor = IndexedColors.ROYAL_BLUE.index
        style.fillPattern = FillPatternType.SOLID_FOREGROUND
        style.alignment = HorizontalAlignment.CENTER
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        return style
    }

    private fun createNormalStyle(wb: XSSFWorkbook): XSSFCellStyle {
        val style = wb.createCellStyle()
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        style.alignment = HorizontalAlignment.CENTER
        return style
    }

    private fun createColorStyle(wb: XSSFWorkbook, color: IndexedColors): XSSFCellStyle {
        val style = wb.createCellStyle()
        val font = wb.createFont()
        font.bold = true
        font.color = color.index
        style.setFont(font)
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        style.alignment = HorizontalAlignment.CENTER
        return style
    }

    private fun setFixedColumns(sheet: org.apache.poi.ss.usermodel.Sheet, count: Int) {
        for (i in 0 until count) {
            sheet.setColumnWidth(i, 20 * 256)
        }
    }

    private fun shareFile(context: Context, workbook: XSSFWorkbook, fileName: String) {
        try {
            val file = File(context.cacheDir, "$fileName.xlsx")
            val out = FileOutputStream(file)
            workbook.write(out)
            out.close()
            workbook.close()

            val uri = FileProvider.getUriForFile(
                context,
                "com.example.project_512.provider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Экспорт в Excel"))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}