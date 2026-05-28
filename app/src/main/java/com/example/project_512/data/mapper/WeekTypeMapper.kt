// data/mapper/WeekTypeMapper.kt
package com.example.project_512.data.mapper

import com.example.project_512.data.remote.Dto.WeekType.ResponseWeekTypeDto
import com.example.project_512.domain.model.WeekType

object WeekTypeMapper {
    fun map(dto: ResponseWeekTypeDto): WeekType {
        return WeekType(
            id = dto.id,
            name = dto.name
        )
    }

    fun mapList(dtos: List<ResponseWeekTypeDto>): List<WeekType> {
        return dtos.map { map(it) }
    }
}