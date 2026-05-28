package com.example.project_512.domain.usecase.subject

import com.example.project_512.domain.repository.ISubjectRepository

class UpdateSubjectUseCase(private val repository: ISubjectRepository) {
    suspend fun execute(id: Int, title: String) {
        val response = repository.updateSubject(id, title)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении: ${response.code()} ${response.message()}")
        }
    }
}