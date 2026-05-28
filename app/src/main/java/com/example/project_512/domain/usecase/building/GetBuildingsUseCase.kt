
package com.example.project_512.domain.usecase.building
import com.example.project_512.domain.model.Building
import com.example.project_512.domain.repository.IBuildingRepository
class GetBuildingsUseCase(private val repository: IBuildingRepository) {
    suspend fun execute(): List<Building> = repository.getBuildings()
}