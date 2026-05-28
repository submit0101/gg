package com.example.project_512.presentation.timeslot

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
import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.ui.timeslot.TimeSlotViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeSlotScreen(viewModel: TimeSlotViewModel) {
    val timeSlots by viewModel.timeSlots.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // 3. Состояние PullToRefresh
    val pullRefreshState = rememberPullToRefreshState()

    var showAddDialog by remember { mutableStateOf(false) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var editingTimeSlot by remember { mutableStateOf<TimeSlot?>(null) }
    var deletingTimeSlot by remember { mutableStateOf<TimeSlot?>(null) }

    val sortedTimeSlots = remember(timeSlots, searchQuery) {
        if (searchQuery.isBlank()) {
            timeSlots
        } else {
            timeSlots.sortedByDescending {
                it.slotNumber.toString().contains(searchQuery) ||
                        it.startTime.toString().contains(searchQuery) ||
                        it.endTime.toString().contains(searchQuery)
            }
        }
    }

    LaunchedEffect(searchQuery, sortedTimeSlots) {
        if (searchQuery.isNotEmpty() && sortedTimeSlots.isNotEmpty()) {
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
                        contentDescription = "Поиск"
                    )
                }

                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = Color(0xFF4CAF50)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить временной слот")
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Поле поиска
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
                    placeholder = { Text("Поиск (№ слота, время)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            // 4. Оборачиваем список в PullToRefreshBox
            // Убедись, что в TimeSlotViewModel есть refreshTimeSlots()
            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshTimeSlots() },
                state = pullRefreshState,
                modifier = Modifier.fillMaxSize()
            ) {
                // Если список пуст
                if (timeSlots.isEmpty() && !loading) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Нет временных слотов. Добавьте первый!",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
                    ) {
                        items(sortedTimeSlots, key = { it.id }) { timeSlot ->

                            val isHighlighted = searchQuery.isNotEmpty() && (
                                    timeSlot.slotNumber.toString().contains(searchQuery) ||
                                            timeSlot.startTime.toString().contains(searchQuery) ||
                                            timeSlot.endTime.toString().contains(searchQuery)
                                    )

                            TimeSlotCard(
                                timeSlot = timeSlot,
                                isHighlighted = isHighlighted,
                                onEdit = { editingTimeSlot = timeSlot },
                                onDelete = { deletingTimeSlot = timeSlot }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTimeSlotDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { slotNumber, startTime, endTime ->
                viewModel.addTimeSlot(slotNumber, startTime, endTime)
                showAddDialog = false
            }
        )
    }

    editingTimeSlot?.let { timeSlot ->
        EditTimeSlotDialog(
            currentSlotNumber = timeSlot.slotNumber,
            currentStartTime = timeSlot.startTime.toString(),
            currentEndTime = timeSlot.endTime.toString(),
            onDismiss = { editingTimeSlot = null },
            onConfirm = { slotNumber, startTime, endTime ->
                viewModel.editTimeSlot(timeSlot.id, slotNumber, startTime, endTime)
                editingTimeSlot = null
            }
        )
    }

    deletingTimeSlot?.let { timeSlot ->
        DeleteTimeSlotDialog(
            slotNumber = timeSlot.slotNumber,
            onDismiss = { deletingTimeSlot = null },
            onConfirm = {
                viewModel.deleteTimeSlot(timeSlot.id)
                deletingTimeSlot = null
            }
        )
    }
}