package com.example.project_512.data.remote.Dto.Lesson
data class UpdateLessonDto(
    val Id: Int,
    val CabinetId: Int?,
    val TeacherId: Int?,
    val GroupId: Int?,
    val SubjectId: Int?,
    val TimeSlotId: Int?,
    val WeekTypeId: Int?,
    val DayOfWeekId: Int?,
    val subgroup: Int? = null
)