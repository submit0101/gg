package com.example.project_512.ui.timeslot
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.domain.usecase.timeslot.CreateTimeSlotUseCase
import com.example.project_512.domain.usecase.timeslot.DeleteTimeSlotUseCase
import com.example.project_512.domain.usecase.timeslot.GetTimeSlotsUseCase
import com.example.project_512.domain.usecase.timeslot.UpdateTimeSlotUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TimeSlotViewModel(
    private val getTimeSlotsUseCase: GetTimeSlotsUseCase,
    private val createTimeSlotUseCase: CreateTimeSlotUseCase,
    private val updateTimeSlotUseCase: UpdateTimeSlotUseCase,
    private val deleteTimeSlotUseCase: DeleteTimeSlotUseCase
) : ViewModel() {

    private val _timeSlots = MutableStateFlow<List<TimeSlot>>(emptyList())
    val timeSlots: StateFlow<List<TimeSlot>> = _timeSlots

    // 🆕 Состояние поиска
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        loadTimeSlots()
    }

    private fun loadTimeSlots() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _timeSlots.value = getTimeSlotsUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // 🆕 Метод обновления текста поиска
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun refreshTimeSlots() = loadTimeSlots()

    fun addTimeSlot(slotNumber: Int, startTime: String, endTime: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createTimeSlotUseCase.execute(slotNumber, startTime, endTime)
                _successMessage.value = "Временной слот добавлен"
                loadTimeSlots()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editTimeSlot(id: Int, slotNumber: Int?, startTime: String?, endTime: String?) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateTimeSlotUseCase.execute(id, slotNumber, startTime, endTime)
                _successMessage.value = "Временной слот обновлен"
                loadTimeSlots()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteTimeSlot(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteTimeSlotUseCase.execute(id)
                _successMessage.value = "Временной слот удален"
                loadTimeSlots()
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