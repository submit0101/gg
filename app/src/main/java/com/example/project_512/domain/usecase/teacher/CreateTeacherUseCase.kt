package com.example.project_512.domain.usecase.teacher

import com.example.project_512.domain.repository.ITeacherRepository

class CreateTeacherUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(firstName: String, middleName: String?, lastName: String) {
        val response = repository.createTeacher(firstName, middleName, lastName)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при создании преподавателя")
        }
    }
}