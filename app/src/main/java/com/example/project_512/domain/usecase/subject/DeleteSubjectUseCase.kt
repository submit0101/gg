package com.example.project_512.domain.usecase.subject

import com.example.project_512.domain.repository.ISubjectRepository

class DeleteSubjectUseCase(private val repository: ISubjectRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteSubject(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении: ${response.code()} ${response.message()}")
        }
    }
}