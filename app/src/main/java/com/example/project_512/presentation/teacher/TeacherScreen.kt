package com.example.project_512.presentation.teacher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Teacher
import com.example.project_512.presentation.teacher.components.SearchPanel
import com.example.project_512.ui.teacher.TeacherViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherScreen(viewModel: TeacherViewModel) {
    val teachers by viewModel.teachers.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pullRefreshState = rememberPullToRefreshState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }
    var deletingTeacher by remember { mutableStateOf<Teacher?>(null) }

    var searchQuery by remember { mutableStateOf("") }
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

    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            isSearching = true
            viewModel.searchTeachers(searchQuery.takeIf { it.isNotBlank() })
        } else {
            isSearching = false
        }
    }

    val displayedTeachers = if (isSearching) searchResults else teachers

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
                    Icon(Icons.Default.Add, contentDescription = "Добавить преподавателя")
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
                                text = "👤 $searchQuery",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(
                            onClick = {
                                searchQuery = ""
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
                SearchPanel(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onCloseSearch = { showSearchPanel = false },
                    isSearching = isSearching
                )
            }

            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshTeachers() },
                state = pullRefreshState,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (displayedTeachers.isEmpty() && !loading) {
                        Text(
                            text = if (isSearching) "Ничего не найдено" else "Нет преподавателей. Добавьте первого!",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayedTeachers, key = { it.id }) { teacher ->
                                val isHighlighted = isSearching && searchQuery.isNotEmpty() &&
                                        teacher.fullName.contains(searchQuery, ignoreCase = true)

                                TeacherCard(
                                    teacher = teacher,
                                    isHighlighted = isHighlighted,
                                    onEdit = { editingTeacher = teacher },
                                    onDelete = { deletingTeacher = teacher }
                                )
                            }
                        }
                    }

                    if (isSearching && displayedTeachers.isNotEmpty()) {
                        Text(
                            text = "Найдено: ${displayedTeachers.size}",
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
        AddTeacherDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { firstName, middleName, lastName ->
                viewModel.addTeacher(firstName, middleName, lastName)
                showAddDialog = false
            }
        )
    }

    editingTeacher?.let { teacher ->
        EditTeacherDialog(
            teacher = teacher,
            onDismiss = { editingTeacher = null },
            onConfirm = { id, firstName, middleName, lastName ->
                viewModel.editTeacher(id, firstName, middleName, lastName)
                editingTeacher = null
            }
        )
    }

    deletingTeacher?.let { teacher ->
        DeleteTeacherDialog(
            teacherName = teacher.fullName,
            onDismiss = { deletingTeacher = null },
            onConfirm = {
                viewModel.deleteTeacher(teacher.id)
                deletingTeacher = null
            }
        )
    }
}