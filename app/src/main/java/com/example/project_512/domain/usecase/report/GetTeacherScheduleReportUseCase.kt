package com.example.project_512.domain.usecase.report
import com.example.project_512.domain.repository.IReportRepository
class GetTeacherScheduleReportUseCase(private val repository: IReportRepository) {
    suspend operator fun invoke(teacherId: Int, weekTypeId: Int) =
        repository.getTeacherScheduleReport(teacherId, weekTypeId)
}