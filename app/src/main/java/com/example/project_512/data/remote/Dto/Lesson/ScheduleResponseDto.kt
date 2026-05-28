package com.example.project_512.data.remote.dto.lesson

import android.R
import com.example.project_512.data.remote.Dto.Lesson.StructuredLessonDto
import com.example.project_512.data.remote.Dto.TimeSlot.ResponseTimeSlotDto
import kotlinx.serialization.descriptors.PrimitiveKind

data class ScheduleResponseDto(
    val timeSlots: List<ResponseTimeSlotDto>?,
    val schedule: Map<String, List<StructuredLessonDto>>?
)
