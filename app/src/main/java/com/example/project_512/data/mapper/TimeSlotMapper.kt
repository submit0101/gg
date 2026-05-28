// data/mapper/TimeSlotMapper.kt
package com.example.project_512.data.mapper

import com.example.project_512.data.remote.Dto.TimeSlot.ResponseTimeSlotDto
import com.example.project_512.domain.model.TimeSlot
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object TimeSlotMapper {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    private val shortTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun map(dto: ResponseTimeSlotDto): TimeSlot {
        return TimeSlot(
            id = dto.id,
            slotNumber = dto.slotNumber,
            startTime = parseTime(dto.startTime),
            endTime = parseTime(dto.endTime)
        )
    }

    private fun parseTime(timeString: String): LocalTime {
        return try {
            // Пробуем разные форматы времени
            LocalTime.parse(timeString, timeFormatter)
        } catch (e: Exception) {
            try {
                LocalTime.parse(timeString, shortTimeFormatter)
            } catch (e2: Exception) {
                LocalTime.parse(timeString) // Последняя попытка
            }
        }
    }

    fun mapList(dtos: List<ResponseTimeSlotDto>): List<TimeSlot> {
        return dtos.map { map(it) }
    }

    // Функции для преобразования LocalTime в строку (для отправки на сервер)
    fun formatTime(time: LocalTime): String {
        return time.format(timeFormatter)
    }
}