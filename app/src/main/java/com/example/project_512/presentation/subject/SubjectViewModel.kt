package com.example.project_512.ui.subject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_512.domain.model.Subject
import com.example.project_512.domain.usecase.subject.CreateSubjectUseCase
import com.example.project_512.domain.usecase.subject.DeleteSubjectUseCase
import com.example.project_512.domain.usecase.subject.GetSubjectsUseCase
import com.example.project_512.domain.usecase.subject.UpdateSubjectUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class SubjectViewModel(
    private val getSubjectsUseCase: GetSubjectsUseCase,
    private val createSubjectUseCase: CreateSubjectUseCase,
    private val updateSubjectUseCase: UpdateSubjectUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase
) : ViewModel() {

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        loadSubjects()
    }

    private fun loadSubjects() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _subjects.value = getSubjectsUseCase.execute()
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

    fun refreshSubjects() = loadSubjects()

    fun addSubject(title: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                createSubjectUseCase.execute(title)
                _successMessage.value = "Предмет добавлен"
                loadSubjects()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при добавлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun editSubject(id: Int, newTitle: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                updateSubjectUseCase.execute(id, newTitle)
                _successMessage.value = "Предмет обновлён"
                loadSubjects()
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteSubject(id: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                deleteSubjectUseCase.execute(id)
                _successMessage.value = "Предмет удалён"
                loadSubjects()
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