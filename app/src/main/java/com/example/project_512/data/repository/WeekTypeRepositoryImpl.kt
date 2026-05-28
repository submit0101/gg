// data/repository/WeekTypeRepositoryImpl.kt
package com.example.project_512.data.repository

import com.example.project_512.data.mapper.WeekTypeMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.WeekType.CreateWeekTypeDto
import com.example.project_512.data.remote.Dto.WeekType.UpdateWeekTypeDto
import com.example.project_512.domain.model.WeekType
import com.example.project_512.domain.repository.IWeekTypeRepository
import retrofit2.Response

class WeekTypeRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: WeekTypeMapper
) : IWeekTypeRepository {

    override suspend fun getWeekTypes(): List<WeekType> {
        return try {
            mapper.mapList(apiService.getWeekTypes())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getWeekTypeById(id: Int): WeekType? {
        return try {
            val dto = apiService.getWeekTypeById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createWeekType(name: String): Response<Unit> {
        return apiService.createWeekType(CreateWeekTypeDto(name))
    }

    override suspend fun updateWeekType(id: Int, name: String): Response<Unit> {
        val dto = UpdateWeekTypeDto(id, name)
        return apiService.updateWeekType(id, dto)
    }

    override suspend fun deleteWeekType(id: Int): Response<Unit> {
        return apiService.deleteWeekType(id)
    }
}