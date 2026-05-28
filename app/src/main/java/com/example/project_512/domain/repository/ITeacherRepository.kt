package com.example.project_512.domain.repository
import com.example.project_512.domain.model.Teacher
import retrofit2.Response

interface ITeacherRepository {
    suspend fun getTeachers(): List<Teacher>
    suspend fun getTeacherById(id: Int): Teacher?
    suspend fun createTeacher(firstName: String, middleName: String?, lastName: String): Response<Unit>
    suspend fun updateTeacher(id: Int, firstName: String, middleName: String?, lastName: String): Response<Unit>
    suspend fun deleteTeacher(id: Int): Response<Unit>
    suspend fun searchTeachers(search: String?): List<Teacher>
}