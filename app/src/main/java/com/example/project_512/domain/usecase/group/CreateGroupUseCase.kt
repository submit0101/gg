
package com.example.project_512.domain.usecase.group
import com.example.project_512.domain.repository.IGroupRepository

class CreateGroupUseCase(private val repository: IGroupRepository) {
    suspend fun execute(name: String) {
        val response = repository.createGroup(name)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании: ${response.code()} ${response.message()}")
        }
    }
}