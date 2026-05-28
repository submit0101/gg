package com.example.project_512.presentation.schedule.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.model.*
import com.example.project_512.presentation.schedule.components.ClickableMenuField
import com.example.project_512.presentation.schedule.components.SearchablePickerDialog

@Composable
fun LessonModal(
    lesson: Lesson?,
    groups: List<Group>,
    subjects: List<Subject>,
    teachers: List<Teacher>,
    cabinets: List<Cabinet>,
    timeSlots: List<TimeSlot>,
    weekTypes: List<WeekType>,
    onClose: () -> Unit,
    onMoveClick: (Lesson) -> Unit,
    onSaveEdit: (UpdateLessonDto) -> Unit,
    onSaveCreate: (CabinetId: Int, TeacherId: Int, SubjectId: Int, TimeSlotId: Int, WeekTypeId: Int, DayOfWeekId: Int, GroupId: Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    currentEntityId: Int,
    isTeacherMode: Boolean
) {
    val isEditing = lesson != null

    var selectedSubject by remember { mutableStateOf(lesson?.subjectId ?: subjects.firstOrNull()?.id ?: 0) }
    var selectedTeacher by remember { mutableStateOf(lesson?.teacherId ?: if (isTeacherMode) currentEntityId else 0) }
    var selectedGroup by remember { mutableStateOf(lesson?.groupId ?: if (!isTeacherMode) currentEntityId else 0) }
    var selectedCabinet by remember { mutableStateOf(lesson?.cabinetId ?: cabinets.firstOrNull()?.id ?: 0) }
    var selectedTimeSlot by remember { mutableStateOf(lesson?.timeSlotId ?: timeSlots.firstOrNull()?.id ?: 0) }
    var selectedWeekType by remember { mutableStateOf(lesson?.weekTypeId ?: weekTypes.firstOrNull()?.id ?: 0) }
    var selectedDay by remember { mutableStateOf(lesson?.dayOfWeekId ?: 1) }

    var showSubjectDialog by remember { mutableStateOf(false) }
    var showTeacherDialog by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }
    var showCabinetDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showWeekDialog by remember { mutableStateOf(false) }
    var showDayDialog by remember { mutableStateOf(false) }

    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val daysOfWeek = listOf(1 to "Понедельник", 2 to "Вторник", 3 to "Среда", 4 to "Четверг", 5 to "Пятница", 6 to "Суббота")

    val isValidSelection = selectedSubject != 0 && selectedCabinet != 0 && selectedTimeSlot != 0 && selectedWeekType != 0 && selectedDay != 0 &&
            (if (isTeacherMode) selectedGroup != 0 else selectedTeacher != 0)

    AlertDialog(
        onDismissRequest = { onClose() },
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text(if (isEditing) "Редактирование пары" else "Добавление новой пары") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClickableMenuField(
                    value = subjects.find { it.id == selectedSubject }?.title ?: "Выберите предмет",
                    label = "Предмет",
                    onClick = { showSubjectDialog = true }
                )

                if (isTeacherMode) {
                    ClickableMenuField(
                        value = groups.find { it.id == selectedGroup }?.name ?: "Выберите группу",
                        label = "Группа",
                        onClick = { showGroupDialog = true }
                    )
                } else {
                    ClickableMenuField(
                        value = teachers.find { it.id == selectedTeacher }?.fullName ?: "Выберите преподавателя",
                        label = "Преподаватель",
                        onClick = { showTeacherDialog = true }
                    )
                }

                ClickableMenuField(
                    value = cabinets.find { it.id == selectedCabinet }?.number ?: "Выберите кабинет",
                    label = "Кабинет",
                    onClick = { showCabinetDialog = true }
                )
                ClickableMenuField(
                    value = timeSlots.find { it.id == selectedTimeSlot }?.let { "${it.startTime} - ${it.endTime}" } ?: "Выберите время",
                    label = "Время",
                    onClick = { showTimeDialog = true }
                )
                ClickableMenuField(
                    value = weekTypes.find { it.id == selectedWeekType }?.name ?: "Выберите тип недели",
                    label = "Тип недели",
                    onClick = { showWeekDialog = true }
                )
                ClickableMenuField(
                    value = daysOfWeek.find { it.first == selectedDay }?.second ?: "Выберите день",
                    label = "День недели",
                    onClick = { showDayDialog = true }
                )

                if (isEditing) {
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDeleteConfirmation = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Удалить", fontSize = 13.sp)
                        }
                        Button(
                            onClick = {
                                onMoveClick(lesson!!)
                                onClose()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Переместить", fontSize = 13.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = { onClose() }, modifier = Modifier.weight(1f)) {
                    Text("Отмена")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val finalTeacherId = if (isTeacherMode) currentEntityId else selectedTeacher
                        val finalGroupId = if (isTeacherMode) selectedGroup else currentEntityId

                        if (isEditing) {
                            val dto = UpdateLessonDto(
                                Id = lesson!!.id,
                                CabinetId = selectedCabinet,
                                TeacherId = finalTeacherId,
                                GroupId = finalGroupId,
                                SubjectId = selectedSubject,
                                TimeSlotId = selectedTimeSlot,
                                WeekTypeId = selectedWeekType,
                                DayOfWeekId = selectedDay
                            )
                            onSaveEdit(dto)
                        } else {
                            onSaveCreate(selectedCabinet, finalTeacherId, selectedSubject, selectedTimeSlot, selectedWeekType, selectedDay, finalGroupId)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = isValidSelection
                ) {
                    Text(if (isEditing) "Сохранить" else "Добавить")
                }
            }
        }
    )

    if (showDeleteConfirmation && isEditing) {
        DeleteLessonConfirmationDialog(
            onDismiss = { showDeleteConfirmation = false },
            onConfirmDelete = {
                onDeleteClick(lesson!!.id)
                showDeleteConfirmation = false
            }
        )
    }

    if (showSubjectDialog) {
        SearchablePickerDialog(
            title = "Выберите предмет",
            items = subjects.map { it.id to it.title },
            selectedId = selectedSubject,
            onDismiss = { showSubjectDialog = false },
            onSelect = { selectedSubject = it; showSubjectDialog = false }
        )
    }
    if (showTeacherDialog && !isTeacherMode) {
        SearchablePickerDialog(
            title = "Выберите преподавателя",
            items = teachers.map { it.id to it.fullName },
            selectedId = selectedTeacher,
            onDismiss = { showTeacherDialog = false },
            onSelect = { selectedTeacher = it; showTeacherDialog = false }
        )
    }
    if (showGroupDialog && isTeacherMode) {
        SearchablePickerDialog(
            title = "Выберите группу",
            items = groups.map { it.id to it.name },
            selectedId = selectedGroup,
            onDismiss = { showGroupDialog = false },
            onSelect = { selectedGroup = it; showGroupDialog = false }
        )
    }
    if (showCabinetDialog) {
        SearchablePickerDialog(
            title = "Выберите кабинет",
            items = cabinets.map { it.id to it.number },
            selectedId = selectedCabinet,
            onDismiss = { showCabinetDialog = false },
            onSelect = { selectedCabinet = it; showCabinetDialog = false }
        )
    }
    if (showTimeDialog) {
        SearchablePickerDialog(
            title = "Выберите время",
            items = timeSlots.map { it.id to "${it.startTime} - ${it.endTime}" },
            selectedId = selectedTimeSlot,
            onDismiss = { showTimeDialog = false },
            onSelect = { selectedTimeSlot = it; showTimeDialog = false }
        )
    }
    if (showWeekDialog) {
        SearchablePickerDialog(
            title = "Выберите тип недели",
            items = weekTypes.map { it.id to it.name },
            selectedId = selectedWeekType,
            onDismiss = { showWeekDialog = false },
            onSelect = { selectedWeekType = it; showWeekDialog = false }
        )
    }
    if (showDayDialog) {
        SearchablePickerDialog(
            title = "Выберите день недели",
            items = daysOfWeek,
            selectedId = selectedDay,
            onDismiss = { showDayDialog = false },
            onSelect = { selectedDay = it; showDayDialog = false }
        )
    }
}

@Composable
fun DeleteLessonConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text("Подтверждение удаления") },
        text = { Text("Вы уверены, что хотите удалить эту пару из расписания?") },
        confirmButton = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Отмена")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Удалить")
                }
            }
        }
    )
}