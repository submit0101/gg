// domain/usecase/weektype/DeleteWeekTypeUseCase.kt
package com.example.project_512.domain.usecase.weektype

import com.example.project_512.domain.repository.IWeekTypeRepository

class DeleteWeekTypeUseCase(private val repository: IWeekTypeRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteWeekType(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении: ${response.code()} ${response.message()}")
        }
    }
}