package com.example.project_512.presentation.group

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

fun validateGroupName(name: String): String? {
    return when {
        name.isBlank() -> "Название группы обязательно"
        name.length < 8 -> "Неполное название"
        !Regex("^[1-9]\\d?-[А-Я]{3}-[1-4]$").matches(name) ->
            "Неверный формат"
        else -> null
    }
}

fun formatGroupInput(input: String): String {
    val raw = input.replace("-", "").uppercase()
    val sb = StringBuilder()
    var validCharCount = 0

    for (char in raw) {
        if (validCharCount >= 6) break

        val isValid = when (validCharCount) {
            0, 1 -> char.isDigit()
            2, 3, 4 -> char in 'А'..'Я'
            5 -> char.isDigit() && char in '1'..'4'
            else -> false
        }

        if (isValid) {
            if (validCharCount == 2) sb.append("-")
            if (validCharCount == 5) sb.append("-")
            sb.append(char)
            validCharCount++
        }
    }
    return sb.toString()
}

fun getGroupHint(input: String): String {
    val rawLength = input.replace("-", "").length
    return when (rawLength) {
        0 -> "Введите год поступления (2 цифры)"
        1 -> "Введите вторую цифру года"
        2 -> "Введите код специальности (3 буквы)"
        3 -> "Ещё 2 буквы специальности"
        4 -> "Последняя буква специальности"
        5 -> "Введите номер подгруппы (1-4)"
        6 -> "Группа сформирована!"
        else -> "Начинайте ввод..."
    }
}

@Composable
fun GroupInputDialog(
    title: String,
    initialValue: String = "",
    confirmButtonText: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(formatGroupInput(initialValue)) }
    var error by remember { mutableStateOf<String?>(null) }

    val currentHint = getGroupHint(text)
    val isCompleted = text.replace("-", "").length == 6

    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    val hintColor by animateColorAsState(
        targetValue = if (error != null) MaterialTheme.colorScheme.error
        else if (isCompleted) Color(0xFF4CAF50)
        else MaterialTheme.colorScheme.primary,
        label = "hintColor"
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 400.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { newValue ->
                    val formatted = formatGroupInput(newValue)
                    if (text != formatted) {
                        text = formatted
                        error = null
                    }
                },
                label = { Text("Название группы") },
                placeholder = { Text("22-ПРО-2") },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(shake.value),
                isError = error != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Text
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                supportingText = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = error ?: currentHint,
                            color = hintColor,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if(isCompleted) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                },
                trailingIcon = {
                    if (error != null) {
                        Icon(Icons.Outlined.Info, "Error", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Отмена", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        val validationError = validateGroupName(text)
                        if (validationError != null) {
                            error = validationError
                            scope.launch {
                                shake.animateTo(1.1f, animationSpec = tween(50))
                                shake.animateTo(0.9f, animationSpec = tween(50))
                                shake.animateTo(1f, animationSpec = tween(50))
                            }
                        } else {
                            onConfirm(text)
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = iconColor)
                ) {
                    Text(confirmButtonText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AddGroupDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    GroupInputDialog(
        title = "Новая группа",
        confirmButtonText = "Создать",
        icon = Icons.Outlined.AddCircleOutline,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditGroupDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    GroupInputDialog(
        title = "Изменить группу",
        initialValue = currentName,
        confirmButtonText = "Сохранить",
        icon = Icons.Outlined.Edit,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun DeleteGroupDialog(
    name: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Удалить группу?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Вы собираетесь удалить группу \"$name\". Это действие нельзя будет отменить.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = null
                ) {
                    Text("Отмена", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Удалить", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}