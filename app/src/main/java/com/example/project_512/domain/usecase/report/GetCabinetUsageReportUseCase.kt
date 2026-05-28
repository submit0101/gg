package com.example.project_512.domain.usecase.report

import com.example.project_512.domain.repository.IReportRepository

class GetCabinetUsageReportUseCase(private val repository: IReportRepository) {
    suspend operator fun invoke(buildingId: Int? = null, weekTypeId: Int? = null, dayOfWeekId: Int? = null) =
        repository.getCabinetUsageReport(buildingId, weekTypeId, dayOfWeekId)
    }