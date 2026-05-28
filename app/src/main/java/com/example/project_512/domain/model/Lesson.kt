package com.example.project_512.domain.model
data class Lesson(
    val id: Int,
    val subjectId: Int?,
    val subjectTitle: String,
    val teacherId: Int?,
    val teacherFullName: String,
    val cabinetId: Int?,
    val groupName: String,
    val cabinetNumber: String,
    val buildingName: String?,
    val groupId: Int?,
    val timeSlotId: Int?,
    val weekTypeId: Int?,
    val weekTypeName: String?,
    val dayOfWeekId: Int,
    val subgroup: Int? = null
)

