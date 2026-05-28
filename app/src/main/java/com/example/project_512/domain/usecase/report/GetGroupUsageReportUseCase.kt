package com.example.project_512.domain.usecase.report

import com.example.project_512.domain.repository.IReportRepository

class GetGroupUsageReportUseCase(private val repository: IReportRepository) {
    suspend operator fun invoke(dayOfWeekId: Int? = null, weekTypeId: Int? = null) =
        repository.getGroupUsageReport(dayOfWeekId, weekTypeId)
}