// domain/repository/WeekTypeRepository.kt
package com.example.project_512.domain.repository

import com.example.project_512.domain.model.WeekType
import retrofit2.Response

interface IWeekTypeRepository {
    suspend fun getWeekTypes(): List<WeekType>
    suspend fun getWeekTypeById(id: Int): WeekType?
    suspend fun createWeekType(name: String): Response<Unit>
    suspend fun updateWeekType(id: Int, name: String): Response<Unit>
    suspend fun deleteWeekType(id: Int): Response<Unit>
}