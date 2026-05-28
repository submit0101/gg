package com.example.project_512.presentation.weektype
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
import com.example.project_512.domain.model.WeekType
import com.example.project_512.ui.weektype.WeekTypeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekTypeScreen(viewModel: WeekTypeViewModel) {
    val weekTypes by viewModel.weekTypes.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()


    val pullRefreshState = rememberPullToRefreshState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingWeekType by remember { mutableStateOf<WeekType?>(null) }
    var deletingWeekType by remember { mutableStateOf<WeekType?>(null) }


    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }


    val sortedWeekTypes = remember(weekTypes, searchQuery) {
        if (searchQuery.isBlank()) {
            weekTypes
        } else {
            weekTypes.sortedByDescending {
                it.name.contains(searchQuery, true)
            }
        }
    }

    LaunchedEffect(searchQuery, sortedWeekTypes) {
        if (searchQuery.isNotEmpty() && sortedWeekTypes.isNotEmpty()) {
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
                            searchQuery = ""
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
                    containerColor = Color(0xFF607D8B)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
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
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Поиск типа недели...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }


            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshWeekTypes() },
                state = pullRefreshState,
                modifier = Modifier.fillMaxSize()
            ) {
                if (weekTypes.isEmpty() && !loading) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Нет типов недель. Добавьте первый!",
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
                        items(sortedWeekTypes, key = { it.id }) { weekType ->

                            val isHighlighted = searchQuery.isNotEmpty() &&
                                    weekType.name.contains(searchQuery, ignoreCase = true)

                            WeekTypeCard(
                                weekType = weekType,
                                isHighlighted = isHighlighted,
                                onEdit = { editingWeekType = weekType },
                                onDelete = { deletingWeekType = weekType }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddWeekTypeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                viewModel.addWeekType(name)
                showAddDialog = false
            }
        )
    }

    editingWeekType?.let { weekType ->
        EditWeekTypeDialog(
            currentName = weekType.name,
            onDismiss = { editingWeekType = null },
            onConfirm = { newName ->
                viewModel.editWeekType(weekType.id, newName)
                editingWeekType = null
            }
        )
    }

    deletingWeekType?.let { weekType ->
        DeleteWeekTypeDialog(
            name = weekType.name,
            onDismiss = { deletingWeekType = null },
            onConfirm = {
                viewModel.deleteWeekType(weekType.id)
                deletingWeekType = null
            }
        )
    }
}