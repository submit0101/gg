package com.example.project_512.presentation.subject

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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox // 1. Импорт компонента
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState // 2. Импорт состояния
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.project_512.domain.model.Subject
import com.example.project_512.ui.subject.SubjectViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectScreen(viewModel: SubjectViewModel) {
    val subjects by viewModel.subjects.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // 3. Состояние для PullToRefresh
    val pullRefreshState = rememberPullToRefreshState()

    var showAddDialog by remember { mutableStateOf(false) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<Subject?>(null) }
    var deletingSubject by remember { mutableStateOf<Subject?>(null) }

    val sortedSubjects = remember(subjects, searchQuery) {
        if (searchQuery.isBlank()) {
            subjects
        } else {
            subjects.sortedByDescending {
                it.title.contains(searchQuery, true)
            }
        }
    }

    LaunchedEffect(searchQuery, sortedSubjects) {
        if (searchQuery.isNotEmpty() && sortedSubjects.isNotEmpty()) {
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
                    Icon(Icons.Default.Add, contentDescription = "Добавить предмет")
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
                    placeholder = { Text("Поиск предмета...") },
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

            // 4. Оборачиваем контент в PullToRefreshBox
            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh = { viewModel.refreshSubjects() },
                state = pullRefreshState,
                modifier = Modifier.fillMaxSize()
            ) {
                // Если список пуст и загрузка завершена
                if (subjects.isEmpty() && !loading) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Нет предметов. Добавьте первый!",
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
                        items(sortedSubjects, key = { it.id }) { subject ->
                            val isHighlighted = searchQuery.isNotEmpty() &&
                                    subject.title.contains(searchQuery, ignoreCase = true)

                            SubjectCard(
                                subject = subject,
                                isHighlighted = isHighlighted,
                                onEdit = { editingSubject = subject },
                                onDelete = { deletingSubject = subject }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSubjectDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title ->
                viewModel.addSubject(title)
                showAddDialog = false
            }
        )
    }

    editingSubject?.let { subject ->
        EditSubjectDialog(
            currentTitle = subject.title,
            onDismiss = { editingSubject = null },
            onConfirm = { newTitle ->
                viewModel.editSubject(subject.id, newTitle)
                editingSubject = null
            }
        )
    }

    deletingSubject?.let { subject ->
        DeleteSubjectDialog(
            title = subject.title,
            onDismiss = { deletingSubject = null },
            onConfirm = {
                viewModel.deleteSubject(subject.id)
                deletingSubject = null
            }
        )
    }
}