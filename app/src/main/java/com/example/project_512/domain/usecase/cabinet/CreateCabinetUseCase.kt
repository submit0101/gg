package com.example.project_512.domain.usecase.cabinet

import com.example.project_512.domain.repository.ICabinetRepository

class CreateCabinetUseCase(private val repository: ICabinetRepository) {
    suspend fun execute(number: String, buildingId: Int, capacity: Int?, equipment: String?) {
        val response = repository.createCabinet(number, buildingId, capacity, equipment)
        if (!response.isSuccessful) throw Exception("Ошибка создания кабинета")
    }
}