package com.example.project_512.data.mapper

import com.example.project_512.data.remote.Dto.Lesson.ResponseLessonDto
import com.example.project_512.data.remote.Dto.Lesson.StructuredLessonDto
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.StructuredSlot

object LessonMapper {

    // Маппинг одного ResponseLessonDto → Lesson
    fun map(dto: ResponseLessonDto): Lesson {
        return Lesson(
            id = dto.id,
            subjectId = dto.subjectId,
            subjectTitle = dto.subjectTitle ?: "",
            teacherId = dto.teacherId,
            teacherFullName = dto.teacherFullName ?: "",
            cabinetId = dto.cabinetId,
            cabinetNumber = dto.cabinetNumber ?: "",
            buildingName = dto.buildingName ?: "",
            groupId = dto.groupId,
            groupName=dto.groupName ?: "",
            timeSlotId = dto.timeSlotId,
            weekTypeId = dto.weekTypeId,
            weekTypeName = dto.weekTypeName,
            dayOfWeekId = dto.dayOfWeekId,
            subgroup = dto.subgroup

        )
    }


    // Маппинг списка ResponseLessonDto → List<Lesson>
    fun mapList(dtos: List<ResponseLessonDto>?): List<Lesson> =
        dtos?.map { map(it) } ?: emptyList()

    fun mapStructured(dto: StructuredLessonDto): StructuredSlot {
        val lessons = mapList(dto.lessons)
        return StructuredSlot(
            timeSlotDisplay = dto.timeSlotDisplay ?: "",
            lessons = lessons
        )
    }


    fun mapStructuredList(dtos: List<StructuredLessonDto>?): List<StructuredSlot> =
        dtos?.map { mapStructured(it) } ?: emptyList()

}

