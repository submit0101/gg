// data/remote/Dto/TimeSlot/CreateTimeSlotDto.kt
package com.example.project_512.data.remote.Dto.TimeSlot

data class CreateTimeSlotDto(
    val slotNumber: Int,
    val startTime: String, // Отправляем строку типа "08:30:00"
    val endTime: String    // Отправляем строку типа "10:00:00"
)