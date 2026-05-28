// domain/usecase/weektype/UpdateWeekTypeUseCase.kt
package com.example.project_512.domain.usecase.weektype

import com.example.project_512.domain.repository.IWeekTypeRepository

class UpdateWeekTypeUseCase(private val repository: IWeekTypeRepository) {
    suspend fun execute(id: Int, name: String) {
        val response = repository.updateWeekType(id, name)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении: ${response.code()} ${response.message()}")
        }
    }
}