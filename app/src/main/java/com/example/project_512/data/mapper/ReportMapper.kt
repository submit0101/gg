package com.example.project_512.data.mapper
import DynamicReportResultDto
import MethodicalWindowReportDto
import com.example.project_512.data.remote.Dto.report.CabinetUsageReportDto
import com.example.project_512.data.remote.Dto.report.GroupUsageReportDto
import com.example.project_512.data.remote.Dto.report.ScheduleReportDto
import com.example.project_512.data.remote.Dto.report.TeacherUsageReportDto
import com.example.project_512.domain.model.CabinetUsageReportModel
import com.example.project_512.domain.model.DynamicReportResult
import com.example.project_512.domain.model.GroupUsageReportModel
import com.example.project_512.domain.model.MethodicalWindowRow
import com.example.project_512.domain.model.ReportRow
import com.example.project_512.domain.model.ScheduleReportModel
import com.example.project_512.domain.model.TeacherUsageReportModel


object ReportMapper {


    fun map(dto: ScheduleReportDto): ScheduleReportModel {
        return ScheduleReportModel(
            dayOfWeekId = dto.dayOfWeekId,
            dayName = dto.dayName ?: "",
            timeSlotId = dto.timeSlotId,
            timeSlotDisplay = dto.timeSlotDisplay ?: "",
            isBusy = dto.isBusy
        )
    }

    fun mapScheduleList(dtos: List<ScheduleReportDto>): List<ScheduleReportModel> {
        return dtos.map { map(it) }
    }


    fun map(dto: TeacherUsageReportDto): TeacherUsageReportModel {
        return TeacherUsageReportModel(
            teacherFullName = dto.teacherFullName,
            totalLessons = dto.totalLessons,
            maxPossibleLessons = dto.maxPossibleLessons,
            usagePercentage = dto.usagePercentage
        )
    }

    fun mapTeacherUsageList(dtos: List<TeacherUsageReportDto>): List<TeacherUsageReportModel> {
        return dtos.map { map(it) }
    }


    fun map(dto: CabinetUsageReportDto): CabinetUsageReportModel {
        return CabinetUsageReportModel(
            cabinetNumber = dto.cabinetNumber,
            buildingName = dto.buildingName ?: "",
            totalLessons = dto.totalLessons,
            usagePercentage = dto.usagePercentage
        )
    }

    fun mapCabinetUsageList(dtos: List<CabinetUsageReportDto>): List<CabinetUsageReportModel> {
        return dtos.map { map(it) }
    }


    fun map(dto: GroupUsageReportDto): GroupUsageReportModel {
        return GroupUsageReportModel(
            groupName = dto.groupName,
            totalScheduledLessons = dto.totalScheduledLessons,
            maxPossibleLessons = dto.maxPossibleLessons,
            usagePercentage = dto.usagePercentage
        )
    }

    fun mapGroupUsageList(dtos: List<GroupUsageReportDto>): List<GroupUsageReportModel> {
        return dtos.map { map(it) }
    }
    fun mapMethodicalWindows(dto: MethodicalWindowReportDto): List<MethodicalWindowRow> {
        return dto.rows?.map {
            MethodicalWindowRow(
                dayName = it.dayName ?: "Неизвестно",
                timeDisplay = it.timeDisplay ?: "Неизвестно",
                freeTeachersCount = it.freeTeachersCount ?: 0,
                freeTeachersNames = it.freeTeachersNames ?: "Никого"
            )
        } ?: emptyList()
    }
    fun mapCrossTab(dto: DynamicReportResultDto): DynamicReportResult {
        val columnHeaders = dto.columns ?: emptyList()

        return DynamicReportResult(
            columns = columnHeaders,
            rows = dto.rows?.map { rowDto ->
                ReportRow(
                    rowHeader = rowDto.rowName ?: "—",
                    cells = columnHeaders.map { colName ->
                        rowDto.values?.get(colName) ?: "0"
                    }
                )
            } ?: emptyList()
        )
    }

}