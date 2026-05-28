package com.example.project_512.domain.usecase.schedule
import com.example.project_512.domain.model.ConflictResult
import com.example.project_512.domain.repository.IScheduleRepository
class CheckConflictUseCase(private val repository: IScheduleRepository) {
    suspend fun execute(lessonId: Int, dayId: Int, timeId: Int): ConflictResult {
        return repository.checkConflict(lessonId, dayId, timeId)
    }
}