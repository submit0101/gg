package com.example.project_512.data.remote.Dto.Lesson
import com.google.gson.annotations.SerializedName
data class ConflictCheckResultDto(
    @SerializedName("isWeekConflict")
    val isWeekConflict: Boolean,

    @SerializedName("isTeacherBusy")
    val isTeacherBusy: Boolean,

    @SerializedName("isCabinetBusy")
    val isCabinetBusy: Boolean
)