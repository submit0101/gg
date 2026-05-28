package com.example.project_512.domain.repository
import com.example.project_512.domain.model.CabinetUsageReportModel
import com.example.project_512.domain.model.DynamicReportResult
import com.example.project_512.domain.model.GroupUsageReportModel
import com.example.project_512.domain.model.MethodicalWindowRow
import com.example.project_512.domain.model.ScheduleReportModel
import com.example.project_512.domain.model.TeacherUsageReportModel
interface IReportRepository {
    suspend fun getCabinetUsageReport(buildingId: Int?, weekTypeId: Int?, dayOfWeekId: Int?): List<CabinetUsageReportModel>
    suspend fun getCabinetScheduleReport(cabinetId: Int, weekTypeId: Int): List<ScheduleReportModel>
    suspend fun getTeacherUsageReport(weekTypeId: Int?, dayOfWeekId: Int?): List<TeacherUsageReportModel>
    suspend fun getTeacherScheduleReport(teacherId: Int, weekTypeId: Int): List<ScheduleReportModel>
    suspend fun getGroupUsageReport(dayOfWeekId: Int?, weekTypeId: Int?): List<GroupUsageReportModel>
    suspend fun getMethodicalWindows(teacherIds: List<Int>, weekTypeId: Int): List<MethodicalWindowRow>
    suspend fun getCrossTabReport(rowField: String, columnField: String, weekTypeId: Int? = null): DynamicReportResult?
}