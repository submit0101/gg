package com.example.project_512.domain.usecase.teacher

import com.example.project_512.domain.repository.ITeacherRepository

class UpdateTeacherUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(id: Int, firstName: String, middleName: String?, lastName: String) {
        val response = repository.updateTeacher(id, firstName, middleName, lastName)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при обновлении преподавателя")
        }
    }
}