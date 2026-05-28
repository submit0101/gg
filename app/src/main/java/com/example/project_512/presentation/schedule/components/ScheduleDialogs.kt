package com.example.project_512.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.domain.model.*
import com.example.project_512.presentation.schedule.components.ClickableMenuField
import com.example.project_512.presentation.schedule.components.SearchablePickerDialog
import com.example.project_512.presentation.schedule.dialogs.DeleteLessonConfirmationDialog
import com.example.project_512.presentation.schedule.dialogs.LessonModal

@Composable
fun ScheduleDialogHandler(
    viewModel: ScheduleViewModel,
    groups: List<Group>,
    subjects: List<Subject>,
    teachers: List<Teacher>,
    cabinets: List<Cabinet>,
    availableCabinets: List<Cabinet>,
    timeSlots: List<TimeSlot>,
    weekTypes: List<WeekType>,
    currentEntityId: Int,
    isTeacherMode: Boolean,
    editingLesson: Lesson?,
    onCloseEdit: () -> Unit,
    onMoveLesson: (Lesson) -> Unit,
    isCreatingFull: Boolean,
    onCloseCreateFull: () -> Unit,
    deleteDialogData: Pair<Int, Int>?,
    onCloseDelete: () -> Unit,
) {
    val modalError by viewModel.modalError.collectAsState()

    editingLesson?.let { lesson ->
        LessonModal(
            lesson = lesson,
            groups = groups,
            subjects = subjects, teachers = teachers, cabinets = cabinets,
            timeSlots = timeSlots, weekTypes = weekTypes,
            currentEntityId = currentEntityId,
            isTeacherMode = isTeacherMode,
            onClose = onCloseEdit,
            onMoveClick = { onMoveLesson(it) },
            onSaveEdit = { dto ->
                val reloadId = if (isTeacherMode) 0 else currentEntityId
                viewModel.updateLesson(dto, reloadId) {
                    if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                    onCloseEdit()
                }
            },
            onSaveCreate = { _, _, _, _, _, _, _ -> },
            onDeleteClick = { id ->
                val reloadId = if (isTeacherMode) 0 else currentEntityId
                viewModel.deleteLesson(id, reloadId) {
                    if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                    onCloseEdit()
                }
            }
        )
    }

    if (isCreatingFull) {
        val ready = groups.isNotEmpty() && subjects.isNotEmpty() && teachers.isNotEmpty()
        if (!ready) {
            AlertDialog(
                onDismissRequest = onCloseCreateFull,
                properties = DialogProperties(dismissOnClickOutside = false),
                title = { Text("Загрузка...") },
                text = { Text("Данные загружаются, подождите.") },
                confirmButton = { Button(onClick = onCloseCreateFull) { Text("OK") } }
            )
        } else {
            LessonModal(
                lesson = null,
                groups = groups,
                subjects = subjects, teachers = teachers, cabinets = cabinets,
                timeSlots = timeSlots, weekTypes = weekTypes,
                currentEntityId = currentEntityId,
                isTeacherMode = isTeacherMode,
                onClose = onCloseCreateFull,
                onMoveClick = {},
                onSaveEdit = {},
                onSaveCreate = { c, t, s, ts, w, d, g ->
                    val dto = CreateLessonDto(c, t, g, s, ts, w, d)
                    val reloadId = if (isTeacherMode) 0 else currentEntityId
                    viewModel.createLesson(dto, reloadId) {
                        if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                        onCloseCreateFull()
                    }
                },
                onDeleteClick = {}
            )
        }
    }

    deleteDialogData?.let { (lessonId, groupId) ->
        DeleteLessonConfirmationDialog(
            onDismiss = onCloseDelete,
            onConfirmDelete = {
                val reloadId = if (isTeacherMode) 0 else groupId
                viewModel.deleteLesson(lessonId, reloadId) {
                    if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                    onCloseDelete()
                }
            }
        )
    }

    val conflictMessage by viewModel.conflictDialogState.collectAsState()
    conflictMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissConflictDialog() },
            properties = DialogProperties(dismissOnClickOutside = false),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text("Ошибка переноса")
                }
            },
            text = { Text(msg, fontSize = 16.sp) },
            confirmButton = { Button(onClick = { viewModel.dismissConflictDialog() }) { Text("Понятно") } }
        )
    }

    val quickState by viewModel.quickCreateState.collectAsState()
    quickState?.let { state ->
        QuickLessonCreationDialog(
            dayId = state.dayId,
            timeId = state.timeId,
            weekTypeId = state.weekTypeId,
            weekTypes = weekTypes,
            availableCabinets = availableCabinets,
            subjects = subjects,
            teachers = teachers,
            groups = groups,
            isTeacherMode = isTeacherMode,
            timeSlots = timeSlots,
            error = modalError,
            onDismiss = { viewModel.dismissQuickCreate() },
            onWeekTypeChange = { newType -> viewModel.updateQuickCreateWeekType(newType) },
            onConfirmWhole = { cabinetId, teacherId, subjectId, groupId ->
                val finalGroupId = if (isTeacherMode) groupId else currentEntityId
                val finalTeacherId = if (isTeacherMode) currentEntityId else teacherId

                val dto = CreateLessonDto(
                    CabinetId = cabinetId,
                    TeacherId = finalTeacherId,
                    SubjectId = subjectId,
                    GroupId = finalGroupId,
                    TimeSlotId = state.timeId,
                    DayOfWeekId = state.dayId,
                    WeekTypeId = state.weekTypeId,
                    subgroup = null
                )

                val reloadId = if (isTeacherMode) 0 else currentEntityId
                viewModel.createLesson(dto, reloadId) {
                    if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                    viewModel.dismissQuickCreate()
                }
            },
            onConfirmSplit = { cab1, teach1, sub1, cab2, teach2, sub2, groupId ->
                val finalGroupId = if (isTeacherMode) groupId else currentEntityId
                val finalTeacherId1 = if (isTeacherMode) currentEntityId else teach1
                val finalTeacherId2 = if (isTeacherMode) currentEntityId else teach2

                val dto1 = CreateLessonDto(
                    CabinetId = cab1, TeacherId = finalTeacherId1, SubjectId = sub1,
                    GroupId = finalGroupId, TimeSlotId = state.timeId, DayOfWeekId = state.dayId, WeekTypeId = state.weekTypeId,
                    subgroup = 1
                )

                val dto2 = CreateLessonDto(
                    CabinetId = cab2, TeacherId = finalTeacherId2, SubjectId = sub2,
                    GroupId = finalGroupId, TimeSlotId = state.timeId, DayOfWeekId = state.dayId, WeekTypeId = state.weekTypeId,
                    subgroup = 2
                )

                val reloadId = if (isTeacherMode) 0 else currentEntityId
                viewModel.createLesson(dto1, reloadId) {
                    viewModel.createLesson(dto2, reloadId) {
                        if (isTeacherMode) viewModel.loadTeacherSchedule(currentEntityId)
                        viewModel.dismissQuickCreate()
                    }
                }
            }
        )
    }
}
@Composable
fun QuickLessonCreationDialog(
    dayId: Int,
    timeId: Int,
    weekTypeId: Int,
    weekTypes: List<WeekType>,
    availableCabinets: List<Cabinet>,
    subjects: List<Subject>,
    teachers: List<Teacher>,
    groups: List<Group>,
    isTeacherMode: Boolean,
    timeSlots: List<TimeSlot>,
    error: String?,
    onDismiss: () -> Unit,
    onWeekTypeChange: (Int) -> Unit,
    onConfirmWhole: (cabinetId: Int, teacherId: Int, subjectId: Int, groupId: Int) -> Unit,
    onConfirmSplit: (cab1: Int, teach1: Int, sub1: Int, cab2: Int, teach2: Int, sub2: Int, groupId: Int) -> Unit
) {
    var isSplitMode by remember { mutableStateOf(false) }


    var sSubject by remember { mutableStateOf(0) }

    var sTeacher1 by remember { mutableStateOf(0) }
    var sCabinet1 by remember { mutableStateOf(0) }

    var sTeacher2 by remember { mutableStateOf(0) }
    var sCabinet2 by remember { mutableStateOf(0) }

    var sGroup by remember { mutableStateOf(0) }
    var activePicker by remember { mutableStateOf("") }

    val timeSlot = timeSlots.find { it.id == timeId }
    val timeText = timeSlot?.let { "${it.startTime} - ${it.endTime}" } ?: "Время..."
    val dayName = when(dayId) {
        1 -> "Понедельник"; 2 -> "Вторник"; 3 -> "Среда"; 4 -> "Четверг"; 5 -> "Пятница"; 6 -> "Суббота"; else -> "День $dayId"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false),
        title = {
            Column {
                Text("Создание: $dayName", fontWeight = FontWeight.Bold)
                Text(text = timeText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Разделить на подгруппы?", fontWeight = FontWeight.Bold)
                    Switch(checked = isSplitMode, onCheckedChange = { isSplitMode = it })
                }

                ClickableMenuField(
                    value = weekTypes.find { it.id == weekTypeId }?.name ?: "Тип недели",
                    label = "Тип недели",
                    onClick = { activePicker = "W" }
                )

                if (isTeacherMode) {
                    ClickableMenuField(
                        value = groups.find { it.id == sGroup }?.name ?: "Выберите группу",
                        label = "Группа",
                        onClick = { activePicker = "G" }
                    )
                }

                if (!isSplitMode) {
                    ClickableMenuField(
                        value = subjects.find { it.id == sSubject }?.title ?: "Выберите предмет",
                        label = "Предмет",
                        onClick = { activePicker = "S" }
                    )

                    if (!isTeacherMode) {
                        ClickableMenuField(
                            value = teachers.find { it.id == sTeacher1 }?.fullName ?: "Выберите преподавателя",
                            label = "Преподаватель",
                            onClick = { activePicker = "T1" }
                        )
                    }

                    val cabinetName = availableCabinets.find { it.id == sCabinet1 }?.let {
                        val suffix = it.buildingName?.firstOrNull()?.uppercase()?.let { b -> " ($b)" } ?: ""
                        "№${it.number}$suffix"
                    } ?: "Выберите кабинет"

                    ClickableMenuField(
                        value = cabinetName,
                        label = "Кабинет",
                        onClick = { if (availableCabinets.isNotEmpty()) activePicker = "C1" }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val wGroup = 0.1f
                        val wSubj = if (isTeacherMode) 0.6f else 0.35f
                        val wTeach = if (isTeacherMode) 0f else 0.35f
                        val wCab = if (isTeacherMode) 0.3f else 0.2f

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("П/Г", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wGroup), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text("Предмет", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wSubj), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            if (!isTeacherMode) {
                                Text("Препод.", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wTeach), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                            Text("Каб.", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wCab), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }

                        HorizontalDivider(thickness = 0.5.dp)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("1", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wGroup), textAlign = androidx.compose.ui.text.style.TextAlign.Center)

                            CompactSelector(
                                text = subjects.find { it.id == sSubject }?.title ?: "Предмет...",
                                modifier = Modifier.weight(wSubj)
                            ) { activePicker = "S" }

                            if (!isTeacherMode) {
                                CompactSelector(
                                    text = teachers.find { it.id == sTeacher1 }?.fullName?.split(" ")?.firstOrNull() ?: "Препод...",
                                    modifier = Modifier.weight(wTeach)
                                ) { activePicker = "T1" }
                            }

                            CompactSelector(
                                text = availableCabinets.find { it.id == sCabinet1 }?.number ?: "Каб...",
                                modifier = Modifier.weight(wCab)
                            ) { if (availableCabinets.isNotEmpty()) activePicker = "C1" }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("2", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(wGroup), textAlign = androidx.compose.ui.text.style.TextAlign.Center)

                            CompactSelector(
                                text = subjects.find { it.id == sSubject }?.title ?: "Предмет...",
                                modifier = Modifier.weight(wSubj)
                            ) { activePicker = "S" }

                            if (!isTeacherMode) {
                                CompactSelector(
                                    text = teachers.find { it.id == sTeacher2 }?.fullName?.split(" ")?.firstOrNull() ?: "Препод...",
                                    modifier = Modifier.weight(wTeach)
                                ) { activePicker = "T2" }
                            }

                            CompactSelector(
                                text = availableCabinets.find { it.id == sCabinet2 }?.number ?: "Каб...",
                                modifier = Modifier.weight(wCab)
                            ) { if (availableCabinets.isNotEmpty()) activePicker = "C2" }
                        }
                    }
                }

                if (availableCabinets.isEmpty()) {
                    Text(text = "Нет свободных кабинетов!", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                if (error != null) {
                    Text(text = error, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            val isFormValid = if (!isSplitMode) {
                if (isTeacherMode) sSubject != 0 && sGroup != 0 && sCabinet1 != 0
                else sSubject != 0 && sTeacher1 != 0 && sCabinet1 != 0
            } else {
                val valid1 = if (isTeacherMode) sSubject != 0 && sGroup != 0 && sCabinet1 != 0 else sSubject != 0 && sTeacher1 != 0 && sCabinet1 != 0
                val valid2 = if (isTeacherMode) sSubject != 0 && sGroup != 0 && sCabinet2 != 0 else sSubject != 0 && sTeacher2 != 0 && sCabinet2 != 0
                valid1 && valid2
            }

            Button(
                onClick = {
                    if (isSplitMode) onConfirmSplit(sCabinet1, sTeacher1, sSubject, sCabinet2, sTeacher2, sSubject, sGroup)
                    else onConfirmWhole(sCabinet1, sTeacher1, sSubject, sGroup)
                },
                enabled = isFormValid
            ) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )

    if (activePicker == "W") SearchablePickerDialog("Тип недели", weekTypes.map { it.id to it.name }, weekTypeId, { activePicker = "" }) { onWeekTypeChange(it); activePicker = "" }
    if (activePicker == "G") SearchablePickerDialog("Группа", groups.map { it.id to it.name }, sGroup, { activePicker = "" }) { sGroup = it; activePicker = "" }
    if (activePicker == "S") SearchablePickerDialog("Предмет", subjects.map { it.id to it.title }, sSubject, { activePicker = "" }) { sSubject = it; activePicker = "" }
    if (activePicker == "T1") SearchablePickerDialog("Преподаватель 1", teachers.map { it.id to it.fullName }, sTeacher1, { activePicker = "" }) { sTeacher1 = it; activePicker = "" }
    if (activePicker == "T2") SearchablePickerDialog("Преподаватель 2", teachers.map { it.id to it.fullName }, sTeacher2, { activePicker = "" }) { sTeacher2 = it; activePicker = "" }
    if (activePicker == "C1" || activePicker == "C2") {
        val selectedId = if (activePicker == "C1") sCabinet1 else sCabinet2
        SearchablePickerDialog("Кабинет", availableCabinets.map { val s = it.buildingName?.firstOrNull()?.uppercase()?.let { b -> " ($b)" } ?: ""; it.id to "№${it.number}$s" }, selectedId, { activePicker = "" }) {
            if (activePicker == "C1") sCabinet1 = it else sCabinet2 = it; activePicker = ""
        }
    }
}

@Composable
fun CompactSelector(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (text.contains("...")) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubgroupSelectionSheet(
    lessons: List<Lesson>,
    onDismiss: () -> Unit,
    onLessonSelected: (Lesson) -> Unit,
    onMoveBoth: (List<Lesson>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Выберите действие",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )


            Text(
                text = "Редактировать отдельно:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            lessons.forEach { lesson ->
                val subgroupName = if (lesson.subgroup != null && lesson.subgroup > 0) {
                    "${lesson.subgroup}-я подгруппа"
                } else {
                    "Общая группа"
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onLessonSelected(lesson) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lesson.subgroup?.toString() ?: "*",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = subgroupName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                text = "${lesson.subjectTitle} • ${lesson.teacherFullName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onMoveBoth(lessons) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.OpenWith,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text("Переместить всю пару целиком", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}