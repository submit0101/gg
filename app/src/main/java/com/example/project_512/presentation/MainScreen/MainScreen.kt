package com.example.project_512.presentation.main

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.project_512.presentation.building.BuildingScreen
import com.example.project_512.presentation.cabinet.CabinetScreen
import com.example.project_512.presentation.group.GroupScreen
import com.example.project_512.presentation.home.HomeScreen
import com.example.project_512.presentation.report.ReportViewModel
import com.example.project_512.presentation.schedule.ScheduleScreen
import com.example.project_512.presentation.schedule.ScheduleViewModel
import com.example.project_512.presentation.settings.SettingsSheet
import com.example.project_512.presentation.subject.SubjectScreen
import com.example.project_512.presentation.teacher.TeacherScreen
import com.example.project_512.presentation.timeslot.TimeSlotScreen
import com.example.project_512.presentation.weektype.WeekTypeScreen
import com.example.project_512.ui.building.BuildingViewModel
import com.example.project_512.ui.cabinet.CabinetViewModel
import com.example.project_512.ui.group.GroupViewModel
import com.example.project_512.ui.subject.SubjectViewModel
import com.example.project_512.ui.teacher.TeacherViewModel
import com.example.project_512.ui.timeslot.TimeSlotViewModel
import com.example.project_512.ui.weektype.WeekTypeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    subjectViewModel: SubjectViewModel,
    buildingViewModel: BuildingViewModel,
    groupViewModel: GroupViewModel,
    timeSlotViewModel: TimeSlotViewModel,
    weekTypeViewModel: WeekTypeViewModel,
    teacherViewModel: TeacherViewModel,
    cabinetViewModel: CabinetViewModel,
    scheduleViewModel: ScheduleViewModel,
    reportViewModel: ReportViewModel,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onLogoutClick: () -> Unit
) {
    var selectedItem by remember { mutableStateOf("home") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val mainItems = listOf(
        DrawerItem("home", "Главная", Icons.Outlined.Home, Icons.Filled.Home),
        DrawerItem("schedule", "Расписание", Icons.Outlined.DateRange, Icons.Filled.DateRange)
    )

    val dictItems = listOf(
        DrawerItem("subjects", "Предметы", Icons.Outlined.Book, Icons.Filled.Book),
        DrawerItem("teachers", "Преподаватели", Icons.Outlined.Person, Icons.Filled.Person),
        DrawerItem("groups", "Группы", Icons.Outlined.Groups, Icons.Filled.Groups),
        DrawerItem("cabinets", "Аудитории", Icons.Outlined.MeetingRoom, Icons.Filled.MeetingRoom),
        DrawerItem("buildings", "Здания", Icons.Outlined.Apartment, Icons.Filled.Apartment),
        DrawerItem("positions", "Должности", Icons.Outlined.WorkOutline, Icons.Filled.Work)
    )

    val configItems = listOf(
        DrawerItem("timeslots", "Время пар", Icons.Outlined.AccessTime, Icons.Filled.AccessTime),
        DrawerItem("weektype", "Типы недели", Icons.Outlined.ViewWeek, Icons.Filled.ViewWeek)
    )

    val allItems = mainItems + dictItems + configItems + DrawerItem("settings", "Настройки", Icons.Default.Settings, Icons.Default.Settings)
    fun getScreenTitle(id: String) = allItems.find { it.id == id }?.title ?: "Аудиториум"

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerTonalElevation = 0.dp,
                modifier = Modifier.width(320.dp)
            ) {
                StylishDrawerHeader()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {

                    Text("Навигация", modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    mainItems.forEach { item ->
                        StylishDrawerItem(item, selectedItem) {
                            scope.launch { drawerState.close(); selectedItem = it }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text("Справочники", modifier = Modifier.padding(start = 16.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    dictItems.forEach { item ->
                        StylishDrawerItem(item, selectedItem) {
                            scope.launch { drawerState.close(); selectedItem = it }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text("Параметры", modifier = Modifier.padding(start = 16.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    configItems.forEach { item ->
                        StylishDrawerItem(item, selectedItem) {
                            scope.launch { drawerState.close(); selectedItem = it }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        onClick = { scope.launch { drawerState.close(); selectedItem = "settings" } },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedItem == "settings") MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedItem == "settings") Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = null,
                                tint = if (selectedItem == "settings") MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(
                                "Настройки",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (selectedItem == "settings") MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = getScreenTitle(selectedItem),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { paddingValues ->
            Crossfade(
                targetState = selectedItem,
                label = "ScreenTransition",
                modifier = Modifier.padding(paddingValues)
            ) { targetScreen ->
                Box(Modifier.fillMaxSize()) {
                    when (targetScreen) {
                        "home" -> HomeScreen(
                            scheduleViewModel = scheduleViewModel,
                            onNavigateTo = { route -> selectedItem = route }
                        )
                        "subjects" -> SubjectScreen(subjectViewModel)
                        "teachers" -> TeacherScreen(teacherViewModel)
                        "buildings" -> BuildingScreen(buildingViewModel)
                        "cabinets" -> CabinetScreen(cabinetViewModel)
                        "groups" -> GroupScreen(groupViewModel)
                        "schedule" -> ScheduleScreen(
                            viewModel = scheduleViewModel,
                            reportViewModel = reportViewModel
                        )
                        "timeslots" -> TimeSlotScreen(timeSlotViewModel)
                        "weektype" -> WeekTypeScreen(weekTypeViewModel)
                        "settings" -> SettingsSheet(
                            isDarkTheme = isDarkTheme,
                            onThemeChange = onThemeChange,
                            onDismiss = { selectedItem = "home" },
                            onLogoutClick = onLogoutClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StylishDrawerHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                        MaterialTheme.colorScheme.tertiary
                    )
                )
            )
    ) {
        Box(
            Modifier
                .size(200.dp)
                .offset(x = (-50).dp, y = (-50).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        Box(
            Modifier
                .size(100.dp)
                .offset(x = 250.dp, y = 80.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(56.dp),
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {

                    Image(
                        painter = painterResource(id = com.example.project_512.R.drawable.logo),
                        contentDescription = "Logo",
                        modifier = Modifier.fillMaxSize().padding(8.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Аудиториум",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Управление расписанием",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun StylishDrawerItem(
    item: DrawerItem,
    selectedId: String,
    onClick: (String) -> Unit
) {
    val isSelected = item.id == selectedId

    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val icon = if (isSelected) item.activeIcon else item.icon

    Surface(
        onClick = { onClick(item.id) },
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

data class DrawerItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val activeIcon: ImageVector
)