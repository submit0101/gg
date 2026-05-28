package com.example.project_512.presentation.building

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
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
import kotlinx.coroutines.launch

fun validateBuildingName(name: String): String? {
    val regex = Regex("^[a-zA-Zа-яА-Я0-9\\s\\-]+$")
    return when {
        name.isBlank() -> "Пожалуйста, укажите название здания (2-50 символов).\nРазрешены только буквы, цифры, пробелы и дефисы."
        name.length !in 2..50 -> "Пожалуйста, укажите название здания (2-50 символов).\nРазрешены только буквы, цифры, пробелы и дефисы."
        !name.matches(regex) -> "Пожалуйста, укажите название здания (2-50 символов).\nРазрешены только буквы, цифры, пробелы и дефисы."
        else -> null
    }
}

fun validateBuildingAddress(address: String): String? {
    return when {
        address.isBlank() -> "Пожалуйста, укажите адрес здания (5-255 символов)."
        address.length !in 5..255 -> "Пожалуйста, укажите адрес здания (5-255 символов)."
        else -> null
    }
}

@Composable
fun BuildingInputDialog(
    title: String,
    initialName: String = "",
    initialAddress: String = "",
    confirmButtonText: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var address by remember { mutableStateOf(initialAddress) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }

    // Регулярное выражение для фильтрации ввода (разрешенные символы)
    val nameInputRegex = remember { Regex("^[a-zA-Zа-яА-Я0-9\\s\\-]*$") }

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
                value = name,
                onValueChange = { input ->
                    if (input.length <= 50 && input.matches(nameInputRegex)) {
                        name = input
                        nameError = validateBuildingName(input)
                    }
                },
                label = { Text("Название здания") },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(shake.value),
                isError = nameError != null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            if (nameError != null) {
                Text(
                    text = nameError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { input ->
                    if (input.length <= 255) {
                        address = input
                        addressError = validateBuildingAddress(input)
                    }
                },
                label = { Text("Адрес") },
                modifier = Modifier.fillMaxWidth(),
                isError = addressError != null,
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            if (addressError != null) {
                Text(
                    text = addressError ?: "",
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
                        val nError = validateBuildingName(name)
                        val aError = validateBuildingAddress(address)

                        nameError = nError
                        addressError = aError

                        if (nError != null || aError != null) {
                            scope.launch {
                                shake.animateTo(1.1f, tween(50))
                                shake.animateTo(0.9f, tween(50))
                                shake.animateTo(1f, tween(50))
                            }
                        } else {
                            onConfirm(name, address)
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
fun AddBuildingDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    BuildingInputDialog(
        title = "Новое здание",
        confirmButtonText = "Создать",
        icon = Icons.Outlined.Apartment,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditBuildingDialog(
    currentName: String,
    currentAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    BuildingInputDialog(
        title = "Редактирование",
        initialName = currentName,
        initialAddress = currentAddress,
        confirmButtonText = "Сохранить",
        icon = Icons.Outlined.Edit,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun DeleteBuildingDialog(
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
                text = "Удалить здание?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Вы собираетесь удалить \"$name\". Это действие нельзя будет отменить.",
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