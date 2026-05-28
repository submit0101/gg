package com.example.project_512.data.repository
import DynamicReportFilterDto
import android.util.Log
import com.example.project_512.data.mapper.ReportMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.domain.model.CabinetUsageReportModel
import com.example.project_512.domain.model.DynamicReportResult
import com.example.project_512.domain.model.GroupUsageReportModel
import com.example.project_512.domain.model.MethodicalWindowRow
import com.example.project_512.domain.model.ScheduleReportModel
import com.example.project_512.domain.model.TeacherUsageReportModel
import com.example.project_512.domain.repository.IReportRepository


class ReportRepositoryImpl(private val api: ApiService) : IReportRepository {

    override suspend fun getCabinetUsageReport(buildingId: Int?, weekTypeId: Int?, dayOfWeekId: Int?): List<CabinetUsageReportModel> {
        val dtos = api.getCabinetUsageReport(buildingId, weekTypeId, dayOfWeekId)
        return ReportMapper.mapCabinetUsageList(dtos)
    }

    override suspend fun getCabinetScheduleReport(cabinetId: Int, weekTypeId: Int): List<ScheduleReportModel> {
        val dtos = api.getCabinetScheduleReport(cabinetId, weekTypeId)
        return ReportMapper.mapScheduleList(dtos)
    }

    override suspend fun getTeacherUsageReport(weekTypeId: Int?, dayOfWeekId: Int?): List<TeacherUsageReportModel> {
        val dtos = api.getTeacherUsageReport(weekTypeId, dayOfWeekId)
        return ReportMapper.mapTeacherUsageList(dtos)
    }

    override suspend fun getTeacherScheduleReport(teacherId: Int, weekTypeId: Int): List<ScheduleReportModel> {
        val dtos = api.getTeacherScheduleReport(teacherId, weekTypeId)
        return ReportMapper.mapScheduleList(dtos)
    }

    override suspend fun getGroupUsageReport(dayOfWeekId: Int?, weekTypeId: Int?): List<GroupUsageReportModel> {
        val dtos = api.getGroupUsageReport(dayOfWeekId, weekTypeId)
        return ReportMapper.mapGroupUsageList(dtos)
    }
    override suspend fun getMethodicalWindows(teacherIds: List<Int>, weekTypeId: Int): List<MethodicalWindowRow> {
        return try {
            val response = api.getMethodicalWindows(teacherIds, weekTypeId)
            ReportMapper.mapMethodicalWindows(response)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getCrossTabReport(rowField: String, columnField: String, weekTypeId: Int?): DynamicReportResult? {
        return try {
            val filter = DynamicReportFilterDto(rowField, columnField, weekTypeId)
            val response = api.getCrossTabReport(filter)
            ReportMapper.mapCrossTab(response)
        } catch (e: Exception) {
            null
        }
    }

}