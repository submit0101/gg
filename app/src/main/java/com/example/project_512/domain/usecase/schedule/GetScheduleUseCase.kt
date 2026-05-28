package com.example.project_512.domain.usecase.schedule
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Schedule
import com.example.project_512.domain.repository.IScheduleRepository
class UpdateLessonUseCase(private val repository: IScheduleRepository) {
    suspend fun execute(dto: UpdateLessonDto): Lesson {
        return repository.updateLesson(dto)
    }
}
