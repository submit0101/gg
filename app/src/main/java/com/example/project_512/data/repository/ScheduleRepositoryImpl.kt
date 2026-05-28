package com.example.project_512.data.repository

import android.util.Log
import com.example.project_512.data.mapper.CabinetMapper
import com.example.project_512.data.mapper.LessonMapper
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.data.remote.dto.lesson.ScheduleResponseDto
import com.example.project_512.domain.model.Cabinet
import com.example.project_512.domain.model.ConflictResult
import com.example.project_512.domain.model.Lesson
import com.example.project_512.domain.model.Schedule
import com.example.project_512.domain.model.StructuredSlot
import com.example.project_512.domain.model.TimeSlot
import com.example.project_512.domain.repository.IScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalTime

private const val TAG = "ScheduleRepo"

class ScheduleRepositoryImpl(
    private val api: ApiService,
) : IScheduleRepository {


    override suspend fun getSchedule(groupId: Int): Schedule = withContext(Dispatchers.IO) {
        Log.d(TAG, "Загружаем расписание для группы $groupId")

        val dto: ScheduleResponseDto = try {
            api.getStructuredSchedule(groupId)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка API при получении расписания для группы $groupId", e)
            throw e
        }


        val timeSlots = dto.timeSlots?.map { ts ->
            TimeSlot(
                id = ts.id,
                startTime = LocalTime.parse(ts.startTime),
                endTime = LocalTime.parse(ts.endTime),
                slotNumber = ts.slotNumber
            )
        } ?: emptyList()


        val scheduleMapped = mutableMapOf<Int, List<StructuredSlot>>()
        dto.schedule?.forEach { (dayKeyString, structuredListDto) ->
            val dayKeyInt = dayKeyString.toIntOrNull() ?: return@forEach

            val dayLessons = LessonMapper.mapStructuredList(structuredListDto)
            scheduleMapped[dayKeyInt] = dayLessons
        }

        return@withContext Schedule(timeSlots, scheduleMapped)
    }


    override suspend fun createLesson(dto: CreateLessonDto): Lesson {
        return withContext(Dispatchers.IO) {
            val response = api.createLesson(dto)
            if (response.isSuccessful && response.body() != null) {
                LessonMapper.map(response.body()!!)
            } else {
                throw Exception("Ошибка создания пары: ${response.code()} ${response.message()}")
            }
        }
    }


    override suspend fun updateLesson(dto: UpdateLessonDto): Lesson {
        return withContext(Dispatchers.IO) {
            val response = api.updateLesson(dto.Id, dto)
            if (response.isSuccessful && response.body() != null) {
                LessonMapper.map(response.body()!!)
            } else {
                throw Exception("Ошибка обновления пары: ${response.code()} ${response.message()}")
            }
        }
    }


    override suspend fun deleteLesson(id: Int) {
        return withContext(Dispatchers.IO) {
            val response = api.deleteLesson(id)
            if (!response.isSuccessful) {
                throw Exception("Ошибка удаления пары: ${response.code()} ${response.message()}")
            }
        }
    }
    override suspend fun getTeacherSchedule(teacherId: Int): Schedule = withContext(Dispatchers.IO) {
        Log.d(TAG, "Загружаем расписание для преподавателя $teacherId")

        val dto: ScheduleResponseDto = try {
            api.getTeacherStructuredSchedule(teacherId)
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка API при получении расписания преподавателя $teacherId", e)
            throw e
        }

        // ТОТ ЖЕ САМЫЙ МАППИНГ, что и для группы!
        val timeSlots = dto.timeSlots?.map { ts ->
            TimeSlot(
                id = ts.id,
                startTime = LocalTime.parse(ts.startTime),
                endTime = LocalTime.parse(ts.endTime),
                slotNumber = ts.slotNumber
            )
        } ?: emptyList()

        val scheduleMapped = mutableMapOf<Int, List<StructuredSlot>>()
        dto.schedule?.forEach { (dayKeyString, structuredListDto) ->
            val dayKeyInt = dayKeyString.toIntOrNull() ?: return@forEach
            val dayLessons = LessonMapper.mapStructuredList(structuredListDto)
            scheduleMapped[dayKeyInt] = dayLessons
        }

        return@withContext Schedule(timeSlots, scheduleMapped)
    }
    override suspend fun checkConflict(lessonId: Int, dayId: Int, timeId: Int): ConflictResult {
        return try {
            val dto = api.checkConflict(lessonId, dayId, timeId)
            val messages = mutableListOf<String>()
            if (dto.isWeekConflict) messages.add("Группа занята")
            if (dto.isTeacherBusy) messages.add("Преподаватель занят")
            if (dto.isCabinetBusy) messages.add("Кабинет занят")

            ConflictResult(
                hasConflict = messages.isNotEmpty(),
                message = if (messages.isNotEmpty()) messages.joinToString("\n") else null
            )
        } catch (e: Exception) {

            ConflictResult(false, null)
        }
    }
    override suspend fun getAvailableCabinets(day: Int, slot: Int, weekType: Int, buildingId: Int?): List<Cabinet> {
        return try {
            val dtoList = api.getAvailableCabinets(day, slot, weekType, buildingId)
            CabinetMapper.mapList(dtoList)
        } catch (e: Exception) {
            throw e
        }
    }
    override suspend fun updateLessonsBatch(dtos: List<UpdateLessonDto>) {
        try {
            val response = api.updateLessonsBatch(dtos)
            if (!response.isSuccessful) {
                // Если сервер ответил 409 Conflict, вытаскиваем сообщение
                if (response.code() == 409) {
                    throw Exception("Слот уже занят другой парой (Конфликт)")
                }
                throw Exception("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            throw e
        }
    }
}
