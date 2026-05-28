package com.example.project_512.presentation.schedule.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Schedule
import com.example.project_512.domain.model.TimeSlot

@Composable
fun ScheduleGrid(
    scheduleData: Schedule,
    timeSlots: List<TimeSlot>,
    lessonsToMove: List<Lesson>?,
    currentDayId: Int? = null,
    currentSlotId: Int? = null,
    showGroupName: Boolean = false,
    onLessonClick: (List<Lesson>) -> Unit,
    onEmptySlotClick: (timeSlotId: Int, dayId: Int, weekTypeId: Int) -> Unit
) {
    val cellHeight = 125.dp
    val timeColWidth = 60.dp
    val dayColWidth = 160.dp
    val verticalScrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()
    val timeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val isDraggingMode = !lessonsToMove.isNullOrEmpty()

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(timeColWidth)
                .padding(top = 50.dp)
                .verticalScroll(verticalScrollState)
        ) {
            timeSlots.forEach { slot ->
                val isCurrentTime = slot.id == currentSlotId
                val currentTimeColor = if (isCurrentTime) MaterialTheme.colorScheme.primary else timeTextColor

                Box(
                    modifier = Modifier.height(cellHeight).fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(text = slot.startTime.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = currentTimeColor)
                        Text(text = slot.endTime.toString(), fontSize = 10.sp, color = currentTimeColor.copy(alpha = 0.7f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        LazyRow(modifier = Modifier.weight(1f)) {
            items(6) { dayIndex ->
                val dayId = dayIndex + 1
                val daySlots = scheduleData.schedule[dayId] ?: emptyList()
                val isToday = dayId == currentDayId

                Column(modifier = Modifier.width(dayColWidth).verticalScroll(verticalScrollState)) {
                    Box(modifier = Modifier.height(50.dp).fillMaxWidth().padding(bottom = 8.dp), contentAlignment = Alignment.Center) {
                        val dayName = when (dayId) { 1 -> "Пн"; 2 -> "Вт"; 3 -> "Ср"; 4 -> "Чт"; 5 -> "Пт"; 6 -> "Сб"; else -> "" }
                        if (isToday) {
                            Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(20.dp)) {
                                Text(text = "$dayName • Сегодня", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        } else {
                            Text(text = when (dayId) { 1 -> "Понедельник"; 2 -> "Вторник"; 3 -> "Среда"; 4 -> "Четверг"; 5 -> "Пятница"; 6 -> "Суббота"; else -> "" }, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }

                    for (i in timeSlots.indices) {
                        val currentTimeSlot = timeSlots[i]
                        val structuredSlot = daySlots.getOrNull(i)
                        val lessons = structuredSlot?.lessons ?: emptyList()

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                        Box(modifier = Modifier.height(cellHeight).fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
                            val lessonsFull = lessons.filter { it.weekTypeId == 3 }
                            val lessonsNum = lessons.filter { it.weekTypeId == 1 }
                            val lessonsDenom = lessons.filter { it.weekTypeId == 2 }
                            val draggingType = lessonsToMove?.firstOrNull()?.weekTypeId

                            if (lessons.isEmpty()) {
                                if (isDraggingMode) DropZone(Modifier.fillMaxSize(), "Вставить сюда") { onEmptySlotClick(currentTimeSlot.id, dayId, 3) }
                                else EmptySlotPlaceholder { onEmptySlotClick(currentTimeSlot.id, dayId, 3) }
                            } else {
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (lessonsFull.isNotEmpty()) {
                                        GridLessonCardWebStyle(lessonsFull, showGroupName, Modifier.weight(1f)) { onLessonClick(lessonsFull) }
                                    } else {
                                        if (lessonsNum.isNotEmpty()) {
                                            GridLessonCardWebStyle(lessonsNum, showGroupName, Modifier.weight(1f)) { onLessonClick(lessonsNum) }
                                        } else {
                                            if (isDraggingMode && (draggingType == 1 || draggingType == 0)) DropZone(Modifier.weight(1f).fillMaxWidth(), "Вставить (Ч)") { onEmptySlotClick(currentTimeSlot.id, dayId, 1) }
                                            else EmptySlotMini(Modifier.weight(1f).fillMaxWidth()) { onEmptySlotClick(currentTimeSlot.id, dayId, 1) }
                                        }

                                        if (lessonsDenom.isNotEmpty()) {
                                            GridLessonCardWebStyle(lessonsDenom, showGroupName, Modifier.weight(1f)) { onLessonClick(lessonsDenom) }
                                        } else {
                                            if (isDraggingMode && (draggingType == 2 || draggingType == 0)) DropZone(Modifier.weight(1f).fillMaxWidth(), "Вставить (З)") { onEmptySlotClick(currentTimeSlot.id, dayId, 2) }
                                            else EmptySlotMini(Modifier.weight(1f).fillMaxWidth()) { onEmptySlotClick(currentTimeSlot.id, dayId, 2) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun DropZone(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {
    val primaryColor = MaterialTheme.colorScheme.primary
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp)).background(primaryColor.copy(alpha = 0.1f)).drawBehind {
        val stroke = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f))
        drawRoundRect(color = primaryColor.copy(alpha = 0.5f), style = stroke, cornerRadius = CornerRadius(12.dp.toPx()))
    }.clickable { onClick() }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, null, tint = primaryColor, modifier = Modifier.size(24.dp))
            Text(text = text, color = primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GridLessonCardWebStyle(
    lessons: List<Lesson>,
    showGroupName: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (lessons.isEmpty()) return

    val baseLesson = lessons.first()

    val mergedSubject = lessons.map { it.subjectTitle }.distinct().joinToString(" / ")
    val mergedPersons = if (showGroupName) {
        lessons.map { it.groupName }.distinct().joinToString(", ")
    } else {
        lessons.map { it.teacherFullName }.distinct().joinToString(", ")
    }
    val mergedCabinets = lessons.map {
        val b = it.buildingName?.firstOrNull()?.uppercase()?.let { suffix -> " ($suffix)" } ?: ""
        "${it.cabinetNumber}$b"
    }.distinct().joinToString(", ")

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    val baseColor = when (baseLesson.weekTypeId) { 1 -> Color(0xFFE8F5E9); 2 -> Color(0xFFE3F2FD); else -> Color(0xFFFFF3E0) }
    val accentColor = when (baseLesson.weekTypeId) { 1 -> Color(0xFF2E7D32); 2 -> Color(0xFF1565C0); else -> Color(0xFFEF6C00) }
    val badgeText = when (baseLesson.weekTypeId) { 1 -> "Ч"; 2 -> "З"; else -> "Ц" }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = baseColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth().scale(scale).clickable(interactionSource = interactionSource, indication = null) { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxHeight().width(5.dp).background(accentColor))
                Column(modifier = Modifier.fillMaxSize().padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 2.dp), verticalArrangement = Arrangement.Center) {
                    Text(text = mergedSubject, fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black.copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 14.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.size(9.dp), tint = Color.Gray)
                            Spacer(Modifier.width(3.dp))
                            Text(text = mergedPersons, fontSize = 9.sp, lineHeight = 9.sp, color = Color.Black.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(9.dp), tint = Color.Gray)
                            Spacer(Modifier.width(3.dp))
                            Text(text = mergedCabinets, fontSize = 9.sp, lineHeight = 9.sp, fontWeight = FontWeight.Medium, color = Color.Black.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            Surface(color = accentColor, shape = RoundedCornerShape(bottomStart = 8.dp), modifier = Modifier.align(Alignment.TopEnd)) {
                Text(text = badgeText, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
            }
        }
    }
}

@Composable
fun EmptySlotPlaceholder(onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)).clickable { onClick() })
}

@Composable
fun EmptySlotMini(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)).clickable { onClick() })
}