package com.example.project_512.data.remote.Dto.Cabinet
data class UpdateCabinetDto(
    val id: Int,
    val number: String,
    val buildingId: Int,
    val capacity: Int?,
    val equipment: String?
)