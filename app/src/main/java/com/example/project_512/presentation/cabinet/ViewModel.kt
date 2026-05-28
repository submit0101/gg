package com.example.project_512.ui.cabinet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.Building
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.usecase.building.GetBuildingsUseCase
import com.example.project_512.domain.usecase.cabinet.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CabinetViewModel(
    private val getCabinetsUseCase: GetCabinetsUseCase,
    private val getBuildingsUseCase: GetBuildingsUseCase,
    private val createCabinetUseCase: CreateCabinetUseCase,
    private val updateCabinetUseCase: UpdateCabinetUseCase,
    private val deleteCabinetUseCase: DeleteCabinetUseCase,
    private val searchCabinetsUseCase: SearchCabinetsUseCase
) : ViewModel() {

    private val _cabinets = MutableStateFlow<List<Cabinet>>(emptyList())
    val cabinets: StateFlow<List<Cabinet>> = _cabinets

    private val _buildings = MutableStateFlow<List<Building>>(emptyList())
    val buildings: StateFlow<List<Building>> = _buildings

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage


    private val _searchResults = MutableStateFlow<List<Cabinet>>(emptyList())
    val searchResults: StateFlow<List<Cabinet>> = _searchResults

    init {
        loadCabinets()
        loadBuildings()
    }

    private fun loadCabinets() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _cabinets.value = getCabinetsUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки аудиторий: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadBuildings() {
        viewModelScope.launch {
            try {
                _buildings.value = getBuildingsUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки зданий: ${e.message}"
            }
        }
    }


    fun searchCabinets(
        searchQuery: String?,
        buildingNumber: Int?,
        sortBy: String?, // ДОБАВЛЕНО
        descending: Boolean // ДОБАВЛЕНО
    ) {
        viewModelScope.launch {
            _loading.value = true
            try {
                _searchResults.value = searchCabinetsUseCase.execute(
                    searchTerm = searchQuery,
                    buildingNumber = buildingNumber,
                    sortBy = sortBy, // ДОБАВЛЕНО
                    descending = descending // ДОБАВЛЕНО
                )
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка поиска: ${e.message}"
                _searchResults.value = emptyList()
            } finally {
                _loading.value = false
            }
        }
    }

    fun refreshCabinets() = loadCabinets()

    fun addCabinet(number: String, buildingId: Int, capacity: Int?, equipment: String?) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createCabinetUseCase.execute(number, buildingId, capacity, equipment)
                _successMessage.value = "Аудитория добавлена"
                loadCabinets()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editCabinet(id: Int, number: String, buildingId: Int, capacity: Int?, equipment: String?) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateCabinetUseCase.execute(id, number, buildingId, capacity, equipment)
                _successMessage.value = "Аудитория обновлена"
                loadCabinets()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteCabinet(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteCabinetUseCase.execute(id)
                _successMessage.value = "Аудитория удалена"
                loadCabinets()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при удалении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearError() { _errorMessage.value = null }
    fun clearSuccess() { _successMessage.value = null }
}