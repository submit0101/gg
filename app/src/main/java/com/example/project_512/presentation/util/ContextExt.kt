package com.example.project_512.presentation.util
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

// Расширение, которое находит Activity из любого Context
fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}