package com.example.project_512.data.remote
import CreateTeacherDto
import DynamicReportFilterDto
import DynamicReportResultDto
import MethodicalWindowReportDto
import ResponseTeacherDto
import UpdateTeacherDto
import com.example.project_512.data.remote.Dto.Building.CreateBuildingDto
import com.example.project_512.data.remote.Dto.Building.ResponseBuildingDto
import com.example.project_512.data.remote.Dto.Building.UpdateBuildingDto
import com.example.project_512.data.remote.Dto.Cabinet.CreateCabinetDto
import com.example.project_512.data.remote.Dto.Cabinet.ResponseCabinetDto
import com.example.project_512.data.remote.Dto.Cabinet.UpdateCabinetDto
import com.example.project_512.data.remote.Dto.Group.CreateGroupDto
import com.example.project_512.data.remote.Dto.Group.ResponseGroupDto
import com.example.project_512.data.remote.Dto.Group.UpdateGroupDto
import com.example.project_512.data.remote.Dto.Lesson.ConflictCheckResultDto
import com.example.project_512.data.remote.Dto.Lesson.CreateLessonDto
import com.example.project_512.data.remote.Dto.Lesson.ResponseLessonDto
import com.example.project_512.data.remote.Dto.Lesson.UpdateLessonDto
import com.example.project_512.data.remote.Dto.Subject.CreateSubjectDto
import com.example.project_512.data.remote.Dto.Subject.ResponseSubjectDto
import com.example.project_512.data.remote.Dto.Subject.UpdateSubjectDto
import com.example.project_512.data.remote.Dto.TimeSlot.CreateTimeSlotDto
import com.example.project_512.data.remote.Dto.TimeSlot.ResponseTimeSlotDto
import com.example.project_512.data.remote.Dto.TimeSlot.UpdateTimeSlotDto
import com.example.project_512.data.remote.Dto.WeekDay.ResponseWeekDayDto
import com.example.project_512.data.remote.Dto.WeekType.CreateWeekTypeDto
import com.example.project_512.data.remote.Dto.WeekType.ResponseWeekTypeDto
import com.example.project_512.data.remote.Dto.WeekType.UpdateWeekTypeDto
import com.example.project_512.data.remote.Dto.report.CabinetUsageReportDto
import com.example.project_512.data.remote.Dto.report.GroupUsageReportDto
import com.example.project_512.data.remote.Dto.report.ScheduleReportDto
import com.example.project_512.data.remote.Dto.report.TeacherUsageReportDto
import com.example.project_512.data.remote.dto.lesson.ScheduleResponseDto
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("api/subject/all")
    suspend fun getSubject(): List<ResponseSubjectDto>

    @GET("api/subject/{id}")
    suspend fun getSubjectById(@Path("id") id: Int): ResponseSubjectDto

    @POST("api/subject")
    suspend fun createSubject(@Body dto: CreateSubjectDto): Response<Unit>

    @PUT("api/subject/{id}")
    suspend fun updateSubject(
        @Path("id") id: Int,
        @Body dto: UpdateSubjectDto
    ): Response<Unit>
    @DELETE("api/subject/{id}")
    suspend fun deleteSubject(@Path("id") id: Int): Response<Unit>

    @GET("api/building/all")
    suspend fun getBuildings(): List<ResponseBuildingDto>

    @GET("api/building/{id}")
    suspend fun getBuildingById(@Path("id") id: Int): ResponseBuildingDto

    @POST("api/building")
    suspend fun createBuilding(@Body dto: CreateBuildingDto): Response<Unit>

    @PUT("api/building/{id}")
    suspend fun updateBuilding(
        @Path("id") id: Int,
        @Body dto: UpdateBuildingDto
    ): Response<Unit>

    @DELETE("api/building/{id}")
    suspend fun deleteBuilding(@Path("id") id: Int): Response<Unit>

    @GET("api/group/all")
    suspend fun getGroups(): List<ResponseGroupDto>

    @GET("api/group/{id}")
    suspend fun getGroupById(@Path("id") id: Int): ResponseGroupDto

    @POST("api/group")
    suspend fun createGroup(@Body dto: CreateGroupDto): Response<Unit>

    @PUT("api/group/{id}")
    suspend fun updateGroup(
        @Path("id") id: Int,
        @Body dto: UpdateGroupDto
    ): Response<Unit>

    @DELETE("api/group/{id}")
    suspend fun deleteGroup(@Path("id") id: Int): Response<Unit>
    @GET("api/TimeSlot/all")
    suspend fun getTimeSlots(): List<ResponseTimeSlotDto>

    @GET("api/TimeSlot/{id}")
    suspend fun getTimeSlotById(@Path("id") id: Int): ResponseTimeSlotDto

    @POST("api/TimeSlot")
    suspend fun createTimeSlot(@Body dto: CreateTimeSlotDto): Response<Unit>

    @PUT("api/TimeSlot/{id}")
    suspend fun updateTimeSlot(
        @Path("id") id: Int,
        @Body dto: UpdateTimeSlotDto
    ): Response<Unit>

    @DELETE("api/TimeSlot/{id}")
    suspend fun deleteTimeSlot(@Path("id") id: Int): Response<Unit>

    @GET("api/weektype/all")
    suspend fun getWeekTypes(): List<ResponseWeekTypeDto>

    @GET("api/weektype/{id}")
    suspend fun getWeekTypeById(@Path("id") id: Int): ResponseWeekTypeDto

    @POST("api/weektype")
    suspend fun createWeekType(@Body dto: CreateWeekTypeDto): Response<Unit>

    @PUT("api/weektype/{id}")
    suspend fun updateWeekType(
        @Path("id") id: Int,
        @Body dto: UpdateWeekTypeDto
    ): Response<Unit>

    @DELETE("api/weektype/{id}")
    suspend fun deleteWeekType(@Path("id") id: Int): Response<Unit>
    @GET("api/WeekDay/short")
    suspend fun getWeekDaysShort(): List<ResponseWeekDayDto>

    @GET("api/teacher/all")
    suspend fun getTeachers(): List<ResponseTeacherDto>

    @GET("api/teacher/{id}")
    suspend fun getTeacherById(@Path("id") id: Int): ResponseTeacherDto

    @POST("api/teacher")
    suspend fun createTeacher(@Body dto: CreateTeacherDto): Response<Unit>

    @PUT("api/teacher/{id}")
    suspend fun updateTeacher(
        @Path("id") id: Int,
        @Body dto: UpdateTeacherDto
    ): Response<Unit>

    @DELETE("api/teacher/{id}")
    suspend fun deleteTeacher(@Path("id") id: Int): Response<Unit>

    @GET("api/cabinet/all")
    suspend fun getCabinets(): List<ResponseCabinetDto>


    @GET("api/cabinet/{id}")
    suspend fun getCabinetById(@Path("id") id: Int): ResponseCabinetDto


    @POST("api/cabinet")
    suspend fun createCabinet(@Body dto: CreateCabinetDto): Response<Unit>


    @PUT("api/cabinet/{id}")
    suspend fun updateCabinet(@Path("id") id: Int, @Body dto: UpdateCabinetDto): Response<Unit>


    @DELETE("api/cabinet/{id}")
    suspend fun deleteCabinet(@Path("id") id: Int): Response<Unit>
    @GET("api/Teacher/search")
    suspend fun searchTeachers(
        @Query("search") search: String? = null,
        @Query("positionId") positionId: Int? = null
    ): List<ResponseTeacherDto>
    @GET("api/cabinet/search")
    suspend fun searchCabinets(
        @Query("searchTerm") searchTerm: String? = null,
        @Query("buildingNumber") buildingNumber: Int? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("descending") descending: Boolean = false
    ): List<ResponseCabinetDto>
    @GET("api/lesson/group/{groupId}/structured")
    suspend fun getStructuredSchedule(@Path("groupId") groupId: Int): ScheduleResponseDto
    @POST("api/lesson")
    suspend fun createLesson(@Body dto: CreateLessonDto): Response<ResponseLessonDto>

    @PUT("api/lesson/{id}")
    suspend fun updateLesson(
        @Path("id") id: Int,
        @Body dto: UpdateLessonDto
    ): Response<ResponseLessonDto>
    @DELETE("api/lesson/{id}")
    suspend fun deleteLesson(@Path("id") id: Int): Response<Unit>
    @GET("api/lesson/teacher/{teacherId}/structured")
    suspend fun getTeacherStructuredSchedule(
        @Path("teacherId") teacherId: Int
    ): ScheduleResponseDto
    @GET("api/Lesson/check-conflict")
    suspend fun checkConflict(
        @Query("lessonId") lessonId: Int,
        @Query("targetDayId") targetDayId: Int,
        @Query("targetTimeId") targetTimeId: Int
    ): ConflictCheckResultDto

    @GET("api/lesson/available")
    suspend fun getAvailableCabinets(
        @Query("day") dayOfWeek: Int,
        @Query("timeslot") timeSlotId: Int,
        @Query("weektype") weekTypeId: Int,
        @Query("buildingId") buildingId: Int? = null
    ): List<ResponseCabinetDto>
    @GET("api/Report/cabinet-usage")
    suspend fun getCabinetUsageReport(
        @Query("buildingId") buildingId: Int?,
        @Query("weekTypeId") weekTypeId: Int?,
        @Query("dayOfWeekId") dayOfWeekId: Int?
    ): List<CabinetUsageReportDto>


    @GET("api/Report/cabinet/{cabinetId}/schedule")
    suspend fun getCabinetScheduleReport(
        @Path("cabinetId") cabinetId: Int,
        @Query("weekTypeId") weekTypeId: Int
    ): List<ScheduleReportDto>


    @GET("api/report/teacher-usage")
    suspend fun getTeacherUsageReport(
        @Query("weekTypeId") weekTypeId: Int?,
        @Query("dayOfWeekId") dayOfWeekId: Int?
    ): List<TeacherUsageReportDto>


    @GET("api/report/teacher/{teacherId}/schedule")
    suspend fun getTeacherScheduleReport(
        @Path("teacherId") teacherId: Int,
        @Query("weekTypeId") weekTypeId: Int
    ): List<ScheduleReportDto>


    @GET("api/report/group-usage")
    suspend fun getGroupUsageReport(
        @Query("DayOfWeekId") dayOfWeekId: Int?,
        @Query("WeekTypeId") weekTypeId: Int?
    ): List<GroupUsageReportDto>
    @PUT("api/lesson/batch")
    suspend fun updateLessonsBatch(
        @Body dtos: List<UpdateLessonDto>
    ): Response<Unit>

    @POST("api/report/crosstab")
    suspend fun getCrossTabReport(
        @Body filter: DynamicReportFilterDto
    ): DynamicReportResultDto

    @GET("api/report/methodical-windows")
    suspend fun getMethodicalWindows(
        @Query("teacherIds") teacherIds: List<Int>,
        @Query("weekTypeId") weekTypeId: Int
    ): MethodicalWindowReportDto
}
