package com.example.project_512.domain.usecase.cabinet

import com.example.project_512.domain.repository.ICabinetRepository

class UpdateCabinetUseCase(private val repository: ICabinetRepository) {
    suspend fun execute(id: Int, number: String, buildingId: Int, capacity: Int?, equipment: String?) {
        val response = repository.updateCabinet(id, number, buildingId, capacity, equipment)
        if (!response.isSuccessful) throw Exception("Ошибка обновления кабинета")
    }
}