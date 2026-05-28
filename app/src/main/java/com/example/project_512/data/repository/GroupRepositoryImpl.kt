
package com.example.project_512.data.repository
import com.example.project_512.data.mapper.GroupMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.Group.CreateGroupDto
import com.example.project_512.data.remote.Dto.Group.UpdateGroupDto
import com.example.project_512.domain.model.Group
import com.example.project_512.domain.repository.IGroupRepository
import retrofit2.Response

class GroupRepositoryImpl(
    private val apiService: ApiService,
    private val mapper: GroupMapper
) : IGroupRepository {

    override suspend fun getGroups(): List<Group> {
        return try {
            mapper.mapList(apiService.getGroups())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getGroupById(id: Int): Group? {
        return try {
            val dto = apiService.getGroupById(id)
            mapper.map(dto)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createGroup(name: String): Response<Unit> {
        return apiService.createGroup(CreateGroupDto(name))
    }

    override suspend fun updateGroup(id: Int, name: String): Response<Unit> {
        val dto = UpdateGroupDto(id, name)
        return apiService.updateGroup(id, dto)
    }

    override suspend fun deleteGroup(id: Int): Response<Unit> {
        return apiService.deleteGroup(id)
    }
}