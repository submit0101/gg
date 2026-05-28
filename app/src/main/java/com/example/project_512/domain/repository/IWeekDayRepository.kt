// WeekDayRepository.kt
package com.example.project_512.domain.repository

import com.example.project_512.domain.model.WeekDay

interface IWeekDayRepository {
    suspend fun getWeekDaysShort(): List<WeekDay>
}