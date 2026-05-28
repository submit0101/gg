package com.example.project_512.domain.usecase.report
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.repository.IScheduleRepository

class GetAvailableCabinetsUseCase(
    private val repository: IScheduleRepository
) {

    suspend operator fun invoke(
        dayOfWeekId: Int,
        timeSlotId: Int,
        weekTypeId: Int,
        buildingId: Int? = null
    ): List<Cabinet> {

        return repository.getAvailableCabinets(dayOfWeekId, timeSlotId, weekTypeId, buildingId)
    }
}