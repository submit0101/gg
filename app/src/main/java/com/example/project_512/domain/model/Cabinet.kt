package com.example.project_512.domain.model
data class Cabinet(
    val id: Int,
    val number: String,
    val buildingId: Int?,
    val buildingName: String?,
    val capacity: Int?,
    val equipment: String?
)