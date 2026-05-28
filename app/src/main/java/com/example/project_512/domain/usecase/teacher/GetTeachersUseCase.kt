package com.example.project_512.domain.usecase.teacher

import com.example.project_512.domain.model.Teacher
import com.example.project_512.domain.repository.ITeacherRepository

class GetTeachersUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(): List<Teacher> = repository.getTeachers()
}