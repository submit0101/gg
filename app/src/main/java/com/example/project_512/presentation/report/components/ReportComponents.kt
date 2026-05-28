package com.example.project_512.presentation.report.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.model.ScheduleReportModel

@Composable
fun UsageStatCard(
    title: String,
    subtitle: String? = null,
    current: Int,
    max: Int,
    percentage: Double,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { (percentage / 100).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (percentage > 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${"%.1f".format(percentage)}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (percentage > 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "$current из $max пар",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun CabinetItemCard(cabinet: Cabinet) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "№ ${cabinet.number}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    if (cabinet.capacity != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.People, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(4.dp))
                                Text("${cabinet.capacity}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = cabinet.buildingName ?: "Главный корпус",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!cabinet.equipment.isNullOrEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = cabinet.equipment,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Surface(
                color = Color(0xFFE8F5E9),
                contentColor = Color(0xFF2E7D32),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Свободно",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun ScheduleTable(schedule: List<ScheduleReportModel>) {
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val headerBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    val cellBg = MaterialTheme.colorScheme.surface

    val uniqueTimeSlots = schedule.distinctBy { it.timeSlotId }.sortedBy { it.timeSlotId }
    val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
    val scheduleMap = schedule.associateBy { "${it.timeSlotId}-${it.dayOfWeekId}" }

    val busyCount = schedule.count { it.isBusy }
    val totalCells = uniqueTimeSlots.size * 6
    val busyPercent = if (totalCells > 0) (busyCount.toDouble() / totalCells * 100) else 0.0

    Card(
        colors = CardDefaults.cardColors(containerColor = cellBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Column {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Column {
                    Row(modifier = Modifier.height(48.dp)) {
                        TableCell("Время", 90.dp, headerBg, borderColor, true)
                        dayNames.forEach { day -> TableCell(day, 60.dp, headerBg, borderColor, true) }
                    }
                    uniqueTimeSlots.forEach { timeSlot ->
                        Row(modifier = Modifier.height(56.dp)) {
                            TableCell(timeSlot.timeSlotDisplay ?: "${timeSlot.timeSlotId}", 90.dp, headerBg.copy(alpha = 0.1f), borderColor, true)
                            (1..6).forEach { dayId ->
                                val item = scheduleMap["${timeSlot.timeSlotId}-$dayId"]
                                val isBusy = item?.isBusy ?: false
                                Box(
                                    modifier = Modifier
                                        .width(60.dp)
                                        .fillMaxHeight()
                                        .border(0.5.dp, borderColor)
                                        .background(if (isBusy) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isBusy) Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    else Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Всего занято: $busyCount", style = MaterialTheme.typography.labelMedium)
                    Text("Нагрузка: ${"%.1f".format(busyPercent)}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    bg: Color,
    borderColor: Color,
    isHeader: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(bg)
            .border(0.5.dp, borderColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = if (isHeader) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(4.dp)
        )
    }
}