
package com.example.project_512.domain.usecase.group
import com.example.project_512.domain.repository.IGroupRepository
class DeleteGroupUseCase(private val repository: IGroupRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteGroup(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении: ${response.code()} ${response.message()}")
        }
    }
}