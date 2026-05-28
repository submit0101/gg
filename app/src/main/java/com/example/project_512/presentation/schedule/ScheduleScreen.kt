package com.example.project_512.presentation.schedule

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_512.domain.model.Group
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Teacher
import com.example.project_512.presentation.report.ReportScreen
import com.example.project_512.presentation.report.ReportViewModel
import com.example.project_512.presentation.schedule.components.*
import com.example.project_512.presentation.util.HtmlScheduleExporter
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    reportViewModel: ReportViewModel
) {
    val filteredSchedule by viewModel.scheduleState.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val teacherLoading by viewModel.isTeacherScheduleLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val groups by viewModel.groupsState.collectAsState()
    val subjects by viewModel.subjectsState.collectAsState()
    val teachers by viewModel.teachersState.collectAsState()
    val timeSlots by viewModel.timeSlotsState.collectAsState()
    val weekTypes by viewModel.weekTypesState.collectAsState()
    val cabinets by viewModel.cabinetsState.collectAsState()
    val availableCabinets by viewModel.availableCabinets.collectAsState()

    var mainTab by remember { mutableStateOf(0) }
    var filtersVisible by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf(1) }
    var selectedGroup by remember { mutableStateOf<Group?>(null) }
    var selectedTeacher by remember { mutableStateOf<Teacher?>(null) }
    var showSelectionSheet by remember { mutableStateOf(false) }

    var lessonsToMove by remember { mutableStateOf<List<Lesson>?>(null) }
    var subgroupSelectionList by remember { mutableStateOf<List<Lesson>?>(null) }
    var lessonModalState by remember { mutableStateOf<Lesson?>(null) }
    var creatingLessonFull by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val currentGroupId = selectedGroup?.id ?: 0
    val currentTeacherId = selectedTeacher?.id ?: 0
    val context = LocalContext.current
    val nowTime = remember { LocalTime.now() }
    val todayDayId = remember { LocalDate.now().dayOfWeek.value }

    LaunchedEffect(groups) { if (selectedGroup == null && groups.isNotEmpty()) selectedGroup = groups.first() }
    LaunchedEffect(teachers) { if (selectedTeacher == null && teachers.isNotEmpty()) selectedTeacher = teachers.first() }
    LaunchedEffect(todayDayId) { selectedDay = todayDayId }

    LaunchedEffect(lessonsToMove) {
        if (!lessonsToMove.isNullOrEmpty()) {
            val result = snackbarHostState.showSnackbar("Выберите ячейку для вставки", "Отмена", duration = SnackbarDuration.Indefinite)
            if (result == SnackbarResult.ActionPerformed) lessonsToMove = null
        } else snackbarHostState.currentSnackbarData?.dismiss()
    }

    LaunchedEffect(mainTab, selectedGroup, selectedTeacher) {
        if (mainTab != 2) {
            viewModel.resetFilters()
            when (mainTab) {
                0 -> if (currentGroupId != 0) viewModel.loadSchedule(currentGroupId)
                1 -> selectedTeacher?.let { viewModel.loadTeacherSchedule(it.id) }
            }
        }
    }

    val currentSlotId = remember(timeSlots, nowTime) {
        timeSlots.find { !nowTime.isBefore(it.startTime) && !nowTime.isAfter(it.endTime) }?.id
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(shadowElevation = 2.dp) {
                TabRow(selectedTabIndex = mainTab) {
                    Tab(selected = mainTab == 0, onClick = { mainTab = 0; filtersVisible = false }, text = { Text("Группа") })
                    Tab(selected = mainTab == 1, onClick = { mainTab = 1; filtersVisible = false }, text = { Text("Преподаватель") })
                    Tab(selected = mainTab == 2, onClick = { mainTab = 2 }, text = { Text("Отчеты") })
                }
            }
        }
    ) { padding ->
        if (mainTab == 2) {
            Box(modifier = Modifier.padding(padding)) { ReportScreen(reportViewModel, viewModel) }
        } else {
            SwipeRefresh(
                state = rememberSwipeRefreshState(if (mainTab == 0) loading else teacherLoading),
                onRefresh = { if (mainTab == 0) viewModel.loadSchedule(currentGroupId) else selectedTeacher?.let { viewModel.loadTeacherSchedule(it.id) } },
                modifier = Modifier.padding(padding)
            ) {
                Column(Modifier.fillMaxSize()) {
                    ModernScheduleTopBar(
                        title = if (mainTab == 0) selectedGroup?.name ?: "Группа" else selectedTeacher?.fullName ?: "Преподаватель",
                        subtitle = if (mainTab == 0) "Группа" else "Преподаватель",
                        onTitleClick = { showSelectionSheet = true },
                        onToggleFilters = { filtersVisible = !filtersVisible },
                        isFiltersVisible = filtersVisible,
                        isGridView = isGridView,
                        onToggleView = { isGridView = !isGridView },
                        isSheetOpen = showSelectionSheet,
                        onExportClick = {
                            filteredSchedule?.let { HtmlScheduleExporter.exportAndShare(context, it, "Расписание") }
                        }
                    )

                    AnimatedVisibility(visible = !isGridView) { DaySelectorRow(selectedDay) { selectedDay = it } }

                    AnimatedVisibility(visible = filtersVisible) {
                        ScheduleFiltersModern(
                            groups = if (mainTab == 1) groups else null,
                            selectedGroupFilter = filterState.groupId,
                            onGroupFilterChange = { viewModel.setGroupFilter(it) },
                            teachers = if (mainTab == 0) teachers else null,
                            selectedTeacherFilterId = filterState.teacherId,
                            onTeacherFilterChange = { viewModel.setTeacherFilter(it) },
                            selectedWeekFilter = filterState.weekTypeId,
                            onWeekFilterChange = { viewModel.setWeekFilter(it) },
                            subjects = subjects,
                            selectedSubjectFilterId = filterState.subjectId,
                            onSubjectFilterChange = { viewModel.setSubjectFilter(it) },
                            onResetFilters = { selectedDay = todayDayId; viewModel.resetFilters() }
                        )
                    }

                    Column(Modifier.padding(horizontal = 12.dp)) {
                        if (error != null) Box(Modifier.fillMaxSize(), Alignment.Center) { Text(error ?: "Ошибка", color = Color.Red) }
                        else if (filteredSchedule != null) {
                            if (isGridView) {
                                ScheduleGrid(
                                    scheduleData = filteredSchedule!!,
                                    timeSlots = timeSlots,
                                    lessonsToMove = lessonsToMove,
                                    currentDayId = todayDayId,
                                    currentSlotId = currentSlotId,
                                    showGroupName = mainTab == 1,
                                    onLessonClick = { clicked ->
                                        if (!lessonsToMove.isNullOrEmpty()) lessonsToMove = clicked
                                        else if (clicked.size == 1) lessonModalState = clicked.first()
                                        else subgroupSelectionList = clicked
                                    },
                                    onEmptySlotClick = { t, d, w ->
                                        val items = lessonsToMove?.toList()
                                        if (!items.isNullOrEmpty()) {
                                            viewModel.tryMoveMultipleLessons(items, t, d, mainTab == 1, if (mainTab == 1) currentTeacherId else currentGroupId)
                                            lessonsToMove = null
                                        } else viewModel.onEmptySlotClicked(d, t, w)
                                    }
                                )
                            } else {
                                val slots = filteredSchedule!!.schedule[selectedDay] ?: emptyList()
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    slots.forEach { slot ->
                                        slot.lessons.forEach { lesson ->
                                            item { LessonCardDisplay(lesson, slot.timeSlotDisplay, mainTab == 1) }
                                        }
                                    }
                                }
                            }
                        }
                        if (mainTab == 0 && isGridView) Button(modifier = Modifier.fillMaxWidth(), onClick = { creatingLessonFull = true }) { Text("Добавить пару") }
                    }
                }
            }

            if (showSelectionSheet) {
                SelectionBottomSheet(
                    title = if (mainTab == 0) "группу" else "преподавателя",
                    items = if (mainTab == 0) groups.map { it.id to it.name } else teachers.map { it.id to it.fullName },
                    selectedId = if (mainTab == 0) currentGroupId else currentTeacherId,
                    onDismiss = { showSelectionSheet = false },
                    onSelect = { id ->
                        if (mainTab == 0) selectedGroup = groups.find { it.id == id } else selectedTeacher = teachers.find { it.id == id }
                        showSelectionSheet = false
                    }
                )
            }

            ScheduleDialogHandler(
                viewModel, groups, subjects, teachers, cabinets, availableCabinets, timeSlots, weekTypes,
                if (mainTab == 0) currentGroupId else currentTeacherId, mainTab == 1,
                lessonModalState, { lessonModalState = null }, { lessonsToMove = listOf(it) },
                creatingLessonFull, { creatingLessonFull = false }, deleteDialog, { deleteDialog = null }
            )
        }

        subgroupSelectionList?.let { lessons ->
            SubgroupSelectionSheet(
                lessons = lessons,
                onDismiss = { subgroupSelectionList = null },
                onLessonSelected = { subgroupSelectionList = null; lessonModalState = it },
                onMoveBoth = { subgroupSelectionList = null; lessonsToMove = it }
            )
        }
    }
}