package com.example.project_512.domain.usecase.teacher

import com.example.project_512.domain.model.Teacher
import com.example.project_512.domain.repository.ITeacherRepository

class GetTeacherByIdUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(id: Int): Teacher? = repository.getTeacherById(id)
}