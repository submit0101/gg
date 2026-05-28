package com.example.project_512.domain.usecase.cabinet
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.repository.ICabinetRepository
class SearchCabinetsUseCase(private val repository: ICabinetRepository) {
    suspend fun execute(
        searchTerm: String? = null,
        buildingNumber: Int? = null,
        sortBy: String? = null,
        descending: Boolean = false
    ): List<Cabinet> {
        return repository.searchCabinets(
            searchTerm = searchTerm,
            buildingNumber = buildingNumber,
            sortBy = sortBy,
            descending = descending
        )
    }
}