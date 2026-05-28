package com.example.project_512.domain.repository

import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.model.ConflictResult
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Schedule

interface IScheduleRepository {
    suspend fun getSchedule(groupId: Int): Schedule
    suspend fun createLesson(dto: CreateLessonDto): Lesson
    suspend fun updateLesson(dto: UpdateLessonDto): Lesson
    suspend fun deleteLesson(lessonId: Int)
    suspend fun getTeacherSchedule(teacherId: Int): Schedule
    suspend fun checkConflict(lessonId: Int, dayId: Int, timeId: Int): ConflictResult

    suspend fun getAvailableCabinets(day: Int, slot: Int, weekType: Int,buildingId: Int? = null): List<Cabinet>
    suspend fun updateLessonsBatch(dtos: List<UpdateLessonDto>)
}
