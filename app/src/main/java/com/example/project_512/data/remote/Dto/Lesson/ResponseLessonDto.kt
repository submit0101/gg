package com.example.project_512.data.remote.Dto.Lesson
data class ResponseLessonDto(
    val id: Int,
    val cabinetId: Int?,
    val cabinetNumber: String?,
    val teacherId: Int?,
    val teacherFullName: String?,
    val groupId: Int?,
    val groupName: String?,
    val subjectId: Int?,
    val subjectTitle: String?,
    val timeSlotId: Int?,
    val timeSlotNumber: Int,
    val buildingName: String?,
    val timeSlotDisplay: String?,
    val weekTypeId: Int?,
    val weekTypeName: String?,
    val dayOfWeekId: Int,
    val subgroup: Int? = null
)