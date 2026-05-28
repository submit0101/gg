package com.example.project_512.data.remote.Dto.Subject

import com.google.gson.annotations.SerializedName

data class CreateSubjectDto (
    @SerializedName("title") val title :String,
)