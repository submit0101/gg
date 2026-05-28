package com.example.project_512.presentation.schedule
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.model.*
import com.example.project_512.domain.usecase.cabinet.GetCabinetsUseCase
import com.example.project_512.domain.usecase.group.GetGroupsUseCase
import com.example.project_512.domain.usecase.report.GetAvailableCabinetsUseCase
import com.example.project_512.domain.usecase.schedule.*
import com.example.project_512.domain.usecase.subject.GetSubjectsUseCase
import com.example.project_512.domain.usecase.teacher.GetTeachersUseCase
import com.example.project_512.domain.usecase.timeslot.GetTimeSlotsUseCase
import com.example.project_512.domain.usecase.weektype.GetWeekTypesUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScheduleFilterState(
    val weekTypeId: Int = 0,
    val subjectId: Int = 0,
    val teacherId: Int = 0,
    val groupId: Int = 0
)

data class QuickCreateState(
    val dayId: Int,
    val timeId: Int,
    val weekTypeId: Int
)

class ScheduleViewModel(
    private val getScheduleUseCase: GetScheduleUseCase,
    private val createLessonUseCase: CreateLessonUseCase,
    private val updateLessonUseCase: UpdateLessonUseCase,
    private val deleteLessonUseCase: DeleteLessonUseCase,
    private val getTeacherScheduleUseCase: GetTeacherScheduleUseCase,
    private val checkConflictUseCase: CheckConflictUseCase,
    private val getGroupsUseCase: GetGroupsUseCase,
    private val getSubjectsUseCase: GetSubjectsUseCase,
    private val getTeachersUseCase: GetTeachersUseCase,
    private val getCabinetsUseCase: GetCabinetsUseCase,
    private val getTimeSlotsUseCase: GetTimeSlotsUseCase,
    private val getWeekTypesUseCase: GetWeekTypesUseCase,
    private val getAvailableCabinetsUseCase: GetAvailableCabinetsUseCase,
    private val updateLessonsBatchUseCase: UpdateLessonsBatchUseCase
) : ViewModel() {

    private val _rawSchedule = MutableStateFlow<Schedule?>(null)
    val rawSchedule: StateFlow<Schedule?> = _rawSchedule.asStateFlow()

    private val _filterState = MutableStateFlow(ScheduleFilterState())
    val filterState = _filterState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isTeacherScheduleLoading = MutableStateFlow(false)
    val isTeacherScheduleLoading: StateFlow<Boolean> = _isTeacherScheduleLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _modalError = MutableStateFlow<String?>(null)
    val modalError: StateFlow<String?> = _modalError.asStateFlow()

    private val _conflictDialogState = MutableStateFlow<String?>(null)
    val conflictDialogState: StateFlow<String?> = _conflictDialogState.asStateFlow()

    private val _groupsState = MutableStateFlow<List<Group>>(emptyList())
    val groupsState: StateFlow<List<Group>> = _groupsState.asStateFlow()

    private val _subjectsState = MutableStateFlow<List<Subject>>(emptyList())
    val subjectsState: StateFlow<List<Subject>> = _subjectsState.asStateFlow()

    private val _teachersState = MutableStateFlow<List<Teacher>>(emptyList())
    val teachersState: StateFlow<List<Teacher>> = _teachersState.asStateFlow()

    private val _cabinetsState = MutableStateFlow<List<Cabinet>>(emptyList())
    val cabinetsState: StateFlow<List<Cabinet>> = _cabinetsState.asStateFlow()

    private val _timeSlotsState = MutableStateFlow<List<TimeSlot>>(emptyList())
    val timeSlotsState: StateFlow<List<TimeSlot>> = _timeSlotsState.asStateFlow()

    private val _weekTypesState = MutableStateFlow<List<WeekType>>(emptyList())
    val weekTypesState: StateFlow<List<WeekType>> = _weekTypesState.asStateFlow()

    private val _availableCabinets = MutableStateFlow<List<Cabinet>>(emptyList())
    val availableCabinets = _availableCabinets.asStateFlow()

    private val _quickCreateState = MutableStateFlow<QuickCreateState?>(null)
    val quickCreateState = _quickCreateState.asStateFlow()

    val scheduleState: StateFlow<Schedule?> = combine(_rawSchedule, _filterState) { schedule, filters ->
        if (schedule == null) return@combine null
        val filteredMap = schedule.schedule.mapValues { (_, slots) ->
            slots.map { slot ->
                val filteredLessons = slot.lessons.filter { lesson ->
                    val matchWeek = filters.weekTypeId == 0 || lesson.weekTypeId == filters.weekTypeId || lesson.weekTypeId == 3
                    val matchSubject = filters.subjectId == 0 || lesson.subjectId == filters.subjectId
                    val matchTeacher = filters.teacherId == 0 || lesson.teacherId == filters.teacherId
                    val matchGroup = filters.groupId == 0 || (lesson.groupId == filters.groupId)
                    matchWeek && matchSubject && matchTeacher && matchGroup
                }
                slot.copy(lessons = filteredLessons)
            }
        }
        schedule.copy(schedule = filteredMap)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    init { loadAuxiliaryData() }

    fun setWeekFilter(id: Int) { _filterState.value = _filterState.value.copy(weekTypeId = id) }
    fun setSubjectFilter(id: Int) { _filterState.value = _filterState.value.copy(subjectId = id) }
    fun setTeacherFilter(id: Int) { _filterState.value = _filterState.value.copy(teacherId = id) }
    fun setGroupFilter(id: Int) { _filterState.value = _filterState.value.copy(groupId = id) }
    fun resetFilters() { _filterState.value = ScheduleFilterState() }

    fun loadAuxiliaryData() = viewModelScope.launch {
        try {
            _groupsState.value = getGroupsUseCase.execute()
            _subjectsState.value = getSubjectsUseCase.execute()
            _teachersState.value = getTeachersUseCase.execute()
            _cabinetsState.value = getCabinetsUseCase.execute()
            _timeSlotsState.value = getTimeSlotsUseCase.execute()
            _weekTypesState.value = getWeekTypesUseCase.execute()
        } catch (e: Exception) { _error.value = "Ошибка данных: ${e.message}" }
    }

    fun loadSchedule(groupId: Int) = viewModelScope.launch {
        if (groupId == 0) return@launch
        _isLoading.value = true
        _error.value = null
        try { _rawSchedule.value = getScheduleUseCase.execute(groupId) }
        catch (e: Exception) { _error.value = e.message }
        finally { _isLoading.value = false }
    }

    fun loadTeacherSchedule(teacherId: Int) = viewModelScope.launch {
        _isTeacherScheduleLoading.value = true
        _error.value = null
        try { _rawSchedule.value = getTeacherScheduleUseCase(teacherId) }
        catch (e: Exception) { _error.value = e.message }
        finally { _isTeacherScheduleLoading.value = false }
    }

    fun onEmptySlotClicked(dayId: Int, timeId: Int, clickedWeekType: Int) {
        val targetWeekId = if (clickedWeekType == 0) 3 else clickedWeekType
        _quickCreateState.value = QuickCreateState(dayId, timeId, targetWeekId)
        _modalError.value = null
        loadAvailableCabinets(dayId, timeId, targetWeekId)
    }

    fun updateQuickCreateWeekType(newWeekTypeId: Int) {
        val currentState = _quickCreateState.value ?: return
        _quickCreateState.value = currentState.copy(weekTypeId = newWeekTypeId)
        loadAvailableCabinets(currentState.dayId, currentState.timeId, newWeekTypeId)
    }

    private fun loadAvailableCabinets(dayId: Int, timeId: Int, weekTypeId: Int) = viewModelScope.launch {
        _availableCabinets.value = emptyList()
        try { _availableCabinets.value = getAvailableCabinetsUseCase(dayId, timeId, weekTypeId) }
        catch (e: Exception) { _availableCabinets.value = emptyList() }
    }

    fun dismissQuickCreate() {
        _quickCreateState.value = null
        _availableCabinets.value = emptyList()
        _modalError.value = null
    }

    fun tryMoveMultipleLessons(
        lessons: List<Lesson>,
        newTimeSlotId: Int,
        newDayId: Int,
        isTeacherMode: Boolean,
        currentViewId: Int
    ) = viewModelScope.launch {
        _isLoading.value = true
        _error.value = null

        try {

            val dtoList = lessons.map { lesson ->
                UpdateLessonDto(
                    Id = lesson.id,
                    CabinetId = lesson.cabinetId ?: 0,
                    TeacherId = lesson.teacherId ?: 0,
                    SubjectId = lesson.subjectId ?: 0,
                    GroupId = lesson.groupId ?: 0,
                    WeekTypeId = lesson.weekTypeId ?: 0,
                    TimeSlotId = newTimeSlotId,
                    DayOfWeekId = newDayId,
                    subgroup = lesson.subgroup
                )
            }
            updateLessonsBatchUseCase(dtoList)
            if (isTeacherMode) loadTeacherSchedule(currentViewId)
            else loadSchedule(currentViewId)

        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            if (msg.contains("Конфликт") || msg.contains("409")) {
                _conflictDialogState.value = "Конфликт! Кабинет или преподаватель уже заняты."
            } else {
                _error.value = "Ошибка переноса: $msg"
            }
        } finally {
            _isLoading.value = false
        }
    }

    fun createLesson(dto: CreateLessonDto, reloadGroupId: Int, onSuccess: () -> Unit) = viewModelScope.launch {
        _modalError.value = null
        try {
            createLessonUseCase.execute(dto)
            if (reloadGroupId != 0) loadSchedule(reloadGroupId)
            onSuccess()
        } catch (e: Exception) {
            val msg = e.message ?: ""
            if (msg.contains("409") || msg.contains("Conflict")) _modalError.value = "Конфликт аудитории/преподавателя"
            else _modalError.value = msg
        }
    }

    fun updateLesson(dto: UpdateLessonDto, reloadGroupId: Int, onSuccess: () -> Unit = {}) = viewModelScope.launch {
        _isLoading.value = true
        try {
            updateLessonUseCase.execute(dto)
            if (reloadGroupId != 0) loadSchedule(reloadGroupId)
            onSuccess()
        } catch (e: Exception) {
            if (e.message.orEmpty().contains("204")) {
                if (reloadGroupId != 0) loadSchedule(reloadGroupId)
                onSuccess()
            } else _error.value = e.message
        } finally { _isLoading.value = false }
    }

    fun deleteLesson(lessonId: Int, reloadGroupId: Int, onSuccess: () -> Unit = {}) = viewModelScope.launch {
        _isLoading.value = true
        try {
            deleteLessonUseCase.execute(lessonId)
            if (reloadGroupId != 0) loadSchedule(reloadGroupId)
            onSuccess()
        } catch (e: Exception) { _error.value = e.message }
        finally { _isLoading.value = false }
    }

    fun dismissConflictDialog() { _conflictDialogState.value = null }
}