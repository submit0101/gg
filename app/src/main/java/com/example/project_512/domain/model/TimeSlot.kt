// domain/model/TimeSlot.kt
package com.example.project_512.domain.model

import java.time.LocalTime

data class TimeSlot(
    val id: Int,
    val slotNumber: Int,
    val startTime: LocalTime,
    val endTime: LocalTime
)