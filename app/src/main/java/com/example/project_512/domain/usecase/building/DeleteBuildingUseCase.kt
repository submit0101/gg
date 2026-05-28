
package com.example.project_512.domain.usecase.building
import com.example.project_512.domain.repository.IBuildingRepository
class DeleteBuildingUseCase(private val repository: IBuildingRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteBuilding(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении: ${response.code()} ${response.message()}")
        }
    }
}