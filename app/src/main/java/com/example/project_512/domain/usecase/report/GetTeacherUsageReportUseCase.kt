package com.example.project_512.domain.usecase.report

import com.example.project_512.domain.repository.IReportRepository

class GetTeacherUsageReportUseCase(private val repository: IReportRepository) {
    suspend operator fun invoke(weekTypeId: Int? = null, dayOfWeekId: Int? = null) =
        repository.getTeacherUsageReport(weekTypeId, dayOfWeekId)
    }