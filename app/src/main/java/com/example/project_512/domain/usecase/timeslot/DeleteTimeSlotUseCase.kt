// domain/usecase/timeslot/DeleteTimeSlotUseCase.kt
package com.example.project_512.domain.usecase.timeslot

import com.example.project_512.domain.repository.ITimeSlotRepository

class DeleteTimeSlotUseCase(private val repository: ITimeSlotRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteTimeSlot(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении: ${response.code()} ${response.message()}")
        }
    }
}