// domain/usecase/timeslot/CreateTimeSlotUseCase.kt
package com.example.project_512.domain.usecase.timeslot

import com.example.project_512.domain.repository.ITimeSlotRepository

class CreateTimeSlotUseCase(private val repository: ITimeSlotRepository) {
    suspend fun execute(slotNumber: Int, startTime: String, endTime: String) {
        val response = repository.createTimeSlot(slotNumber, startTime, endTime)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании: ${response.code()} ${response.message()}")
        }
    }
}