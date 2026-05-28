package com.example.project_512.domain.usecase.schedule

import com.example.project_512.domain.repository.IScheduleRepository

class DeleteLessonUseCase(private val repository: IScheduleRepository) {
    suspend fun execute(lessonId: Int) {
        repository.deleteLesson(lessonId)
    }
}