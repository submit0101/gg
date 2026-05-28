package com.example.project_512.data.mapper
import com.example.project_512.data.remote.Dto.Cabinet.ResponseCabinetDto
import com.example.project_512.domain.model.Cabinet

object CabinetMapper {
    fun map(dto: ResponseCabinetDto): Cabinet {
        return Cabinet(
            id = dto.id,
            number = dto.number,
            buildingId = null,
            buildingName = dto.buldingName,
            capacity = dto.capacity,
            equipment = dto.equipment
        )
    }

    fun mapList(dtos: List<ResponseCabinetDto>) = dtos.map { map(it) }
}
