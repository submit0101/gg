package com.example.project_512.domain.usecase.report

import com.example.project_512.domain.model.MethodicalWindowRow
import com.example.project_512.domain.repository.IReportRepository

class GetMethodicalWindowsUseCase(private val repository: IReportRepository) {
    suspend fun execute(teacherIds: List<Int>, weekTypeId: Int): List<MethodicalWindowRow> {
        return repository.getMethodicalWindows(teacherIds, weekTypeId)
    }
}