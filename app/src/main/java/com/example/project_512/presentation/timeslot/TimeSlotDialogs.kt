package com.example.project_512.presentation.timeslot

import android.app.TimePickerDialog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.scale
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeParseException

fun validateSlotNumber(slotNumber: Int): String? {
    return when {
        slotNumber !in 1..20 -> "Номер слота должен быть от 1 до 20"
        else -> null
    }
}

fun validateTime(time: String): String? {
    return try {
        LocalTime.parse(time)
        null
    } catch (e: DateTimeParseException) {
        "Неверный формат времени. Используйте HH:mm"
    }
}

fun validateTimeInterval(startTime: String, endTime: String): String? {
    return try {
        val start = LocalTime.parse(startTime)
        val end = LocalTime.parse(endTime)
        if (end.isBefore(start) || end == start) {
            "Время окончания должно быть позже времени начала"
        } else null
    } catch (e: Exception) {
        "Ошибка проверки временного интервала"
    }
}

@Composable
fun TimeOutlinedButton(label: String, timeValue: String, onTimeSelected: (String) -> Unit) {
    val context = LocalContext.current
    val now = LocalTime.now()

    OutlinedButton(
        onClick = {
            TimePickerDialog(
                context,
                { _, h, m -> onTimeSelected("%02d:%02d".format(h, m)) },
                now.hour,
                now.minute,
                true
            ).show()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.AccessTime, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (timeValue.isEmpty()) "$label..." else "$label: $timeValue")
    }
}

@Composable
fun AddTimeSlotDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String) -> Unit
) {
    var slotNumber by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }

    var slotError by remember { mutableStateOf<String?>(null) }
    var intervalError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text("Добавить временной слот") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = slotNumber,
                    onValueChange = { input ->
                        if (input.isEmpty()) {
                            slotNumber = input
                        } else if (input.all { it.isDigit() } && !input.startsWith("0")) {
                            val number = input.toIntOrNull()
                            if (number != null && number <= 20) {
                                slotNumber = input
                            }
                        }
                    },
                    label = { Text("Номер слота (1-20)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = slotError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(shake.value)
                )
                slotError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(20.dp))

                Text("Время", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                TimeOutlinedButton("Начало", startTime) { startTime = it }
                Spacer(Modifier.height(8.dp))
                TimeOutlinedButton("Окончание", endTime) { endTime = it }

                intervalError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Отмена")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val number = slotNumber.toIntOrNull()
                        slotError = if (number == null) "Введите число" else validateSlotNumber(number)
                        intervalError = if (startTime.isNotEmpty() && endTime.isNotEmpty())
                            validateTimeInterval(startTime, endTime)
                        else "Выберите время начала и окончания"

                        if (slotError == null && intervalError == null) {
                            onConfirm(number!!, startTime, endTime)
                        } else {
                            scope.launch {
                                shake.animateTo(1.05f, tween(60))
                                shake.animateTo(0.95f, tween(60))
                                shake.animateTo(1f, tween(60))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Добавить")
                }
            }
        }
    )
}

@Composable
fun EditTimeSlotDialog(
    currentSlotNumber: Int,
    currentStartTime: String,
    currentEndTime: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    var slotNumber by remember { mutableStateOf(currentSlotNumber.toString()) }
    var startTime by remember { mutableStateOf(currentStartTime) }
    var endTime by remember { mutableStateOf(currentEndTime) }

    var slotError by remember { mutableStateOf<String?>(null) }
    var intervalError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text("Редактировать временной слот") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = slotNumber,
                    onValueChange = { input ->
                        if (input.isEmpty()) {
                            slotNumber = input
                        } else if (input.all { it.isDigit() } && !input.startsWith("0")) {
                            val number = input.toIntOrNull()
                            if (number != null && number <= 20) {
                                slotNumber = input
                            }
                        }
                    },
                    label = { Text("Номер слота (1-20)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = slotError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(shake.value)
                )
                slotError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(20.dp))

                Text("Время", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                TimeOutlinedButton("Начало", startTime) { startTime = it }
                Spacer(Modifier.height(8.dp))
                TimeOutlinedButton("Окончание", endTime) { endTime = it }

                intervalError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Отмена")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val number = slotNumber.toIntOrNull()
                        slotError = if (number == null) "Введите число" else validateSlotNumber(number)
                        intervalError = validateTimeInterval(startTime, endTime)

                        if (slotError == null && intervalError == null) {
                            onConfirm(number!!, startTime, endTime)
                        } else {
                            scope.launch {
                                shake.animateTo(1.05f, tween(60))
                                shake.animateTo(0.95f, tween(60))
                                shake.animateTo(1f, tween(60))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Сохранить")
                }
            }
        }
    )
}

@Composable
fun DeleteTimeSlotDialog(
    slotNumber: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text("Удалить временной слот") },
        text = { Text("Вы действительно хотите удалить временной слот №$slotNumber?") },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = onConfirm
            ) {
                Text("Удалить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}