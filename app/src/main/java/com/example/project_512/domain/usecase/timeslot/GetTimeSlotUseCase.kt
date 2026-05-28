// domain/usecase/timeslot/GetTimeSlotsUseCase.kt
package com.example.project_512.domain.usecase.timeslot

import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.domain.repository.ITimeSlotRepository

class GetTimeSlotsUseCase(private val repository: ITimeSlotRepository) {
    suspend fun execute(): List<TimeSlot> = repository.getTimeSlots()
}