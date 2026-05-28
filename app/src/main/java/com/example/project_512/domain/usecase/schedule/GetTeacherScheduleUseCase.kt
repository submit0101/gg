package com.example.project_512.domain.usecase.schedule

import com.example.project_512.domain.model.Schedule
import com.example.project_512.domain.repository.IScheduleRepository

class GetTeacherScheduleUseCase(
    private val repository: IScheduleRepository
) {
    suspend operator fun invoke(teacherId: Int): Schedule {
        return repository.getTeacherSchedule(teacherId)
    }
}