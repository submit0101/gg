// Teacher.kt
package com.example.project_512.domain.model

data class Teacher(
    val id: Int,
    val firstName: String,
    val middleName: String?,
    val lastName: String,
    val fullName: String
)