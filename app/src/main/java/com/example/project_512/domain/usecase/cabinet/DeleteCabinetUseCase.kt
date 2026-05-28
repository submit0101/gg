package com.example.project_512.domain.usecase.cabinet

import com.example.project_512.domain.repository.ICabinetRepository

class DeleteCabinetUseCase(private val repository: ICabinetRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteCabinet(id)
        if (!response.isSuccessful) throw Exception("Ошибка удаления кабинета")
    }
}
