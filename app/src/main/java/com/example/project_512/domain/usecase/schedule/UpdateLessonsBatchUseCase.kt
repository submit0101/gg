package com.example.project_512.domain.usecase.schedule

import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.repository.IScheduleRepository

class UpdateLessonsBatchUseCase(
    private val repository: IScheduleRepository
) {
    suspend operator fun invoke(dtos: List<UpdateLessonDto>) {
        repository.updateLessonsBatch(dtos)
    }
}