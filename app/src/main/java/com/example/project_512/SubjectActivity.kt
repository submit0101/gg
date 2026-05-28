package com.example.project_512

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project_512.presentation.main.MainScreen
import com.example.project_512.presentation.report.ReportViewModel
import com.example.project_512.presentation.schedule.ScheduleViewModel
import com.example.project_512.ui.building.BuildingViewModel
import com.example.project_512.ui.cabinet.CabinetViewModel
import com.example.project_512.ui.group.GroupViewModel
import com.example.project_512.ui.subject.SubjectViewModel
import com.example.project_512.ui.teacher.TeacherViewModel
import com.example.project_512.ui.timeslot.TimeSlotViewModel
import com.example.project_512.ui.weektype.WeekTypeViewModel
import com.example.project_512.ui.theme.SmartScheduleTheme

class SubjectActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val appContainer = (application as MainApplication).appContainer

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemDark) }

            SmartScheduleTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "main_screen") {
                    composable("main_screen") {
                        val subjectViewModel: SubjectViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return SubjectViewModel(
                                    getSubjectsUseCase = appContainer.getSubjectsUseCase,
                                    createSubjectUseCase = appContainer.createSubjectUseCase,
                                    updateSubjectUseCase = appContainer.updateSubjectUseCase,
                                    deleteSubjectUseCase = appContainer.deleteSubjectUseCase
                                ) as T
                            }
                        })

                        val teacherViewModel: TeacherViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return TeacherViewModel(
                                    getTeachersUseCase = appContainer.getTeachersUseCase,
                                    createTeacherUseCase = appContainer.createTeacherUseCase,
                                    updateTeacherUseCase = appContainer.updateTeacherUseCase,
                                    deleteTeacherUseCase = appContainer.deleteTeacherUseCase,
                                    searchTeachersUseCase = appContainer.searchTeachersUseCase
                                ) as T
                            }
                        })



                        val buildingViewModel: BuildingViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return BuildingViewModel(
                                    getBuildingsUseCase = appContainer.getBuildingsUseCase,
                                    createBuildingUseCase = appContainer.createBuildingUseCase,
                                    updateBuildingUseCase = appContainer.updateBuildingUseCase,
                                    deleteBuildingUseCase = appContainer.deleteBuildingUseCase
                                ) as T
                            }
                        })

                        val cabinetViewModel: CabinetViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return CabinetViewModel(
                                    getCabinetsUseCase = appContainer.getCabinetsUseCase,
                                    getBuildingsUseCase = appContainer.getBuildingsUseCase,
                                    createCabinetUseCase = appContainer.createCabinetUseCase,
                                    updateCabinetUseCase = appContainer.updateCabinetUseCase,
                                    deleteCabinetUseCase = appContainer.deleteCabinetUseCase,
                                    searchCabinetsUseCase = appContainer.searchCabinetsUseCase
                                ) as T
                            }
                        })

                        val groupViewModel: GroupViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return GroupViewModel(
                                    getGroupsUseCase = appContainer.getGroupsUseCase,
                                    createGroupUseCase = appContainer.createGroupUseCase,
                                    updateGroupUseCase = appContainer.updateGroupUseCase,
                                    deleteGroupUseCase = appContainer.deleteGroupUseCase
                                ) as T
                            }
                        })

                        val timeSlotViewModel: TimeSlotViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return TimeSlotViewModel(
                                    getTimeSlotsUseCase = appContainer.getTimeSlotsUseCase,
                                    createTimeSlotUseCase = appContainer.createTimeSlotUseCase,
                                    updateTimeSlotUseCase = appContainer.updateTimeSlotUseCase,
                                    deleteTimeSlotUseCase = appContainer.deleteTimeSlotUseCase
                                ) as T
                            }
                        })

                        val weekTypeViewModel: WeekTypeViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return WeekTypeViewModel(
                                    getWeekTypesUseCase = appContainer.getWeekTypesUseCase,
                                    createWeekTypeUseCase = appContainer.createWeekTypeUseCase,
                                    updateWeekTypeUseCase = appContainer.updateWeekTypeUseCase,
                                    deleteWeekTypeUseCase = appContainer.deleteWeekTypeUseCase
                                ) as T
                            }
                        })

                        val scheduleViewModel: ScheduleViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return ScheduleViewModel(
                                    getScheduleUseCase = appContainer.getScheduleUseCase,
                                    createLessonUseCase = appContainer.createLessonUseCase,
                                    updateLessonUseCase = appContainer.updateLessonUseCase,
                                    deleteLessonUseCase = appContainer.deleteLessonUseCase,
                                    getTeacherScheduleUseCase = appContainer.getTeacherScheduleUseCase,
                                    checkConflictUseCase = appContainer.checkConflictUseCase,
                                    getGroupsUseCase = appContainer.getGroupsUseCase,
                                    getSubjectsUseCase = appContainer.getSubjectsUseCase,
                                    getTeachersUseCase = appContainer.getTeachersUseCase,
                                    getCabinetsUseCase = appContainer.getCabinetsUseCase,
                                    getTimeSlotsUseCase = appContainer.getTimeSlotsUseCase,
                                    getWeekTypesUseCase = appContainer.getWeekTypesUseCase,
                                    getAvailableCabinetsUseCase = appContainer.getAvailableCabinetsUseCase,
                                    updateLessonsBatchUseCase = appContainer.updateLessonsBatchUseCase
                                ) as T
                            }
                        })

                        val reportViewModel: ReportViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return ReportViewModel(
                                    getGroupUsageReportUseCase = appContainer.getGroupUsageReportUseCase,
                                    getTeacherUsageReportUseCase = appContainer.getTeacherUsageReportUseCase,
                                    getCabinetUsageReportUseCase = appContainer.getCabinetUsageReportUseCase,
                                    getTeacherScheduleReportUseCase = appContainer.getTeacherScheduleReportUseCase,
                                    getCabinetScheduleReportUseCase = appContainer.getCabinetScheduleReportUseCase,
                                    getAvailableCabinetsUseCase = appContainer.getAvailableCabinetsUseCase,
                                    getMethodicalWindowsUseCase = appContainer.getMethodicalWindowsUseCase,
                                    getCrossTabReportUseCase = appContainer.getCrossTabReportUseCase
                                ) as T
                            }
                        })

                        MainScreen(
                            subjectViewModel = subjectViewModel,
                            buildingViewModel = buildingViewModel,
                            groupViewModel = groupViewModel,
                            timeSlotViewModel = timeSlotViewModel,
                            weekTypeViewModel = weekTypeViewModel,
                            teacherViewModel = teacherViewModel,
                            cabinetViewModel = cabinetViewModel,
                            scheduleViewModel = scheduleViewModel,
                            reportViewModel = reportViewModel,
                            isDarkTheme = isDarkTheme,
                            onThemeChange = { isDarkTheme = it },
                            onLogoutClick = { }
                        )
                    }
                }
            }
        }
    }
}