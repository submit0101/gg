package com.example.project_512.data.repository

import CreateTeacherDto
import UpdateTeacherDto
import com.example.project_512.data.mapper.TeacherMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.domain.model.Teacher
import com.example.project_512.domain.repository.ITeacherRepository
import retrofit2.Response

class TeacherRepositoryImpl(
    private val apiService: ApiService
) : ITeacherRepository {

    override suspend fun getTeachers(): List<Teacher> = try {
        val dtos = apiService.getTeachers()
        TeacherMapper.mapList(dtos)
    } catch (e: Exception) {
        emptyList()
    }

    override suspend fun getTeacherById(id: Int): Teacher? = try {
        val dto = apiService.getTeacherById(id)
        TeacherMapper.map(dto)
    } catch (e: Exception) {
        null
    }

    override suspend fun createTeacher(
        firstName: String,
        middleName: String?,
        lastName: String
    ): Response<Unit> {
        val dto = CreateTeacherDto(firstName, middleName, lastName)
        return apiService.createTeacher(dto)
    }

    override suspend fun updateTeacher(
        id: Int,
        firstName: String,
        middleName: String?,
        lastName: String
    ): Response<Unit> {
        val dto = UpdateTeacherDto(id, firstName, middleName, lastName)
        return apiService.updateTeacher(id, dto)
    }

    override suspend fun searchTeachers(search: String?): List<Teacher> {
        return try {
            apiService.searchTeachers(search).map { dto ->
                Teacher(
                    id = dto.id,
                    firstName = dto.firstName,
                    middleName = dto.middleName,
                    lastName = dto.lastName,
                    fullName = dto.fullName
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun deleteTeacher(id: Int): Response<Unit> {
        return apiService.deleteTeacher(id)
    }
}