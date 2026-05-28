
package com.example.project_512.data.mapper
import com.example.project_512.data.remote.Dto.Building.ResponseBuildingDto
import com.example.project_512.domain.model.Building

object BuildingMapper {
    fun map(dto: ResponseBuildingDto): Building {
        return Building(
            id = dto.id,
            name = dto.name,
            address = dto.address
        )
    }

    fun mapList(dtos: List<ResponseBuildingDto>): List<Building> {
        return dtos.map { map(it) }
    }
}