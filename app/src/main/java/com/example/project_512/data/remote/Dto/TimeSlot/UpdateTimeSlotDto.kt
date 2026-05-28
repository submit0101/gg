// data/remote/Dto/TimeSlot/UpdateTimeSlotDto.kt
package com.example.project_512.data.remote.Dto.TimeSlot

data class UpdateTimeSlotDto(
    val id: Int,
    val slotNumber: Int?,
    val startTime: String?, // Отправляем строку или null
    val endTime: String?    // Отправляем строку или null
)