package com.example.project_512.presentation.building

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Building
import com.example.project_512.ui.building.BuildingViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildingScreen(viewModel: BuildingViewModel) {
    val buildings by viewModel.buildings.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // 3. Создаем состояние для PullToRefresh
    val pullRefreshState = rememberPullToRefreshState()

    var showAddDialog by remember { mutableStateOf(false) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var editingBuilding by remember { mutableStateOf<Building?>(null) }
    var deletingBuilding by remember { mutableStateOf<Building?>(null) }

    val sortedBuildings = remember(buildings, searchQuery) {
        if (searchQuery.isBlank()) {
            buildings
        } else {
            buildings.sortedByDescending {
                it.name.contains(searchQuery, true) ||
                        it.address.contains(searchQuery, true)
            }
        }
    }

    LaunchedEffect(searchQuery, sortedBuildings) {
        if (searchQuery.isNotEmpty() && sortedBuildings.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        isSearchVisible = !isSearchVisible
                        if (!isSearchVisible) {
                            viewModel.onSearchQueryChange("")
                            focusManager.clearFocus()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(
                        if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = Color(0xFF9C27B0)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedVisibility(
                visible = isSearchVisible,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Поиск по названию...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = null)
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            // 4. Оборачиваем контент в PullToRefreshBox
            // Мы удалили ручной pointerInput и detectVerticalDragGestures
            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshBuildings() },
                state = pullRefreshState,
                modifier = Modifier.fillMaxSize()
            ) {
                // Если список пустой, показываем текст
                if (buildings.isEmpty() && !loading) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Нет зданий. Добавьте первое!",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                } else {
                    // Список с данными
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
                    ) {
                        items(sortedBuildings, key = { it.id }) { building ->
                            val isHighlighted = searchQuery.isNotEmpty() && (
                                    building.name.contains(searchQuery, ignoreCase = true) ||
                                            building.address.contains(searchQuery, ignoreCase = true)
                                    )

                            BuildingCard(
                                building = building,
                                isHighlighted = isHighlighted,
                                onEdit = { editingBuilding = building },
                                onDelete = { deletingBuilding = building }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBuildingDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, address ->
                viewModel.addBuilding(name, address)
                showAddDialog = false
            }
        )
    }

    editingBuilding?.let { building ->
        EditBuildingDialog(
            currentName = building.name,
            currentAddress = building.address,
            onDismiss = { editingBuilding = null },
            onConfirm = { newName, newAddress ->
                viewModel.editBuilding(building.id, newName, newAddress)
                editingBuilding = null
            }
        )
    }

    deletingBuilding?.let { building ->
        DeleteBuildingDialog(
            name = building.name,
            onDismiss = { deletingBuilding = null },
            onConfirm = {
                viewModel.deleteBuilding(building.id)
                deletingBuilding = null
            }
        )
    }
}