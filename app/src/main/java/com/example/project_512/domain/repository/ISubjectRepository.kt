package com.example.project_512.domain.repository

import com.example.project_512.domain.model.Subject
import retrofit2.Response

interface ISubjectRepository {
    suspend fun getSubjects(): List<Subject>
    suspend fun getSubjectById(id: Int): Subject?
    suspend fun createSubject(title: String): Response<Unit>
    suspend fun updateSubject(id: Int, title: String): Response<Unit>
    suspend fun deleteSubject(id: Int): Response<Unit>
}
