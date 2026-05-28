package com.example.project_512.presentation.cabinet.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Building

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCabinetPanel(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedBuilding: Int?,
    onBuildingSelected: (Int?) -> Unit,
    sortBy: String?,
    onSortBySelected: (String?) -> Unit,
    descending: Boolean,
    onDescendingChange: (Boolean) -> Unit,
    onCloseSearch: () -> Unit,
    isSearching: Boolean,
    buildings: List<Building>
) {
    var buildingExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // 🔍 ЗАГОЛОВОК И КНОПКА ЗАКРЫТИЯ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Поиск кабинетов",
                    style = MaterialTheme.typography.titleSmall
                )

                Row {
                    // 🗑️ КНОПКА ОЧИСТКИ ВСЕХ ФИЛЬТРОВ
                    if (searchQuery.isNotBlank() || selectedBuilding != null || sortBy != null) {
                        IconButton(
                            onClick = {
                                onSearchQueryChange("")
                                onBuildingSelected(null)
                                onSortBySelected(null)
                                onDescendingChange(false)
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(Icons.Default.ClearAll, contentDescription = "Очистить все")
                        }
                    }

                    // ❌ КНОПКА ЗАКРЫТИЯ ПАНЕЛИ
                    IconButton(
                        onClick = onCloseSearch,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть панель")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔍 ПОЛЕ ПОИСКА ПО НОМЕРУ
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Номер кабинета...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Поиск")
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🏢 ВЫБОР ЗДАНИЯ И СОРТИРОВКА В ОДНОЙ СТРОКЕ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 🏢 ВЫБОР ЗДАНИЯ
                ExposedDropdownMenuBox(
                    expanded = buildingExpanded,
                    onExpandedChange = { buildingExpanded = !buildingExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedBuilding?.let { buildingId ->
                            buildings.find { it.id == buildingId }?.name ?: "Неизв."
                        } ?: "Все здания",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Здание") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = buildingExpanded)
                        },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        singleLine = true
                    )

                    ExposedDropdownMenu(expanded = buildingExpanded, onDismissRequest = { buildingExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Все здания") },
                            onClick = {
                                onBuildingSelected(null)
                                buildingExpanded = false
                            }
                        )
                        if (buildings.isNotEmpty()) {
                            Divider()
                            buildings.forEach { building ->
                                DropdownMenuItem(
                                    text = { Text(building.name) },
                                    onClick = {
                                        onBuildingSelected(building.id)
                                        buildingExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 📊 КНОПКА СОРТИРОВКИ
                ExposedDropdownMenuBox(
                    expanded = sortExpanded,
                    onExpandedChange = { sortExpanded = !sortExpanded },
                    modifier = Modifier.weight(0.7f)
                ) {
                    OutlinedTextField(
                        value = when (sortBy) {
                            "number" -> "№"
                            "building" -> "🏢"
                            else -> "Сорт."
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Сорт.") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded)
                        },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        singleLine = true
                    )

                    ExposedDropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Без сортировки") },
                            onClick = {
                                onSortBySelected(null)
                                sortExpanded = false
                            }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text("По номеру") },
                            onClick = {
                                onSortBySelected("number")
                                sortExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("По зданию") },
                            onClick = {
                                onSortBySelected("building")
                                sortExpanded = false
                            }
                        )
                    }
                }

                // 🔽 НАПРАВЛЕНИЕ СОРТИРОВКИ
                IconButton(
                    onClick = { onDescendingChange(!descending) },
                    modifier = Modifier.size(40.dp),
                    enabled = sortBy != null
                ) {
                    Icon(
                        imageVector = if (descending) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = if (descending) "По убыванию" else "По возрастанию",
                        tint = if (sortBy != null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                }
            }

            // 📝 КОМПАКТНАЯ ПОДСКАЗКА О СОРТИРОВКЕ
            if (sortBy != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Сортировка: ${when(sortBy) {
                            "number" -> "по номеру"
                            "building" -> "по зданию"
                            else -> ""
                        }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Text(
                        text = if (descending) "↓ убыв." else "↑ возр.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}