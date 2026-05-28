package com.example.project_512.data.mapper

import ResponseTeacherDto
import com.example.project_512.domain.model.Teacher
object TeacherMapper {
    fun map(dto: ResponseTeacherDto): Teacher {
        return Teacher(
            id = dto.id,
            firstName = dto.firstName,
            middleName = dto.middleName,
            lastName = dto.lastName,
            fullName = dto.fullName
        )
    }

    fun mapList(dtos: List<ResponseTeacherDto>): List<Teacher> = dtos.map { map(it) }
}

