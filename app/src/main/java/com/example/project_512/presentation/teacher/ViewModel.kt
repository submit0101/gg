package com.example.project_512.ui.teacher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.Teacher
import com.example.project_512.domain.usecase.teacher.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TeacherViewModel(
    private val getTeachersUseCase: GetTeachersUseCase,
    private val createTeacherUseCase: CreateTeacherUseCase,
    private val updateTeacherUseCase: UpdateTeacherUseCase,
    private val deleteTeacherUseCase: DeleteTeacherUseCase,
    private val searchTeachersUseCase: SearchTeachersUseCase
) : ViewModel() {

    private val _teachers = MutableStateFlow<List<Teacher>>(emptyList())
    val teachers: StateFlow<List<Teacher>> = _teachers

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private val _searchResults = MutableStateFlow<List<Teacher>>(emptyList())
    val searchResults: StateFlow<List<Teacher>> = _searchResults

    init {
        loadTeachers()
    }

    private fun loadTeachers() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _teachers.value = getTeachersUseCase.execute()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка загрузки преподавателей: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun searchTeachers(searchQuery: String?) {
        viewModelScope.launch {
            _loading.value = true
            try {
                _searchResults.value = searchTeachersUseCase.execute(searchQuery)
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка поиска: ${e.message}"
                _searchResults.value = emptyList()
            } finally {
                _loading.value = false
            }
        }
    }

    fun refreshTeachers() = loadTeachers()

    fun addTeacher(firstName: String, middleName: String?, lastName: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createTeacherUseCase.execute(firstName, middleName, lastName)
                _successMessage.value = "Преподаватель добавлен"
                loadTeachers()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editTeacher(id: Int, firstName: String, middleName: String?, lastName: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateTeacherUseCase.execute(id, firstName, middleName, lastName)
                _successMessage.value = "Преподаватель обновлён"
                loadTeachers()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteTeacher(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteTeacherUseCase.execute(id)
                _successMessage.value = "Преподаватель удалён"
                loadTeachers()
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