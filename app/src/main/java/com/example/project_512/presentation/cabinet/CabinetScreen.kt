package com.example.project_512.presentation.cabinet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.presentation.cabinet.components.SearchCabinetPanel
import com.example.project_512.ui.cabinet.CabinetViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabinetScreen(viewModel: CabinetViewModel) {
    val cabinets by viewModel.cabinets.collectAsState()
    val buildings by viewModel.buildings.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pullRefreshState = rememberPullToRefreshState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCabinet by remember { mutableStateOf<Cabinet?>(null) }
    var deletingCabinet by remember { mutableStateOf<Cabinet?>(null) }

    // 🔍 СОСТОЯНИЕ ПОИСКА И СОРТИРОВКИ
    var searchQuery by remember { mutableStateOf("") }
    var selectedBuilding by remember { mutableStateOf<Int?>(null) }
    var sortBy by remember { mutableStateOf<String?>(null) }
    var descending by remember { mutableStateOf(false) }
    var showSearchPanel by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage, successMessage) {
        errorMessage?.let {
            scope.launch {
                snackbarHostState.showSnackbar(it, withDismissAction = true)
                viewModel.clearError()
            }
        }
        successMessage?.let {
            scope.launch {
                snackbarHostState.showSnackbar(it, withDismissAction = true)
                viewModel.clearSuccess()
            }
        }
    }

    LaunchedEffect(searchQuery, selectedBuilding, sortBy, descending) {
        if (searchQuery.isNotBlank() || selectedBuilding != null || sortBy != null) {
            isSearching = true
            viewModel.searchCabinets(
                searchQuery = searchQuery.takeIf { it.isNotBlank() },
                buildingNumber = selectedBuilding,
                sortBy = sortBy,
                descending = descending
            )
        } else {
            isSearching = false
        }
    }

    val displayedCabinets = if (isSearching) searchResults else cabinets

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { showSearchPanel = !showSearchPanel },
                    modifier = Modifier.size(56.dp),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Поиск",
                        tint = if (showSearchPanel || isSearching)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = Color(0xFF2196F3)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить аудиторию")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            if (isSearching && !showSearchPanel) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Активный поиск",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = buildString {
                                    if (searchQuery.isNotBlank()) append("№$searchQuery ")
                                    if (selectedBuilding != null) {
                                        val buildingName = buildings.find { it.id == selectedBuilding }?.name ?: "здание"
                                        append("$buildingName ")
                                    }
                                    if (sortBy != null) {
                                        val sortText = when (sortBy) {
                                            "number" -> "по номеру"
                                            "building" -> "по зданию"
                                            else -> ""
                                        }
                                        append("$sortText ${if (descending) "↓" else "↑"}")
                                    }
                                }.trim(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(
                            onClick = {
                                searchQuery = ""
                                selectedBuilding = null
                                sortBy = null
                                descending = false
                            }
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить фильтры")
                        }
                    }
                }
            }


            AnimatedVisibility(
                visible = showSearchPanel,
                enter = slideInVertically(animationSpec = tween(300)) { -it },
                exit = slideOutVertically(animationSpec = tween(300)) { -it }
            ) {
                SearchCabinetPanel(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedBuilding = selectedBuilding,
                    onBuildingSelected = { selectedBuilding = it },
                    sortBy = sortBy,
                    onSortBySelected = { sortBy = it },
                    descending = descending,
                    onDescendingChange = { descending = it },
                    onCloseSearch = { showSearchPanel = false },
                    isSearching = isSearching,
                    buildings = buildings
                )
            }


            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshCabinets() },
                state = pullRefreshState,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {

                Box(modifier = Modifier.fillMaxSize()) {
                    if (displayedCabinets.isEmpty() && !loading) {
                        Text(
                            text = if (isSearching) "Ничего не найдено" else "Нет аудиторий. Добавьте первую!",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayedCabinets, key = { it.id }) { cabinet ->
                                CabinetCard(
                                    cabinet = cabinet,
                                    onEdit = { editingCabinet = cabinet },
                                    onDelete = { deletingCabinet = cabinet }
                                )
                            }
                        }
                    }

                    if (isSearching && displayedCabinets.isNotEmpty()) {
                        Text(
                            text = "Найдено: ${displayedCabinets.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCabinetDialog(
            buildings = buildings,
            onDismiss = { showAddDialog = false },
            onConfirm = { number, buildingId, capacity, equipment ->
                viewModel.addCabinet(number, buildingId, capacity, equipment)
                showAddDialog = false
            }
        )
    }

    editingCabinet?.let { cabinet ->
        EditCabinetDialog(
            cabinet = cabinet,
            buildings = buildings,
            onDismiss = { editingCabinet = null },
            onConfirm = { id, number, buildingId, capacity, equipment ->
                viewModel.editCabinet(id, number, buildingId, capacity, equipment)
                editingCabinet = null
            }
        )
    }

    deletingCabinet?.let { cabinet ->
        DeleteCabinetDialog(
            cabinetName = "Аудитория №${cabinet.number}",
            onDismiss = { deletingCabinet = null },
            onConfirm = {
                viewModel.deleteCabinet(cabinet.id)
                deletingCabinet = null
            }
        )
    }
}