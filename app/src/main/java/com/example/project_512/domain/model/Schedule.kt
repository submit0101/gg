package com.example.project_512.domain.model
data class Schedule(
    val timeSlots: List<TimeSlot>,
    val schedule: Map<Int, List<StructuredSlot>>
)