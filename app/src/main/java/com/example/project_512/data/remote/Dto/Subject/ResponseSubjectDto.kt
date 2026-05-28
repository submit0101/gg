package com.example.project_512.data.remote.Dto.Subject

import com.google.gson.annotations.SerializedName

data class ResponseSubjectDto (
    @SerializedName("id") val id :Int,
    @SerializedName("title") val title :String,
)