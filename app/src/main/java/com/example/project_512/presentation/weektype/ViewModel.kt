
package com.example.project_512.ui.weektype

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.WeekType
import com.example.project_512.domain.usecase.weektype.CreateWeekTypeUseCase
import com.example.project_512.domain.usecase.weektype.DeleteWeekTypeUseCase
import com.example.project_512.domain.usecase.weektype.GetWeekTypesUseCase
import com.example.project_512.domain.usecase.weektype.UpdateWeekTypeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeekTypeViewModel(
    private val getWeekTypesUseCase: GetWeekTypesUseCase,
    private val createWeekTypeUseCase: CreateWeekTypeUseCase,
    private val updateWeekTypeUseCase: UpdateWeekTypeUseCase,
    private val deleteWeekTypeUseCase: DeleteWeekTypeUseCase
) : ViewModel() {

    private val _weekTypes = MutableStateFlow<List<WeekType>>(emptyList())
    val weekTypes: StateFlow<List<WeekType>> = _weekTypes

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        loadWeekTypes()
    }

    private fun loadWeekTypes() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _weekTypes.value = getWeekTypesUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun refreshWeekTypes() = loadWeekTypes()

    fun addWeekType(name: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createWeekTypeUseCase.execute(name)
                _successMessage.value = "Тип недели добавлен"
                loadWeekTypes()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editWeekType(id: Int, newName: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateWeekTypeUseCase.execute(id, newName)
                _successMessage.value = "Тип недели обновлен"
                loadWeekTypes()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteWeekType(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteWeekTypeUseCase.execute(id)
                _successMessage.value = "Тип недели удален"
                loadWeekTypes()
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