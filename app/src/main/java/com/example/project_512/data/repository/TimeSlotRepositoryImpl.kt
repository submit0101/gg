// data/repository/TimeSlotRepositoryImpl.kt
package com.example.project_512.data.repository

import com.example.project_512.data.mapper.TimeSlotMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.TimeSlot.CreateTimeSlotDto
import com.example.project_512.data.remote.Dto.TimeSlot.UpdateTimeSlotDto
import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.domain.repository.ITimeSlotRepository
import retrofit2.Response

class TimeSlotRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: TimeSlotMapper
) : ITimeSlotRepository {

    override suspend fun getTimeSlots(): List<TimeSlot> {
        return try {
            mapper.mapList(apiService.getTimeSlots())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getTimeSlotById(id: Int): TimeSlot? {
        return try {
            val dto = apiService.getTimeSlotById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createTimeSlot(slotNumber: Int, startTime: String, endTime: String): Response<Unit> {
        // Преобразуем в формат, который ожидает сервер
        val formattedStartTime = formatTimeForServer(startTime)
        val formattedEndTime = formatTimeForServer(endTime)

        return apiService.createTimeSlot(CreateTimeSlotDto(slotNumber, formattedStartTime, formattedEndTime))
    }

    override suspend fun updateTimeSlot(id: Int, slotNumber: Int?, startTime: String?, endTime: String?): Response<Unit> {
        val formattedStartTime = startTime?.let { formatTimeForServer(it) }
        val formattedEndTime = endTime?.let { formatTimeForServer(it) }

        val dto = UpdateTimeSlotDto(id, slotNumber, formattedStartTime, formattedEndTime)
        return apiService.updateTimeSlot(id, dto)
    }

    override suspend fun deleteTimeSlot(id: Int): Response<Unit> {
        return apiService.deleteTimeSlot(id)
    }

    private fun formatTimeForServer(time: String): String {
        return try {
            // Если время в формате "HH:mm", преобразуем в "HH:mm:00"
            if (time.length == 5 && time.contains(":")) {
                "$time:00"
            } else {
                time
            }
        } catch (e: Exception) {
            time
        }
    }
}