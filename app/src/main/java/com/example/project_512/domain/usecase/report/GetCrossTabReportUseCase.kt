package com.example.project_512.domain.usecase.report

import com.example.project_512.data.repository.ReportRepositoryImpl
import com.example.project_512.domain.model.DynamicReportResult
import com.example.project_512.domain.repository.IReportRepository

class GetCrossTabReportUseCase(private val repository: IReportRepository) {
    suspend fun execute(rowField: String, columnField: String, weekTypeId: Int? = null): DynamicReportResult? {
        return repository.getCrossTabReport(rowField, columnField, weekTypeId)
    }
}