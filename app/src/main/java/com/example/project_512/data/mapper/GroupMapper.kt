
package com.example.project_512.data.mapper
import com.example.project_512.data.remote.Dto.Group.ResponseGroupDto
import com.example.project_512.domain.model.Group

object GroupMapper {
    fun map(dto: ResponseGroupDto): Group {
        return Group(
            id = dto.id,
            name = dto.name
        )
    }

    fun mapList(dtos: List<ResponseGroupDto>): List<Group> {
        return dtos.map { map(it) }
    }
}