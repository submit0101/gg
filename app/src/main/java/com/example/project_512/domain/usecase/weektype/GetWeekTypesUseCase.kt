// domain/usecase/weektype/GetWeekTypesUseCase.kt
package com.example.project_512.domain.usecase.weektype

import com.example.project_512.domain.model.WeekType
import com.example.project_512.domain.repository.IWeekTypeRepository

class GetWeekTypesUseCase(private val repository: IWeekTypeRepository) {
    suspend fun execute(): List<WeekType> = repository.getWeekTypes()
}