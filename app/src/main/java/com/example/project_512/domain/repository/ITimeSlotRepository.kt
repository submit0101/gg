// domain/repository/TimeSlotRepository.kt
package com.example.project_512.domain.repository

import com.example.project_512.domain.model.TimeSlot
import retrofit2.Response

interface ITimeSlotRepository {
    suspend fun getTimeSlots(): List<TimeSlot>
    suspend fun getTimeSlotById(id: Int): TimeSlot?
    suspend fun createTimeSlot(slotNumber: Int, startTime: String, endTime: String): Response<Unit>
    suspend fun updateTimeSlot(id: Int, slotNumber: Int?, startTime: String?, endTime: String?): Response<Unit>
    suspend fun deleteTimeSlot(id: Int): Response<Unit>
}