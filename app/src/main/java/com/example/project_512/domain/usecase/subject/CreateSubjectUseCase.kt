package com.example.project_512.domain.usecase.subject

import com.example.project_512.domain.repository.ISubjectRepository

class CreateSubjectUseCase(private val repository: ISubjectRepository) {
    suspend fun execute(title: String) {
        val response = repository.createSubject(title)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании: ${response.code()} ${response.message()}")
        }
    }
}