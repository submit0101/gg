// domain/usecase/weektype/CreateWeekTypeUseCase.kt
package com.example.project_512.domain.usecase.weektype

import com.example.project_512.domain.repository.IWeekTypeRepository

class CreateWeekTypeUseCase(private val repository: IWeekTypeRepository) {
    suspend fun execute(name: String) {
        val response = repository.createWeekType(name)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании: ${response.code()} ${response.message()}")
        }
    }
}