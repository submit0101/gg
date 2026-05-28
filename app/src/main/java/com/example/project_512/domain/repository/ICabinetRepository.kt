package com.example.project_512.domain.repository
import com.example.project_512.domain.model.Cabinet
import retrofit2.Response

interface ICabinetRepository {
    suspend fun getCabinets(): List<Cabinet>
    suspend fun getCabinetById(id: Int): Cabinet?
    suspend fun createCabinet(
        number: String,
        buildingId: Int,
        capacity: Int?,
        equipment: String?
    ): Response<Unit>
    suspend fun updateCabinet(
        id: Int,
        number: String,
        buildingId: Int,
        capacity: Int?,
        equipment: String?
    ): Response<Unit>suspend fun deleteCabinet(id: Int): Response<Unit>
    suspend fun searchCabinets(
        searchTerm: String? = null,
        buildingNumber: Int? = null, // или buildingId
        sortBy: String? = null,
        descending: Boolean = false
    ): List<Cabinet>
}
