
package com.example.project_512.domain.repository
import com.example.project_512.domain.model.Group
import retrofit2.Response

interface IGroupRepository {
    suspend fun getGroups(): List<Group>
    suspend fun getGroupById(id: Int): Group?
    suspend fun createGroup(name: String): Response<Unit>
    suspend fun updateGroup(id: Int, name: String): Response<Unit>
    suspend fun deleteGroup(id: Int): Response<Unit>
}