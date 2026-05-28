package com.example.project_512.data.remote.Dto.Cabinet
data class ResponseCabinetDto(
    val id: Int,
    val number: String,
    val buldingName: String,
    val capacity: Int?,
    val equipment: String?
)