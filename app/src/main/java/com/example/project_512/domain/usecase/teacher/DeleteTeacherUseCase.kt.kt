package com.example.project_512.domain.usecase.teacher
import com.example.project_512.domain.repository.ITeacherRepository

class DeleteTeacherUseCase(private val repository: ITeacherRepository) {
    suspend fun execute(id: Int) {
        val response = repository.deleteTeacher(id)
        if (!response.isSuccessful) {
            throw Exception("Ошибка при удалении преподавателя")
        }
    }
}