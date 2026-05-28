package com.example.project_512.di

import android.content.Context
import com.example.project_512.data.mapper.*
import com.example.project_512.data.remote.ApiService
import com.example.project_512.data.repository.*
import com.example.project_512.domain.repository.IScheduleRepository
import com.example.project_512.domain.usecase.building.*
import com.example.project_512.domain.usecase.cabinet.*
import com.example.project_512.domain.usecase.group.*
import com.example.project_512.domain.usecase.report.*
import com.example.project_512.domain.usecase.schedule.*
import com.example.project_512.domain.usecase.subject.*
import com.example.project_512.domain.usecase.teacher.*
import com.example.project_512.domain.usecase.timeslot.*
import com.example.project_512.domain.usecase.weekday.*
import com.example.project_512.domain.usecase.weektype.*
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(private val context: Context) {

    private val okHttpClient = OkHttpClient.Builder()
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("http://192.168.1.114:5062")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(ApiService::class.java)

    private val subjectRepository = SubjectRepositoryImpl(apiService, SubjectMapper)
    val getSubjectsUseCase = GetSubjectsUseCase(subjectRepository)
    val createSubjectUseCase = CreateSubjectUseCase(subjectRepository)
    val updateSubjectUseCase = UpdateSubjectUseCase(subjectRepository)
    val deleteSubjectUseCase = DeleteSubjectUseCase(subjectRepository)


    private val buildingRepository = BuildingRepositoryImpl(apiService, BuildingMapper)
    val getBuildingsUseCase = GetBuildingsUseCase(buildingRepository)
    val createBuildingUseCase = CreateBuildingUseCase(buildingRepository)
    val updateBuildingUseCase = UpdateBuildingUseCase(buildingRepository)
    val deleteBuildingUseCase = DeleteBuildingUseCase(buildingRepository)

    private val groupRepository = GroupRepositoryImpl(apiService, GroupMapper)
    val getGroupsUseCase = GetGroupsUseCase(groupRepository)
    val createGroupUseCase = CreateGroupUseCase(groupRepository)
    val updateGroupUseCase = UpdateGroupUseCase(groupRepository)
    val deleteGroupUseCase = DeleteGroupUseCase(groupRepository)

    private val timeSlotRepository = TimeSlotRepositoryImpl(apiService, TimeSlotMapper)
    val getTimeSlotsUseCase = GetTimeSlotsUseCase(timeSlotRepository)
    val createTimeSlotUseCase = CreateTimeSlotUseCase(timeSlotRepository)
    val updateTimeSlotUseCase = UpdateTimeSlotUseCase(timeSlotRepository)
    val deleteTimeSlotUseCase = DeleteTimeSlotUseCase(timeSlotRepository)

    private val weekTypeRepository = WeekTypeRepositoryImpl(apiService, WeekTypeMapper)
    val getWeekTypesUseCase = GetWeekTypesUseCase(weekTypeRepository)
    val createWeekTypeUseCase = CreateWeekTypeUseCase(weekTypeRepository)
    val updateWeekTypeUseCase = UpdateWeekTypeUseCase(weekTypeRepository)
    val deleteWeekTypeUseCase = DeleteWeekTypeUseCase(weekTypeRepository)

    private val weekDayRepository = WeekDayRepositoryImpl(apiService, WeekDayMapper)
    val getWeekDaysShortUseCase = GetWeekDaysShortUseCase(weekDayRepository)

    private val teacherRepository = TeacherRepositoryImpl(apiService)
    val getTeachersUseCase = GetTeachersUseCase(teacherRepository)
    val getTeacherByIdUseCase = GetTeacherByIdUseCase(teacherRepository)
    val createTeacherUseCase = CreateTeacherUseCase(teacherRepository)
    val updateTeacherUseCase = UpdateTeacherUseCase(teacherRepository)
    val deleteTeacherUseCase = DeleteTeacherUseCase(teacherRepository)
    val searchTeachersUseCase = SearchTeachersUseCase(teacherRepository)

    private val cabinetRepository = CabinetRepositoryImpl(apiService, CabinetMapper)
    val getCabinetsUseCase = GetCabinetsUseCase(cabinetRepository)
    val createCabinetUseCase = CreateCabinetUseCase(cabinetRepository)
    val updateCabinetUseCase = UpdateCabinetUseCase(cabinetRepository)
    val deleteCabinetUseCase = DeleteCabinetUseCase(cabinetRepository)
    val searchCabinetsUseCase = SearchCabinetsUseCase(cabinetRepository)

    private val scheduleRepository: IScheduleRepository = ScheduleRepositoryImpl(apiService)
    val getAvailableCabinetsUseCase = GetAvailableCabinetsUseCase(scheduleRepository)
    val getScheduleUseCase = GetScheduleUseCase(scheduleRepository)
    val getTeacherScheduleUseCase = GetTeacherScheduleUseCase(scheduleRepository)
    val createLessonUseCase = CreateLessonUseCase(scheduleRepository)
    val updateLessonUseCase = UpdateLessonUseCase(scheduleRepository)
    val deleteLessonUseCase = DeleteLessonUseCase(scheduleRepository)
    val checkConflictUseCase = CheckConflictUseCase(scheduleRepository)
    val updateLessonsBatchUseCase = UpdateLessonsBatchUseCase(scheduleRepository)

    private val reportRepository = ReportRepositoryImpl(apiService)
    val getCabinetUsageReportUseCase = GetCabinetUsageReportUseCase(reportRepository)
    val getCabinetScheduleReportUseCase = GetCabinetScheduleReportUseCase(reportRepository)
    val getTeacherUsageReportUseCase = GetTeacherUsageReportUseCase(reportRepository)
    val getTeacherScheduleReportUseCase = GetTeacherScheduleReportUseCase(reportRepository)
    val getGroupUsageReportUseCase = GetGroupUsageReportUseCase(reportRepository)
    val getMethodicalWindowsUseCase = GetMethodicalWindowsUseCase(reportRepository)
    val getCrossTabReportUseCase = GetCrossTabReportUseCase(reportRepository)
}