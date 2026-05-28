
package com.example.project_512.domain.usecase.group

import com.example.project_512.domain.repository.IGroupRepository

class UpdateGroupUseCase(private val repository: IGroupRepository) {
    suspend fun execute(id: Int, name: String) {
        val response = repository.updateGroup(id, name)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении: ${response.code()} ${response.message()}")
        }
    }
}