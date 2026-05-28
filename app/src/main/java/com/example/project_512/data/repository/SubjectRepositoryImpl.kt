package com.example.project_512.data.repository

import com.example.project_512.data.mapper.SubjectMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.Subject.CreateSubjectDto
import com.example.project_512.data.remote.Dto.Subject.UpdateSubjectDto
import com.example.project_512.domain.model.Subject
import com.example.project_512.domain.repository.ISubjectRepository
import retrofit2.Response

class SubjectRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: SubjectMapper
) : ISubjectRepository {

    override suspend fun getSubjects(): List<Subject> {
        return try {
            mapper.mapList(apiService.getSubject())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getSubjectById(id: Int): Subject? {
        return try {
            val dto = apiService.getSubjectById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createSubject(title: String): Response<Unit> {
        return apiService.createSubject(CreateSubjectDto(title))
    }

    override suspend fun updateSubject(id: Int, title: String): Response<Unit> {
        val dto = UpdateSubjectDto(id, title)
        return apiService.updateSubject(id, dto)
    }


    override suspend fun deleteSubject(id: Int): Response<Unit> {
        return apiService.deleteSubject(id)
    }
}
