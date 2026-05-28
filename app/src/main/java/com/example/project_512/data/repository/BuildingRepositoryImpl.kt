
package com.example.project_512.data.repository
import com.example.project_512.data.mapper.BuildingMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.Building.CreateBuildingDto
import com.example.project_512.data.remote.Dto.Building.UpdateBuildingDto
import com.example.project_512.domain.model.Building
import com.example.project_512.domain.repository.IBuildingRepository
import retrofit2.Response

class BuildingRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: BuildingMapper
) : IBuildingRepository {

    override suspend fun getBuildings(): List<Building> {
        return try {
            mapper.mapList(apiService.getBuildings())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getBuildingById(id: Int): Building? {
        return try {
            val dto = apiService.getBuildingById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createBuilding(name: String, address: String): Response<Unit> {
        return apiService.createBuilding(CreateBuildingDto(name, address))
    }

    override suspend fun updateBuilding(id: Int, name: String, address: String): Response<Unit> {
        val dto = UpdateBuildingDto(id, name, address)
        return apiService.updateBuilding(id, dto)
    }

    override suspend fun deleteBuilding(id: Int): Response<Unit> {
        return apiService.deleteBuilding(id)
    }
}