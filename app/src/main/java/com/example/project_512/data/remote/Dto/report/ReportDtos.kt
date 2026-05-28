//лень сепарировать dtoхи по этому один файл для отчётов
package com.example.project_512.data.remote.Dto.report
import com.google.gson.annotations.SerializedName

// 1. Для сетки расписания (подходит и для учителей, и для кабинетов)
data class ScheduleReportDto(
    @SerializedName("dayOfWeekId") val dayOfWeekId: Int,
    @SerializedName("dayName") val dayName: String?,
    @SerializedName("timeSlotId") val timeSlotId: Int,
    @SerializedName("timeSlotDisplay") val timeSlotDisplay: String?,
    @SerializedName("isBusy") val isBusy: Boolean
)

// 2. Статистика учителя
data class TeacherUsageReportDto(
    @SerializedName("teacherFullName") val teacherFullName: String,
    @SerializedName("totalLessons") val totalLessons: Int,
    @SerializedName("maxPossibleLessons") val maxPossibleLessons: Int,
    @SerializedName("usagePercentage") val usagePercentage: Double
)

// 3. Статистика кабинета
data class CabinetUsageReportDto(
    @SerializedName("cabinetNumber") val cabinetNumber: String,
    @SerializedName("buildingName") val buildingName: String?,
    @SerializedName("totalLessons") val totalLessons: Int,
    @SerializedName("usagePercentage") val usagePercentage: Double
)

// 4. Статистика группы
data class GroupUsageReportDto(
    @SerializedName("groupName") val groupName: String,
    @SerializedName("totalScheduledLessons") val totalScheduledLessons: Int,
    @SerializedName("maxPossibleLessons") val maxPossibleLessons: Int,
    @SerializedName("usagePercentage") val usagePercentage: Double // В C# decimal, тут Double ок
)