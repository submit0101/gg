package com.example.project_512.presentation.teacher

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.project_512.domain.model.Teacher
import kotlinx.coroutines.launch

fun validateName(value: String): String? {
    val regex = Regex("^[a-zA-Zа-яА-ЯёЁ\\s]+$")
    return when {
        value.isBlank() -> "Обязательное поле (только буквы)"
        value.length > 50 -> "Максимум 50 символов"
        !value.matches(regex) -> "Обязательное поле (только буквы)"
        else -> null
    }
}

fun validateMiddleName(value: String): String? {
    val regex = Regex("^[a-zA-Zа-яА-ЯёЁ\\s]*$")
    return when {
        value.length > 50 -> "Максимум 50 символов"
        value.isNotEmpty() && !value.matches(regex) -> "Только буквы"
        else -> null
    }
}

@Composable
fun TeacherInputDialog(
    title: String,
    initialFirstName: String = "",
    initialMiddleName: String = "",
    initialLastName: String = "",
    confirmButtonText: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onConfirm: (String, String?, String) -> Unit
) {
    var firstName by remember { mutableStateOf(initialFirstName) }
    var middleName by remember { mutableStateOf(initialMiddleName) }
    var lastName by remember { mutableStateOf(initialLastName) }

    var firstNameError by remember { mutableStateOf<String?>(null) }
    var middleNameError by remember { mutableStateOf<String?>(null) }
    var lastNameError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    val nameInputRegex = remember { Regex("^[a-zA-Zа-яА-ЯёЁ\\s]*$") }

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
                value = firstName,
                onValueChange = { input ->
                    if (input.length <= 50 && input.matches(nameInputRegex)) {
                        firstName = input
                        firstNameError = validateName(input)
                    }
                },
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth().scale(shake.value),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = firstNameError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (firstNameError != null) {
                Text(
                    text = firstNameError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = middleName,
                onValueChange = { input ->
                    if (input.length <= 50 && input.matches(nameInputRegex)) {
                        middleName = input
                        middleNameError = validateMiddleName(input)
                    }
                },
                label = { Text("Отчество") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = middleNameError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (middleNameError != null) {
                Text(
                    text = middleNameError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = lastName,
                onValueChange = { input ->
                    if (input.length <= 50 && input.matches(nameInputRegex)) {
                        lastName = input
                        lastNameError = validateName(input)
                    }
                },
                label = { Text("Фамилия") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = lastNameError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (lastNameError != null) {
                Text(
                    text = lastNameError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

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
                        val fnError = validateName(firstName)
                        val mnError = validateMiddleName(middleName)
                        val lnError = validateName(lastName)

                        firstNameError = fnError
                        middleNameError = mnError
                        lastNameError = lnError

                        if (fnError != null || mnError != null || lnError != null) {
                            scope.launch {
                                shake.animateTo(1.1f, tween(50))
                                shake.animateTo(0.9f, tween(50))
                                shake.animateTo(1f, tween(50))
                            }
                        } else {
                            onConfirm(firstName, middleName.ifBlank { null }, lastName)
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
fun AddTeacherDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String?, String) -> Unit
) {
    TeacherInputDialog(
        title = "Добавить преподавателя",
        confirmButtonText = "Сохранить",
        icon = Icons.Outlined.PersonAdd,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditTeacherDialog(
    teacher: Teacher,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String?, String) -> Unit
) {
    TeacherInputDialog(
        title = "Редактировать преподавателя",
        initialFirstName = teacher.firstName,
        initialMiddleName = teacher.middleName ?: "",
        initialLastName = teacher.lastName,
        confirmButtonText = "Сохранить",
        icon = Icons.Outlined.Edit,
        onDismiss = onDismiss,
        onConfirm = { fName, mName, lName ->
            onConfirm(teacher.id, fName, mName, lName)
        }
    )
}

@Composable
fun DeleteTeacherDialog(
    teacherName: String,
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
                text = "Подтвердите удаление",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Вы уверены, что хотите удалить этого преподавателя? Это действие нельзя будет отменить.",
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