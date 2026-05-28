package com.example.project_512.data.repository

import com.example.project_512.data.mapper.CabinetMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.Cabinet.CreateCabinetDto
import com.example.project_512.data.remote.Dto.Cabinet.UpdateCabinetDto
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.repository.ICabinetRepository
import retrofit2.Response

class CabinetRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: CabinetMapper
) : ICabinetRepository {

    override suspend fun getCabinets(): List<Cabinet> {
        return try {
            mapper.mapList(apiService.getCabinets())
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getCabinetById(id: Int): Cabinet? {
        return try {
            val dto = apiService.getCabinetById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createCabinet(
        number: String,
        buildingId: Int,
        capacity: Int?,
        equipment: String?
    ): Response<Unit> {
        val dto = CreateCabinetDto(number, buildingId, capacity, equipment)
        return apiService.createCabinet(dto)
    }

    override suspend fun updateCabinet(
        id: Int,
        number: String,
        buildingId: Int,
        capacity: Int?,
        equipment: String?
    ): Response<Unit> {
        val dto = UpdateCabinetDto(id, number, buildingId, capacity, equipment)
        return apiService.updateCabinet(id, dto)
    }

    override suspend fun deleteCabinet(id: Int): Response<Unit> {
        return apiService.deleteCabinet(id)
    }

    override suspend fun searchCabinets(
        searchTerm: String?,
        buildingNumber: Int?,
        sortBy: String?,
        descending: Boolean
    ): List<Cabinet> {
        return try {
            mapper.mapList(
                apiService.searchCabinets(
                    searchTerm = searchTerm,
                    buildingNumber = buildingNumber,
                    sortBy = sortBy,
                    descending = descending
                )
            )
        } catch (e: Exception) {
            emptyList()
        }
    }
}