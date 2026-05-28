package com.example.project_512.presentation.schedule.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Group
import com.example.project_512.domain.model.Subject
import com.example.project_512.domain.model.Teacher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleFiltersModern(
    groups: List<Group>? = null,
    selectedGroupFilter: Int,
    onGroupFilterChange: (Int) -> Unit,

    teachers: List<Teacher>? = null,
    selectedTeacherFilterId: Int,
    onTeacherFilterChange: (Int) -> Unit,

    selectedWeekFilter: Int,
    onWeekFilterChange: (Int) -> Unit,

    subjects: List<Subject>,
    selectedSubjectFilterId: Int,
    onSubjectFilterChange: (Int) -> Unit,

    onResetFilters: () -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        item {
            FilterChip(
                selected = false,
                onClick = onResetFilters,
                label = { Text("Сброс") },
                leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f))
            )
        }

        item {
            val weekLabel = when(selectedWeekFilter) {
                1 -> "Числитель"
                2 -> "Знаменатель"
                3 -> "Еженедельно"
                else -> "Тип недели"
            }
            val isSelected = selectedWeekFilter != 0

            FilterChip(
                selected = isSelected,
                onClick = {
                    val next = if (selectedWeekFilter >= 3) 0 else selectedWeekFilter + 1
                    onWeekFilterChange(next)
                },
                label = { Text(weekLabel) },
                leadingIcon = if (isSelected) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) } } else null
            )
        }

        if (groups != null) {
            item {
                var showDialog by remember { mutableStateOf(false) }
                val selectedName = groups.find { it.id == selectedGroupFilter }?.name ?: "Группа"

                FilterChip(
                    selected = selectedGroupFilter != 0,
                    onClick = { showDialog = true },
                    label = { Text(selectedName) },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                )

                if (showDialog) {
                    SearchablePickerDialog(
                        title = "Выберите группу",
                        items = listOf(0 to "Все") + groups.map { it.id to it.name },
                        selectedId = selectedGroupFilter,
                        onDismiss = { showDialog = false },
                        onSelect = {
                            onGroupFilterChange(it)
                            showDialog = false
                        }
                    )
                }
            }
        }

        if (teachers != null) {
            item {
                var showDialog by remember { mutableStateOf(false) }
                val selectedName = teachers.find { it.id == selectedTeacherFilterId }?.fullName?.split(" ")?.getOrNull(0) ?: "Преподаватель"

                FilterChip(
                    selected = selectedTeacherFilterId != 0,
                    onClick = { showDialog = true },
                    label = { Text(selectedName) },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                )

                if (showDialog) {
                    SearchablePickerDialog(
                        title = "Выберите преподавателя",
                        items = listOf(0 to "Все") + teachers.map { it.id to it.fullName },
                        selectedId = selectedTeacherFilterId,
                        onDismiss = { showDialog = false },
                        onSelect = {
                            onTeacherFilterChange(it)
                            showDialog = false
                        }
                    )
                }
            }
        }

        item {
            var showDialog by remember { mutableStateOf(false) }
            val selectedName = subjects.find { it.id == selectedSubjectFilterId }?.title?.take(15)?.let { "$it..." } ?: "Предмет"

            FilterChip(
                selected = selectedSubjectFilterId != 0,
                onClick = { showDialog = true },
                label = { Text(selectedName) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
            )

            if (showDialog) {
                SearchablePickerDialog(
                    title = "Выберите предмет",
                    items = listOf(0 to "Все") + subjects.map { it.id to it.title },
                    selectedId = selectedSubjectFilterId,
                    onDismiss = { showDialog = false },
                    onSelect = {
                        onSubjectFilterChange(it)
                        showDialog = false
                    }
                )
            }
        }
    }
}