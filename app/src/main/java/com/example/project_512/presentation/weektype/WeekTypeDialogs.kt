// presentation/weektype/WeekTypeDialogs.kt
package com.example.project_512.presentation.weektype

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.scale

// Валидация названия типа недели
fun validateWeekTypeName(name: String): String? {
    return when {
        name.isBlank() -> "Название типа недели обязательно"
        name.length > 20 -> "Название не должно превышать 20 символов"
        else -> null
    }
}

// Диалог добавления
@Composable
fun AddWeekTypeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить тип недели") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = validateWeekTypeName(it)
                    },
                    label = { Text("Название типа недели") },
                    placeholder = { Text("Четная") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(shake.value),
                    isError = error != null
                )
                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = validateWeekTypeName(name)
                    if (validationError != null) {
                        error = validationError
                        scope.launch {
                            shake.animateTo(1.05f, animationSpec = tween(60))
                            shake.animateTo(0.95f, animationSpec = tween(60))
                            shake.animateTo(1f, animationSpec = tween(60))
                        }
                    } else {
                        onConfirm(name)
                    }
                },
                colors = if (error == null)
                    ButtonDefaults.buttonColors()
                else
                    ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.7f))
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

// Диалог редактирования
@Composable
fun EditWeekTypeDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить тип недели") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = validateWeekTypeName(it)
                    },
                    label = { Text("Новое название") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(shake.value),
                    isError = error != null
                )
                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = validateWeekTypeName(name)
                    if (validationError != null) {
                        error = validationError
                        scope.launch {
                            shake.animateTo(1.05f, animationSpec = tween(60))
                            shake.animateTo(0.95f, animationSpec = tween(60))
                            shake.animateTo(1f, animationSpec = tween(60))
                        }
                    } else {
                        onConfirm(name)
                    }
                },
                colors = if (error == null)
                    ButtonDefaults.buttonColors()
                else
                    ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.7f))
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

// Диалог удаления
@Composable
fun DeleteWeekTypeDialog(
    name: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить тип недели") },
        text = { Text("Вы действительно хотите удалить тип недели \"$name\"?") },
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