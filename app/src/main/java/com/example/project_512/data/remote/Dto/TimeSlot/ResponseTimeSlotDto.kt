// data/remote/Dto/TimeSlot/ResponseTimeSlotDto.kt
package com.example.project_512.data.remote.Dto.TimeSlot

data class ResponseTimeSlotDto(
    val id: Int,
    val slotNumber: Int,
    val startTime: String,
    val endTime: String
)