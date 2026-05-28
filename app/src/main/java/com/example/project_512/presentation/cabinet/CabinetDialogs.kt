package com.example.project_512.presentation.cabinet

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBusiness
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.project_512.domain.model.Building
import com.example.project_512.domain.model.Cabinet
import kotlinx.coroutines.launch

fun validateCabinetNumber(number: String): String? {
    val regex = Regex("^[a-zA-Zа-яА-Я0-9\\-]+$")
    return when {
        number.isBlank() || number.length !in 1..10 || !number.matches(regex) ->
            "Номер кабинета должен содержать от 1 до 10 символов (только буквы, цифры и дефисы)"
        else -> null
    }
}

fun validateBuildingSelection(buildingId: Int?): String? {
    return if (buildingId == null || buildingId == 0) "Пожалуйста, выберите корпус." else null
}

fun validateCapacity(capacity: String): String? {
    val capInt = capacity.toIntOrNull()
    return when {
        capacity.isBlank() -> "Вместимость обязательна."
        capInt == null || capInt !in 1..50 -> "Вместимость должна быть от 1 до 50 человек."
        else -> null
    }
}

fun validateEquipment(equipment: String): String? {
    return if (equipment.length > 200) "Описание оборудования не должно превышать 200 символов." else null
}

@Composable
fun CabinetInputDialog(
    title: String,
    initialNumber: String = "",
    initialBuildingId: Int? = null,
    initialCapacity: String = "",
    initialEquipment: String = "",
    buildings: List<Building>,
    confirmButtonText: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int?, String?) -> Unit
) {
    var number by remember(initialNumber) { mutableStateOf(initialNumber) }
    var buildingId by remember(initialBuildingId) { mutableStateOf(initialBuildingId) }
    var capacity by remember(initialCapacity) { mutableStateOf(initialCapacity) }
    var equipment by remember(initialEquipment) { mutableStateOf(initialEquipment) }

    var numberError by remember { mutableStateOf<String?>(null) }
    var buildingError by remember { mutableStateOf<String?>(null) }
    var capacityError by remember { mutableStateOf<String?>(null) }
    var equipmentError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(1f) }
    var buildingExpanded by remember { mutableStateOf(false) }

    val numberInputRegex = remember { Regex("^[a-zA-Zа-яА-Я0-9\\-]*$") }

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
                value = number,
                onValueChange = { input ->
                    if (input.length <= 10 && input.matches(numberInputRegex)) {
                        number = input
                        numberError = validateCabinetNumber(input)
                    }
                },
                label = { Text("Номер кабинета") },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(shake.value),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = numberError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (numberError != null) {
                Text(
                    text = numberError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = buildingExpanded,
                onExpandedChange = { buildingExpanded = !buildingExpanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(shake.value)
            ) {
                OutlinedTextField(
                    value = buildings.find { it.id == buildingId }?.name ?: "",
                    onValueChange = {},
                    label = { Text("Корпус") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = buildingExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = buildingError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                ExposedDropdownMenu(
                    expanded = buildingExpanded,
                    onDismissRequest = { buildingExpanded = false }
                ) {
                    buildings.forEach { building ->
                        DropdownMenuItem(
                            text = { Text(building.name) },
                            onClick = {
                                buildingId = building.id
                                buildingExpanded = false
                                buildingError = validateBuildingSelection(building.id)
                            }
                        )
                    }
                }
            }
            if (buildingError != null) {
                Text(
                    text = buildingError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = capacity,
                onValueChange = { input ->
                    if (input.isEmpty()) {
                        capacity = input
                        capacityError = validateCapacity(input)
                    } else if (input.all { it.isDigit() } && !input.startsWith("0")) {
                        val num = input.toIntOrNull()
                        if (num != null && num in 1..50) {
                            capacity = input
                            capacityError = null
                        }
                    }
                },
                label = { Text("Вместимость (1-50)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = capacityError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (capacityError != null) {
                Text(
                    text = capacityError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = equipment,
                onValueChange = { input ->
                    if (input.length <= 200) {
                        equipment = input
                        equipmentError = validateEquipment(input)
                    }
                },
                label = { Text("Оборудование") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                isError = equipmentError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            if (equipmentError != null) {
                Text(
                    text = equipmentError ?: "",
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
                        val numErr = validateCabinetNumber(number)
                        val buildErr = validateBuildingSelection(buildingId)
                        val capErr = validateCapacity(capacity)
                        val equipErr = validateEquipment(equipment)

                        numberError = numErr
                        buildingError = buildErr
                        capacityError = capErr
                        equipmentError = equipErr

                        if (numErr != null || buildErr != null || capErr != null || equipErr != null) {
                            scope.launch {
                                shake.animateTo(1.1f, tween(50))
                                shake.animateTo(0.9f, tween(50))
                                shake.animateTo(1f, tween(50))
                            }
                        } else {
                            onConfirm(number, buildingId!!, capacity.toIntOrNull(), equipment.ifBlank { null })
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
fun AddCabinetDialog(
    buildings: List<Building>,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int?, String?) -> Unit
) {
    CabinetInputDialog(
        title = "Новый кабинет",
        confirmButtonText = "Добавить",
        icon = Icons.Outlined.AddBusiness,
        buildings = buildings,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditCabinetDialog(
    cabinet: Cabinet,
    buildings: List<Building>,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, Int, Int?, String?) -> Unit
) {

    val initialId = cabinet.buildingId.takeIf { it != 0 }
        ?: buildings.find { it.name == cabinet.buildingName }?.id

    CabinetInputDialog(
        title = "Редактировать кабинет",
        initialNumber = cabinet.number,
        initialBuildingId = initialId,
        initialCapacity = cabinet.capacity?.toString() ?: "",
        initialEquipment = cabinet.equipment ?: "",
        confirmButtonText = "Сохранить",
        icon = Icons.Outlined.Edit,
        buildings = buildings,
        onDismiss = onDismiss,
        onConfirm = { number, buildingId, capacity, equipment ->
            onConfirm(cabinet.id, number, buildingId, capacity, equipment)
        }
    )
}

@Composable
fun DeleteCabinetDialog(
    cabinetName: String,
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
                text = "Подтверждение удаления",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Вы уверены, что хотите удалить этот кабинет? Это действие нельзя будет отменить.",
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