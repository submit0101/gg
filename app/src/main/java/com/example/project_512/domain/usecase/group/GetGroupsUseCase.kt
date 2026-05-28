// domain/usecase/group/GetGroupsUseCase.kt
package com.example.project_512.domain.usecase.group

import com.example.project_512.domain.model.Group
import com.example.project_512.domain.repository.IGroupRepository

class GetGroupsUseCase(private val repository: IGroupRepository) {
    suspend fun execute(): List<Group> = repository.getGroups()
}