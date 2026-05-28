package com.example.project_512.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.*
import com.example.project_512.domain.usecase.report.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ReportUiState<out T> {
    object Loading : ReportUiState<Nothing>
    object Empty : ReportUiState<Nothing>
    data class Success<T>(val data: T) : ReportUiState<T>
    data class Error(val message: String) : ReportUiState<Nothing>
}

data class FreeCabinetFilterState(
    val dayId: Int = 0,
    val timeSlotId: Int = 0,
    val weekTypeId: Int = 0,
    val buildingId: Int = 0
)

class ReportViewModel(
    private val getGroupUsageReportUseCase: GetGroupUsageReportUseCase,
    private val getTeacherUsageReportUseCase: GetTeacherUsageReportUseCase,
    private val getCabinetUsageReportUseCase: GetCabinetUsageReportUseCase,
    private val getTeacherScheduleReportUseCase: GetTeacherScheduleReportUseCase,
    private val getCabinetScheduleReportUseCase: GetCabinetScheduleReportUseCase,
    private val getAvailableCabinetsUseCase: GetAvailableCabinetsUseCase,
    private val getMethodicalWindowsUseCase: GetMethodicalWindowsUseCase,
    private val getCrossTabReportUseCase: GetCrossTabReportUseCase
) : ViewModel() {

    private val _groupUsageState = MutableStateFlow<ReportUiState<List<GroupUsageReportModel>>>(ReportUiState.Empty)
    val groupUsageState = _groupUsageState.asStateFlow()

    private val _teacherUsageState = MutableStateFlow<ReportUiState<List<TeacherUsageReportModel>>>(ReportUiState.Empty)
    val teacherUsageState = _teacherUsageState.asStateFlow()

    private val _cabinetUsageState = MutableStateFlow<ReportUiState<List<CabinetUsageReportModel>>>(ReportUiState.Empty)
    val cabinetUsageState = _cabinetUsageState.asStateFlow()

    private val _scheduleReportState = MutableStateFlow<ReportUiState<List<ScheduleReportModel>>>(ReportUiState.Empty)
    val scheduleReportState = _scheduleReportState.asStateFlow()

    private val _freeCabinetFilter = MutableStateFlow(FreeCabinetFilterState())
    val freeCabinetFilter = _freeCabinetFilter.asStateFlow()

    private val _availableCabinetsState = MutableStateFlow<ReportUiState<List<Cabinet>>>(ReportUiState.Empty)
    val availableCabinetsState = _availableCabinetsState.asStateFlow()

    private val _methodicalWindowsState = MutableStateFlow<ReportUiState<List<MethodicalWindowRow>>>(ReportUiState.Empty)
    val methodicalWindowsState = _methodicalWindowsState.asStateFlow()

    private val _crossTabState = MutableStateFlow<ReportUiState<DynamicReportResult>>(ReportUiState.Empty)
    val crossTabState = _crossTabState.asStateFlow()


    fun loadGroupUsage(dayOfWeekId: Int? = null, weekTypeId: Int? = null) {
        launchDataLoad(_groupUsageState) { getGroupUsageReportUseCase(dayOfWeekId, weekTypeId) }
    }

    fun loadTeacherUsage(weekTypeId: Int? = null, dayOfWeekId: Int? = null) {
        launchDataLoad(_teacherUsageState) { getTeacherUsageReportUseCase(weekTypeId, dayOfWeekId) }
    }

    fun loadCabinetUsage(buildingId: Int? = null, weekTypeId: Int? = null, dayOfWeekId: Int? = null) {
        launchDataLoad(_cabinetUsageState) { getCabinetUsageReportUseCase(buildingId, weekTypeId, dayOfWeekId) }
    }

    fun loadTeacherScheduleMap(teacherId: Int, weekTypeId: Int) {
        launchDataLoad(_scheduleReportState) { getTeacherScheduleReportUseCase(teacherId, weekTypeId) }
    }

    fun loadCabinetScheduleMap(cabinetId: Int, weekTypeId: Int) {
        launchDataLoad(_scheduleReportState) { getCabinetScheduleReportUseCase(cabinetId, weekTypeId) }
    }


    fun loadMethodicalWindows(teacherIds: List<Int>, weekTypeId: Int) {
        launchDataLoad(_methodicalWindowsState) {
            getMethodicalWindowsUseCase.execute(teacherIds, weekTypeId)
        }
    }

    fun loadCrossTabReport(rowField: String, columnField: String, weekTypeId: Int? = null) {
        viewModelScope.launch {
            _crossTabState.value = ReportUiState.Loading
            try {
                val result = getCrossTabReportUseCase.execute(rowField, columnField, weekTypeId)
                if (result == null) _crossTabState.value = ReportUiState.Empty
                else _crossTabState.value = ReportUiState.Success(result)
            } catch (e: Exception) {
                _crossTabState.value = ReportUiState.Error(e.message ?: "Ошибка")
            }
        }
    }


    fun updateFreeCabinetFilter(
        dayId: Int? = null,
        timeSlotId: Int? = null,
        weekTypeId: Int? = null,
        buildingId: Int? = null
    ) {
        val current = _freeCabinetFilter.value
        val newState = current.copy(
            dayId = dayId ?: current.dayId,
            timeSlotId = timeSlotId ?: current.timeSlotId,
            weekTypeId = weekTypeId ?: current.weekTypeId,
            buildingId = buildingId ?: current.buildingId
        )
        _freeCabinetFilter.value = newState
        checkAndSearchCabinets(newState)
    }

    private fun checkAndSearchCabinets(filter: FreeCabinetFilterState) {
        if (filter.dayId != 0 && filter.timeSlotId != 0 && filter.weekTypeId != 0) {
            launchDataLoad(_availableCabinetsState) {
                val bId = if (filter.buildingId == 0) null else filter.buildingId
                getAvailableCabinetsUseCase(
                    dayOfWeekId = filter.dayId,
                    timeSlotId = filter.timeSlotId,
                    weekTypeId = filter.weekTypeId,
                    buildingId = bId
                )
            }
        } else {
            _availableCabinetsState.value = ReportUiState.Empty
        }
    }

    private fun <T> launchDataLoad(
        stateFlow: MutableStateFlow<ReportUiState<List<T>>>,
        block: suspend () -> List<T>
    ) {
        viewModelScope.launch {
            stateFlow.value = ReportUiState.Loading
            try {
                val result = block()
                if (result.isEmpty()) {
                    stateFlow.value = ReportUiState.Empty
                } else {
                    stateFlow.value = ReportUiState.Success(result)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                stateFlow.value = ReportUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }


    private fun <T> launchObjectLoad(
        stateFlow: MutableStateFlow<ReportUiState<T>>,
        block: suspend () -> T?
    ) {
        viewModelScope.launch {
            stateFlow.value = ReportUiState.Loading
            try {
                val result = block()
                if (result == null) {
                    stateFlow.value = ReportUiState.Empty
                } else {
                    stateFlow.value = ReportUiState.Success(result)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                stateFlow.value = ReportUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }
}