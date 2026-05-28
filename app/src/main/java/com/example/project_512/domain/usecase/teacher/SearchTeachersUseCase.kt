package com.example.project_512.domain.usecase.teacher

import com.example.project_512.domain.model.Teacher
import com.example.project_512.domain.repository.ITeacherRepository


class SearchTeachersUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(search: String?): List<Teacher> {
        return repository.searchTeachers(search)
    }
}