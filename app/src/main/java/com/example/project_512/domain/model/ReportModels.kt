
package com.example.project_512.domain.model
data class ScheduleReportModel(
    val dayOfWeekId: Int,
    val dayName: String,
    val timeSlotId: Int,
    val timeSlotDisplay: String,
    val isBusy: Boolean
)

data class TeacherUsageReportModel(
    val teacherFullName: String,
    val totalLessons: Int,
    val maxPossibleLessons: Int,
    val usagePercentage: Double
)

data class CabinetUsageReportModel(
    val cabinetNumber: String,
    val buildingName: String,
    val totalLessons: Int,
    val usagePercentage: Double
)

data class GroupUsageReportModel(
    val groupName: String,
    val totalScheduledLessons: Int,
    val maxPossibleLessons: Int,
    val usagePercentage: Double
)

data class DynamicReportResult(
    val columns: List<String>,
    val rows: List<ReportRow>
)

data class ReportRow(
    val rowHeader: String,
    val cells: List<String>
)


data class MethodicalWindowRow(
    val dayName: String,
    val timeDisplay: String,
    val freeTeachersCount: Int,
    val freeTeachersNames: String
)