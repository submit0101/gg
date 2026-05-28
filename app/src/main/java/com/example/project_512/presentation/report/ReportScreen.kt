package com.example.project_512.presentation.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_512.domain.model.DynamicReportResult
import com.example.project_512.presentation.report.components.*
import com.example.project_512.presentation.schedule.ScheduleViewModel
import com.example.project_512.presentation.schedule.components.ClickableMenuField
import com.example.project_512.presentation.schedule.components.SelectionBottomSheet
import com.example.project_512.presentation.util.ExcelExporter
import com.example.project_512.presentation.util.PdfExporter

fun getBuildingSuffix(buildingName: String?): String {
    if (buildingName.isNullOrBlank()) return ""
    return when {
        buildingName.contains("Нов", ignoreCase = true) -> "(н)"
        buildingName.contains("Стар", ignoreCase = true) -> "(с)"
        else -> "(${buildingName.take(1).lowercase()})"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    reportViewModel: ReportViewModel,
    scheduleViewModel: ScheduleViewModel
) {
    val crossTabFields = listOf(
        "Teacher" to "Преподаватели",
        "Group" to "Группы",
        "Cabinet" to "Кабинеты",
        "Building" to "Корпуса",
        "Subject" to "Предметы"
    )

    var crossTabRowField by remember { mutableStateOf("Teacher") }
    var crossTabColField by remember { mutableStateOf("Subject") }
    var showCrossTabRowSheet by remember { mutableStateOf(false) }
    var showCrossTabColSheet by remember { mutableStateOf(false) }

    var methodicalTeacherIds by remember { mutableStateOf(listOf<Int>()) }
    var showMethodicalTeacherSheet by remember { mutableStateOf(false) }

    val crossTabState by reportViewModel.crossTabState.collectAsState()
    val methodicalState by reportViewModel.methodicalWindowsState.collectAsState()

    var selectedReportTab by remember { mutableStateOf(0) }
    val tabs = listOf("Группы", "Преподаватели", "Аудитории", "Сетка (Преп)", "Сетка (Ауд)", "Свободные", "Кросс-таб", "Мет. окна")

    val groupState by reportViewModel.groupUsageState.collectAsState()
    val teacherUsageState by reportViewModel.teacherUsageState.collectAsState()
    val cabinetUsageState by reportViewModel.cabinetUsageState.collectAsState()
    val scheduleState by reportViewModel.scheduleReportState.collectAsState()
    val freeCabinetFilter by reportViewModel.freeCabinetFilter.collectAsState()
    val availableCabinetsState by reportViewModel.availableCabinetsState.collectAsState()
    val teachers by scheduleViewModel.teachersState.collectAsState()
    val cabinets by scheduleViewModel.cabinetsState.collectAsState()
    val weekTypes by scheduleViewModel.weekTypesState.collectAsState()
    val timeSlots by scheduleViewModel.timeSlotsState.collectAsState()

    var selectedTeacherId by remember { mutableStateOf(0) }
    var selectedCabinetId by remember { mutableStateOf(0) }
    var selectedWeekTypeId by remember { mutableStateOf(0) }
    var selectedDayId by remember { mutableStateOf(0) }
    var cabinetGrouping by remember { mutableStateOf(0) }

    val context = LocalContext.current
    val daysOfWeek = listOf(
        0 to "День недели",
        1 to "Понедельник", 2 to "Вторник", 3 to "Среда",
        4 to "Четверг", 5 to "Пятница", 6 to "Суббота"
    )

    var showWeekSheet by remember { mutableStateOf(false) }
    var showDaySheet by remember { mutableStateOf(false) }
    var showTeacherSheet by remember { mutableStateOf(false) }
    var showCabinetSheet by remember { mutableStateOf(false) }
    var showTimeSheet by remember { mutableStateOf(false) }
    var showGroupingSheet by remember { mutableStateOf(false) }

    LaunchedEffect(teachers) { if (selectedTeacherId == 0 && teachers.isNotEmpty()) selectedTeacherId = teachers.first().id }
    LaunchedEffect(cabinets) { if (selectedCabinetId == 0 && cabinets.isNotEmpty()) selectedCabinetId = cabinets.first().id }

    LaunchedEffect(selectedReportTab, selectedTeacherId, selectedCabinetId, selectedWeekTypeId, selectedDayId) {
        if (selectedReportTab < 5) {
            val weekArg = if (selectedWeekTypeId == 0) null else selectedWeekTypeId
            val dayArg = if (selectedDayId == 0) null else selectedDayId

            when (selectedReportTab) {
                0 -> reportViewModel.loadGroupUsage(weekTypeId = weekArg, dayOfWeekId = dayArg)
                1 -> reportViewModel.loadTeacherUsage(weekTypeId = weekArg, dayOfWeekId = dayArg)
                2 -> reportViewModel.loadCabinetUsage(weekTypeId = weekArg, dayOfWeekId = dayArg)
                3 -> if (selectedTeacherId != 0) reportViewModel.loadTeacherScheduleMap(selectedTeacherId, selectedWeekTypeId)
                4 -> if (selectedCabinetId != 0) reportViewModel.loadCabinetScheduleMap(selectedCabinetId, selectedWeekTypeId)
            }
        }
    }

    var isFabMenuExpanded by remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(targetValue = if (isFabMenuExpanded) 45f else 0f, label = "fab")

    Scaffold(
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                AnimatedVisibility(
                    visible = isFabMenuExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 16.dp)) {
                        val canExportExcel = selectedReportTab in listOf(0, 1, 2, 5)
                        if (canExportExcel) {
                            SmallFloatingActionButton(
                                onClick = {
                                    isFabMenuExpanded = false
                                    when (selectedReportTab) {
                                        0 -> if (groupState is ReportUiState.Success) ExcelExporter.exportGroups(context, (groupState as ReportUiState.Success).data)
                                        1 -> if (teacherUsageState is ReportUiState.Success) ExcelExporter.exportTeachers(context, (teacherUsageState as ReportUiState.Success).data)
                                        2 -> if (cabinetUsageState is ReportUiState.Success) ExcelExporter.exportCabinetsUsage(context, (cabinetUsageState as ReportUiState.Success).data)
                                        5 -> if (availableCabinetsState is ReportUiState.Success) ExcelExporter.exportFreeCabinets(context, (availableCabinetsState as ReportUiState.Success).data)
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = "Excel")
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        val canExportPdf = selectedReportTab in listOf(3, 4)
                        if (canExportPdf) {
                            SmallFloatingActionButton(
                                onClick = {
                                    isFabMenuExpanded = false
                                    if (scheduleState is ReportUiState.Success) {
                                        val data = (scheduleState as ReportUiState.Success).data
                                        val title = if (selectedReportTab == 3) {
                                            val tName = teachers.find { it.id == selectedTeacherId }?.fullName ?: "Преподаватель"
                                            "Расписание: $tName"
                                        } else {
                                            val selectedCab = cabinets.find { it.id == selectedCabinetId }
                                            val cNum = selectedCab?.number ?: "Кабинет"
                                            val suffix = getBuildingSuffix(selectedCab?.buildingName)
                                            "Расписание: Ауд. $cNum $suffix"
                                        }
                                        PdfExporter.exportScheduleToPdf(context, title, data)
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF")
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }

                if (selectedReportTab < 6) {
                    FloatingActionButton(
                        onClick = { isFabMenuExpanded = !isFabMenuExpanded },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.rotate(fabRotation))
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedReportTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedReportTab]),
                        height = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedReportTab == index,
                        onClick = { selectedReportTab = index },
                        text = {
                            Text(
                                title,
                                style = if (selectedReportTab == index) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selectedReportTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                LazyRow(
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (selectedReportTab) {
                        5 -> {
                            item {
                                val wName = weekTypes.find { it.id == freeCabinetFilter.weekTypeId }?.name ?: "Любая"
                                ClickableMenuField(wName, "Неделя", onClick = { showWeekSheet = true })
                            }
                            item {
                                val dName = daysOfWeek.find { it.first == freeCabinetFilter.dayId }?.second ?: "День"
                                ClickableMenuField(dName, "День", onClick = { showDaySheet = true })
                            }
                            item {
                                val tName = timeSlots.find { it.id == freeCabinetFilter.timeSlotId }?.let { "${it.id} пара" } ?: "Время"
                                ClickableMenuField(tName, "Пара", onClick = { showTimeSheet = true })
                            }
                        }
                        6 -> {
                            item {
                                val rName = crossTabFields.find { it.first == crossTabRowField }?.second ?: "Ось Y"
                                ClickableMenuField(rName, "Строки (Y)", onClick = { showCrossTabRowSheet = true })
                            }
                            item {
                                val cName = crossTabFields.find { it.first == crossTabColField }?.second ?: "Ось X"
                                ClickableMenuField(cName, "Колонки (X)", onClick = { showCrossTabColSheet = true })
                            }
                            item {
                                Button(
                                    onClick = {
                                        if (crossTabRowField != crossTabColField) {
                                            reportViewModel.loadCrossTabReport(crossTabRowField, crossTabColField, null)
                                        }
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("Построить")
                                }
                            }
                        }
                        7 -> {
                            item {
                                val wName = weekTypes.find { it.id == selectedWeekTypeId }?.name ?: "Числитель"
                                ClickableMenuField(wName, "Неделя", onClick = { showWeekSheet = true })
                            }
                            item {
                                ClickableMenuField("${methodicalTeacherIds.size} выбрано", "Преподаватели", onClick = { showMethodicalTeacherSheet = true })
                            }
                            item {
                                Button(
                                    onClick = {
                                        if (methodicalTeacherIds.isNotEmpty()) {
                                            reportViewModel.loadMethodicalWindows(methodicalTeacherIds, selectedWeekTypeId)
                                        }
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("Сформировать")
                                }
                            }
                        }
                        else -> {
                            item {
                                val wName = weekTypes.find { it.id == selectedWeekTypeId }?.name ?: "Все"
                                ClickableMenuField(wName, "Тип недели", onClick = { showWeekSheet = true })
                            }

                            if (selectedReportTab <= 2) {
                                item {
                                    val dName = daysOfWeek.find { it.first == selectedDayId }?.second ?: "Все"
                                    ClickableMenuField(dName, "День недели", onClick = { showDaySheet = true })
                                }
                            }

                            if (selectedReportTab == 2) {
                                item {
                                    val gName = when (cabinetGrouping) {
                                        1 -> "По корпусам"
                                        2 -> "По загрузке"
                                        else -> "Без группировки"
                                    }
                                    ClickableMenuField(gName, "Группировка", onClick = { showGroupingSheet = true })
                                }
                            }

                            if (selectedReportTab == 3) {
                                item {
                                    val tName = teachers.find { it.id == selectedTeacherId }?.fullName?.split(" ")?.getOrNull(0) ?: "Выбрать"
                                    ClickableMenuField(tName, "Преподаватель", onClick = { showTeacherSheet = true })
                                }
                            }

                            if (selectedReportTab == 4) {
                                item {
                                    val selectedCab = cabinets.find { it.id == selectedCabinetId }
                                    val cName = selectedCab?.let { cab ->
                                        val suffix = getBuildingSuffix(cab.buildingName)
                                        "${cab.number} $suffix"
                                    } ?: "Выбрать"
                                    ClickableMenuField(cName, "Аудитория", onClick = { showCabinetSheet = true })
                                }
                            }
                        }
                    }
                }
            }

            Box(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                if (selectedReportTab == 5 && (freeCabinetFilter.dayId == 0 || freeCabinetFilter.timeSlotId == 0 || freeCabinetFilter.weekTypeId == 0)) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(Modifier.height(16.dp))
                            Text("Укажите параметры поиска", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    when (selectedReportTab) {
                        0 -> ReportContent(groupState) { list ->
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { ChartSection("Загруженность групп", list.map { it.groupName to it.usagePercentage.toFloat() }, context) }
                                items(list) { item -> UsageStatCard(title = item.groupName, percentage = item.usagePercentage, current = item.totalScheduledLessons, max = item.maxPossibleLessons, icon = Icons.Default.Groups) }
                            }
                        }
                        1 -> ReportContent(teacherUsageState) { list ->
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { ChartSection("Загруженность преподавателей", list.map { it.teacherFullName to it.usagePercentage.toFloat() }, context) }
                                items(list) { item -> UsageStatCard(title = item.teacherFullName, percentage = item.usagePercentage, current = item.totalLessons, max = item.maxPossibleLessons, icon = Icons.Default.Person) }
                            }
                        }
                        2 -> ReportContent(cabinetUsageState) { list ->
                            val expandedGroups = remember { mutableStateMapOf<String, Boolean>() }
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item {
                                    ChartSection("Загруженность аудиторий", list.map {
                                        "Ауд. ${it.cabinetNumber} ${getBuildingSuffix(it.buildingName)}" to it.usagePercentage.toFloat()
                                    }, context)
                                }
                                if (cabinetGrouping == 0) {
                                    items(list) { item ->
                                        UsageStatCard(
                                            title = "Каб. ${item.cabinetNumber} ${getBuildingSuffix(item.buildingName)}",
                                            percentage = item.usagePercentage,
                                            current = item.totalLessons,
                                            max = 50,
                                            icon = Icons.Default.MeetingRoom
                                        )
                                    }
                                } else {
                                    val groupedList = if (cabinetGrouping == 1) {
                                        list.groupBy { it.buildingName ?: "Прочее" }.toSortedMap()
                                    } else {
                                        list.groupBy {
                                            when {
                                                it.usagePercentage >= 70.0 -> "Высокая загрузка"
                                                it.usagePercentage >= 40.0 -> "Средняя загрузка"
                                                else -> "Низкая загрузка"
                                            }
                                        }
                                    }
                                    groupedList.forEach { (groupName, itemsInGroup) ->
                                        val isExpanded = expandedGroups[groupName] ?: true
                                        item {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp).clip(MaterialTheme.shapes.small).clickable { expandedGroups[groupName] = !isExpanded }
                                            ) {
                                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text(text = "$groupName (${itemsInGroup.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                                    Icon(imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                                }
                                            }
                                        }
                                        if (isExpanded) {
                                            items(itemsInGroup) { item ->
                                                UsageStatCard(
                                                    title = "Каб. ${item.cabinetNumber} ${getBuildingSuffix(item.buildingName)}",
                                                    percentage = item.usagePercentage,
                                                    current = item.totalLessons,
                                                    max = 50,
                                                    icon = Icons.Default.MeetingRoom
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        3, 4 -> ReportContent(scheduleState) { list ->
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)) { item { ScheduleTable(schedule = list) } }
                        }
                        5 -> ReportContent(availableCabinetsState) { list ->
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                item { Text("Найдено: ${list.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                                items(list) { CabinetItemCard(it) }
                            }
                        }
                        6 -> ReportContent(crossTabState) { result ->
                            LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), modifier = Modifier.fillMaxSize()) {
                                item {
                                    val rName = crossTabFields.find { it.first == crossTabRowField }?.second ?: ""
                                    val cName = crossTabFields.find { it.first == crossTabColField }?.second ?: ""

                                    Text(
                                        text = "Матрица: $rName / $cName",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        CrossTabTable(result = result)
                                    }
                                }
                            }
                        }
                        7 -> ReportContent(methodicalState) { list ->
                            val filteredList = list.filter { it.dayName != "Воскресенье" }

                            if (filteredList.isEmpty()) {
                                Box(Modifier.fillMaxSize(), Alignment.Center) {
                                    Text("Окон не найдено", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item {
                                        Text(
                                            text = "Найдено окон: ${filteredList.size}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    }

                                    val groupedByDay = filteredList.groupBy { it.dayName }

                                    groupedByDay.forEach { (day, windows) ->
                                        item {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.small,
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.CalendarToday,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = day.uppercase(),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        items(windows) { window ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        shape = MaterialTheme.shapes.small
                                                    ) {
                                                        Text(
                                                            text = window.timeDisplay,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }

                                                    Spacer(Modifier.width(12.dp))

                                                    Surface(
                                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                                        shape = CircleShape
                                                    ) {
                                                        Text(
                                                            text = window.freeTeachersCount.toString(),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                                        )
                                                    }

                                                    Spacer(Modifier.width(12.dp))

                                                    Text(
                                                        text = window.freeTeachersNames,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isFabMenuExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { isFabMenuExpanded = false }
            )
        }
    }

    if (showWeekSheet) {
        val items = mutableListOf(0 to "Все/Любая")
        items.addAll(weekTypes.map { it.id to it.name })
        SelectionBottomSheet(
            title = "Выберите тип недели",
            items = items,
            selectedId = if (selectedReportTab == 5) freeCabinetFilter.weekTypeId else selectedWeekTypeId,
            onDismiss = { showWeekSheet = false },
            onSelect = {
                if (selectedReportTab == 5) reportViewModel.updateFreeCabinetFilter(weekTypeId = it)
                else selectedWeekTypeId = it
                showWeekSheet = false
            }
        )
    }

    if (showDaySheet) {
        SelectionBottomSheet(
            title = "Выберите день",
            items = daysOfWeek,
            selectedId = if (selectedReportTab == 5) freeCabinetFilter.dayId else selectedDayId,
            onDismiss = { showDaySheet = false },
            onSelect = {
                if (selectedReportTab == 5) reportViewModel.updateFreeCabinetFilter(dayId = it)
                else selectedDayId = it
                showDaySheet = false
            }
        )
    }

    if (showTeacherSheet) {
        SelectionBottomSheet(
            title = "Выберите преподавателя",
            items = teachers.map { it.id to it.fullName },
            selectedId = selectedTeacherId,
            onDismiss = { showTeacherSheet = false },
            onSelect = { selectedTeacherId = it; showTeacherSheet = false }
        )
    }

    if (showCabinetSheet) {
        SelectionBottomSheet(
            title = "Выберите аудиторию",
            items = cabinets.map {
                it.id to "Каб. ${it.number} ${getBuildingSuffix(it.buildingName)}"
            },
            selectedId = selectedCabinetId,
            onDismiss = { showCabinetSheet = false },
            onSelect = { selectedCabinetId = it; showCabinetSheet = false }
        )
    }

    if (showTimeSheet) {
        val items = mutableListOf(0 to "Любое")
        items.addAll(timeSlots.map { it.id to "${it.id} пара (${it.startTime})" })
        SelectionBottomSheet(
            title = "Выберите время",
            items = items,
            selectedId = freeCabinetFilter.timeSlotId,
            onDismiss = { showTimeSheet = false },
            onSelect = { reportViewModel.updateFreeCabinetFilter(timeSlotId = it); showTimeSheet = false }
        )
    }

    if (showGroupingSheet) {
        SelectionBottomSheet(
            title = "Группировка аудиторий",
            items = listOf(0 to "Без группировки", 1 to "По корпусам", 2 to "По уровню загрузки"),
            selectedId = cabinetGrouping,
            onDismiss = { showGroupingSheet = false },
            onSelect = { cabinetGrouping = it; showGroupingSheet = false }
        )
    }

    if (showCrossTabRowSheet) {
        SelectionBottomSheet(
            title = "Выберите Ось Y (Строки)",
            items = crossTabFields.mapIndexed { index, pair -> index to pair.second },
            selectedId = crossTabFields.indexOfFirst { it.first == crossTabRowField },
            onDismiss = { showCrossTabRowSheet = false },
            onSelect = { index ->
                crossTabRowField = crossTabFields[index].first
                showCrossTabRowSheet = false
            }
        )
    }

    if (showCrossTabColSheet) {
        SelectionBottomSheet(
            title = "Выберите Ось X (Колонки)",
            items = crossTabFields.mapIndexed { index, pair -> index to pair.second },
            selectedId = crossTabFields.indexOfFirst { it.first == crossTabColField },
            onDismiss = { showCrossTabColSheet = false },
            onSelect = { index ->
                crossTabColField = crossTabFields[index].first
                showCrossTabColSheet = false
            }
        )
    }

    if (showMethodicalTeacherSheet) {
        SelectionBottomSheet(
            title = "Добавить преподавателя",
            items = teachers.map { it.id to it.fullName },
            selectedId = -1,
            onDismiss = { showMethodicalTeacherSheet = false },
            onSelect = { id ->
                if (!methodicalTeacherIds.contains(id)) {
                    methodicalTeacherIds = methodicalTeacherIds + id
                } else {
                    methodicalTeacherIds = methodicalTeacherIds - id
                }
            }
        )
    }
}

@Composable
fun <T> ReportContent(
    state: ReportUiState<T>,
    content: @Composable (T) -> Unit
) {
    when (state) {
        is ReportUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        is ReportUiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text(state.message, color = MaterialTheme.colorScheme.error) }
        is ReportUiState.Empty -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Нет данных", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        is ReportUiState.Success -> content(state.data)
    }
}

@Composable
fun ChartSection(title: String, data: List<Pair<String, Float>>, context: android.content.Context) {
    val chartData = data.sortedByDescending { it.second }.take(5)
    if (chartData.isNotEmpty()) {
        ExpandablePieChartCard(
            title = title,
            data = chartData,
            onExport = { shareChartAsImage(context, title, chartData) }
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun CrossTabTable(result: DynamicReportResult) {
    val maxValue = remember(result) {
        result.rows.flatMap { it.cells }
            .mapNotNull { it.toFloatOrNull() }
            .maxOrNull() ?: 1f
    }

    val horizontalScrollState = rememberScrollState()
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val cellHeight = 48.dp

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .height(cellHeight)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, borderColor)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("Оси Y \\ X", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            result.rows.forEach { row ->
                Box(
                    modifier = Modifier
                        .height(cellHeight)
                        .fillMaxWidth()
                        .border(1.dp, borderColor)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = row.rowHeader,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
            result.columns.forEachIndexed { colIndex, colName ->
                Column(modifier = Modifier.width(80.dp)) {
                    Box(
                        modifier = Modifier
                            .height(cellHeight)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, borderColor)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = colName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    result.rows.forEach { row ->
                        val cellValStr = row.cells.getOrNull(colIndex) ?: "0"
                        val cellVal = cellValStr.toFloatOrNull() ?: 0f

                        val alpha = if (maxValue > 0) 0.15f + ((cellVal / maxValue) * 0.85f) else 0f
                        val bgColor = if (cellVal > 0) Color(0xFF0EA5E9).copy(alpha = alpha) else Color.Transparent
                        val textColor = when {
                            cellVal <= 0 -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            alpha > 0.55f -> Color.White
                            else -> Color(0xFF0EA5E9)
                        }

                        Box(
                            modifier = Modifier
                                .height(cellHeight)
                                .fillMaxWidth()
                                .background(bgColor)
                                .border(1.dp, borderColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (cellVal > 0) cellValStr else "—",
                                color = textColor,
                                fontWeight = if (cellVal > 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}