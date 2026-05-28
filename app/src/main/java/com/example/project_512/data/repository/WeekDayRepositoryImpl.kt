// WeekDayRepositoryImpl.kt
package com.example.project_512.data.repository

import com.example.project_512.data.mapper.WeekDayMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.domain.model.WeekDay
import com.example.project_512.domain.repository.IWeekDayRepository

class WeekDayRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: WeekDayMapper
) : IWeekDayRepository {

    override suspend fun getWeekDaysShort(): List<WeekDay> {
        return try {
            mapper.mapList(apiService.getWeekDaysShort())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}