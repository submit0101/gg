package com.example.project_512.domain.usecase.subject

import com.example.project_512.domain.model.Subject
import com.example.project_512.domain.repository.ISubjectRepository

class GetSubjectsUseCase(private val repository: ISubjectRepository) {
    suspend fun execute(): List<Subject> = repository.getSubjects()
}
