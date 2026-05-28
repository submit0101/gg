
package com.example.project_512.domain.usecase.building
import com.example.project_512.domain.repository.IBuildingRepository
class UpdateBuildingUseCase(private val repository: IBuildingRepository) {
    suspend fun execute(id: Int, name: String, address: String) {
        val response = repository.updateBuilding(id, name, address)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении: ${response.code()} ${response.message()}")
        }
    }
}