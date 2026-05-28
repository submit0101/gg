package com.example.project_512.domain.usecase.schedule

import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Schedule
import com.example.project_512.domain.repository.IScheduleRepository

class GetScheduleUseCase(private val repository: IScheduleRepository) {
    suspend fun execute(groupId: Int): Schedule {
        return repository.getSchedule(groupId)
    }
}