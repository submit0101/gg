package com.example.project_512.ui.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.Group
import com.example.project_512.domain.usecase.group.CreateGroupUseCase
import com.example.project_512.domain.usecase.group.DeleteGroupUseCase
import com.example.project_512.domain.usecase.group.GetGroupsUseCase
import com.example.project_512.domain.usecase.group.UpdateGroupUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GroupViewModel(
    private val getGroupsUseCase: GetGroupsUseCase,
    private val createGroupUseCase: CreateGroupUseCase,
    private val updateGroupUseCase: UpdateGroupUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase
) : ViewModel() {

    private val _groups = MutableStateFlow<List<Group>>(emptyList())
    val groups: StateFlow<List<Group>> = _groups

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _groups.value = getGroupsUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }


    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun refreshGroups() = loadGroups()

    fun addGroup(name: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createGroupUseCase.execute(name)
                _successMessage.value = "Группа добавлена"
                loadGroups()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editGroup(id: Int, newName: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateGroupUseCase.execute(id, newName)
                _successMessage.value = "Группа обновлена"
                loadGroups()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteGroup(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteGroupUseCase.execute(id)
                _successMessage.value = "Группа удалена"
                loadGroups()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при удалении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearError() { _errorMessage.value = null }
    fun clearSuccess() { _successMessage.value = null }
}