package com.example.project_512.presentation.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.presentation.schedule.ScheduleViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    scheduleViewModel: ScheduleViewModel,
    onNavigateTo: (String) -> Unit
) {
    val subjects by scheduleViewModel.subjectsState.collectAsState()
    val teachers by scheduleViewModel.teachersState.collectAsState()
    val groups by scheduleViewModel.groupsState.collectAsState()
    val cabinets by scheduleViewModel.cabinetsState.collectAsState()
    val timeSlots by scheduleViewModel.timeSlotsState.collectAsState()
    val isLoading by scheduleViewModel.isLoading.collectAsState()

    val swipeState = rememberSwipeRefreshState(isRefreshing = isLoading)
    val today = remember { LocalDate.now() }

    SwipeRefresh(
        state = swipeState,
        onRefresh = { scheduleViewModel.loadAuxiliaryData() }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                DispatcherHeader(today)
            }

            item {
                if (timeSlots.isNotEmpty()) {
                    ExpandableBellScheduleCard(timeSlots)
                }
            }

            item {
                Text(
                    text = "Обзор базы данных",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                StatsRow(
                    subjectsCount = subjects.size,
                    teachersCount = teachers.size,
                    groupsCount = groups.size,
                    cabinetsCount = cabinets.size
                )
            }

            item {
                Text(
                    text = "Быстрое управление",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
                ManagementGrid(onNavigateTo)
            }
        }
    }
}

@Composable
fun DispatcherHeader(today: LocalDate) {
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    val dayName = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru")).replaceFirstChar { it.uppercase() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Панель Диспетчера",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$dayName, ${today.format(formatter)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun ExpandableBellScheduleCard(timeSlots: List<TimeSlot>) {
    var expanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(targetValue = if (expanded) 180f else 0f)

    val now = remember { LocalTime.now() }
    val sortedSlots = remember(timeSlots) { timeSlots.sortedBy { it.startTime } }

    val currentSlotIndex = sortedSlots.indexOfFirst { !now.isBefore(it.startTime) && !now.isAfter(it.endTime) }
    val currentSlot = if (currentSlotIndex != -1) sortedSlots[currentSlotIndex] else null

    val nextSlotIndex = sortedSlots.indexOfFirst { now.isBefore(it.startTime) }
    val nextSlot = if (nextSlotIndex != -1) sortedSlots[nextSlotIndex] else null

    val statusText = when {
        currentSlot != null -> "Идет ${currentSlotIndex + 1}-я пара (${currentSlot.startTime} - ${currentSlot.endTime})"
        nextSlot != null && sortedSlots.any { now.isAfter(it.endTime) } -> "Перемена. Следующая в ${nextSlot.startTime}"
        nextSlot != null -> "Пары еще не начались. Начало в ${nextSlot.startTime}"
        else -> "Учебный день окончен"
    }

    val statusColor = if (currentSlot != null) Color(0xFF4CAF50) else if (nextSlot != null) Color(0xFFFF9800) else Color.Gray

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .animateContentSize()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = statusColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "Expand",
                    modifier = Modifier.rotate(rotationState),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortedSlots.forEachIndexed { index, slot ->
                        val pairNumber = index + 1
                        val isActive = index == currentSlotIndex
                        val isPast = now.isAfter(slot.endTime)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = pairNumber.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${slot.startTime} - ${slot.endTime}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isActive) MaterialTheme.colorScheme.onSurface else if (isPast) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (isActive) {
                                Text("Сейчас", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsRow(
    subjectsCount: Int,
    teachersCount: Int,
    groupsCount: Int,
    cabinetsCount: Int
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Группы",
                count = groupsCount,
                icon = Icons.Default.Groups,
                color = Color(0xFF42A5F5),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Преподаватели",
                count = teachersCount,
                icon = Icons.Default.Person,
                color = Color(0xFFEF5350),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Аудитории",
                count = cabinetsCount,
                icon = Icons.Default.MeetingRoom,
                color = Color(0xFF66BB6A),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Предметы",
                count = subjectsCount,
                icon = Icons.Default.Book,
                color = Color(0xFFFFA726),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ManagementGrid(onNavigateTo: (String) -> Unit) {
    val items = listOf(
        ManagementItem("Расписание", "Редактирование сетки", Icons.Default.DateRange, MaterialTheme.colorScheme.primary, "schedule"),
        ManagementItem("Предметы", "База данных дисциплин", Icons.Default.Book, Color.Gray, "subjects"),
        ManagementItem("Преподаватели", "Список сотрудников", Icons.Default.Person, Color.Gray, "teachers"),
        ManagementItem("Группы", "Студенческие группы", Icons.Default.Groups, Color.Gray, "groups"),
        ManagementItem("Аудитории", "Аудиторный фонд", Icons.Default.MeetingRoom, Color.Gray, "cabinets"),
        ManagementItem("Звонки", "Временные слоты", Icons.Default.AccessTime, Color.DarkGray, "timeslots")
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { item ->
                    ManagementCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(item.route) }
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ManagementCard(
    item: ManagementItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = item.color,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .alpha(0.8f)
            )

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

data class ManagementItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val route: String
)