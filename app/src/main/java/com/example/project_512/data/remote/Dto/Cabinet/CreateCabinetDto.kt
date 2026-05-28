package com.example.project_512.data.remote.Dto.Cabinet
data class CreateCabinetDto(
    val number: String,
    val buildingId: Int,
    val capacity: Int?,
    val equipment: String?
)