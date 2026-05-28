package com.example.project_512.ui.building

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.Building
import com.example.project_512.domain.usecase.building.CreateBuildingUseCase
import com.example.project_512.domain.usecase.building.DeleteBuildingUseCase
import com.example.project_512.domain.usecase.building.GetBuildingsUseCase
import com.example.project_512.domain.usecase.building.UpdateBuildingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BuildingViewModel(
    private val getBuildingsUseCase: GetBuildingsUseCase,
    private val createBuildingUseCase: CreateBuildingUseCase,
    private val updateBuildingUseCase: UpdateBuildingUseCase,
    private val deleteBuildingUseCase: DeleteBuildingUseCase
) : ViewModel() {

    private val _buildings = MutableStateFlow<List<Building>>(emptyList())
    val buildings: StateFlow<List<Building>> = _buildings

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        loadBuildings()
    }

    private fun loadBuildings() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _buildings.value = getBuildingsUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun refreshBuildings() = loadBuildings()

    fun addBuilding(name: String, address: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createBuildingUseCase.execute(name, address)
                _successMessage.value = "Здание добавлено"
                loadBuildings()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editBuilding(id: Int, newName: String, newAddress: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateBuildingUseCase.execute(id, newName, newAddress)
                _successMessage.value = "Здание обновлено"
                loadBuildings()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteBuilding(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteBuildingUseCase.execute(id)
                _successMessage.value = "Здание удалено"
                loadBuildings()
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