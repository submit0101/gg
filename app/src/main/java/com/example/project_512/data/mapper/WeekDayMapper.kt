// WeekDayMapper.kt
package com.example.project_512.data.mapper

import com.example.project_512.data.remote.Dto.WeekDay.ResponseWeekDayDto
import com.example.project_512.domain.model.WeekDay

object WeekDayMapper {
    fun map(dto: ResponseWeekDayDto): WeekDay {
        return WeekDay(
            id = dto.id,
            name = dto.name
        )
    }

    fun mapList(dtos: List<ResponseWeekDayDto>): List<WeekDay> {
        return dtos.map { map(it) }
    }
}