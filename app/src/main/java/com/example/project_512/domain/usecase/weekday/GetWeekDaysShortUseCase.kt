// GetWeekDaysShortUseCase.kt
package com.example.project_512.domain.usecase.weekday

import com.example.project_512.domain.model.WeekDay
import com.example.project_512.domain.repository.IWeekDayRepository

class GetWeekDaysShortUseCase(private val repository: IWeekDayRepository) {
    suspend fun execute(): List<WeekDay> = repository.getWeekDaysShort()
}