// domain/usecase/timeslot/UpdateTimeSlotUseCase.kt
package com.example.project_512.domain.usecase.timeslot

import com.example.project_512.domain.repository.ITimeSlotRepository

class UpdateTimeSlotUseCase(private val repository: ITimeSlotRepository) {
    suspend fun execute(id: Int, slotNumber: Int?, startTime: String?, endTime: String?) {
        val response = repository.updateTimeSlot(id, slotNumber, startTime, endTime)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении: ${response.code()} ${response.message()}")
        }
    }
}