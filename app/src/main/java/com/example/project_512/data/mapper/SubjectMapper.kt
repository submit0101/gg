package com.example.project_512.data.mapper

import com.example.project_512.data.remote.Dto.Subject.ResponseSubjectDto
import com.example.project_512.domain.model.Subject

object SubjectMapper {
    fun map(dto: ResponseSubjectDto): Subject {
        return Subject(
            id = dto.id,
            title = dto.title
        )
    }

    fun mapList(dtos: List<ResponseSubjectDto>): List<Subject> {
        return dtos.map { map(it) }
    }
}