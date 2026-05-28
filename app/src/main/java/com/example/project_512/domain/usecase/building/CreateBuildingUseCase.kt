
package com.example.project_512.domain.usecase.building
import com.example.project_512.domain.repository.IBuildingRepository
class CreateBuildingUseCase(private val repository: IBuildingRepository) {
    suspend fun execute(name: String, address: String) {
        val response = repository.createBuilding(name, address)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании: ${response.code()} ${response.message()}")
        }
    }
}