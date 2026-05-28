package com.example.project_512.domain.repository
import com.example.project_512.domain.model.Building
import retrofit2.Response

interface IBuildingRepository {
    suspend fun getBuildings(): List<Building>
    suspend fun getBuildingById(id: Int): Building?
    suspend fun createBuilding(name: String, address: String): Response<Unit>
    suspend fun updateBuilding(id: Int, name: String, address: String): Response<Unit>
    suspend fun deleteBuilding(id: Int): Response<Unit>
}