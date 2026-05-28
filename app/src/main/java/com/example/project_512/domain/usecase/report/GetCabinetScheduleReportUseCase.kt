package com.example.project_512.domain.usecase.report

import com.example.project_512.domain.repository.IReportRepository


class GetCabinetScheduleReportUseCase(private val repository: IReportRepository) {
    suspend operator fun invoke(cabinetId: Int, weekTypeId: Int) =
        repository.getCabinetScheduleReport(cabinetId, weekTypeId)
}