package com.example.project_512.domain.usecase.cabinet

import com.example.project_512.domain.repository.ICabinetRepository

class GetCabinetsUseCase(private val repository: ICabinetRepository) {
    suspend fun execute() = repository.getCabinets()
}
