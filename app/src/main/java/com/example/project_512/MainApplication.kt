package com.example.project_512

import android.app.Application
import com.example.project_512.di.AppContainer

class MainApplication : Application() {
    lateinit var appContainer: AppContainer
    override fun onCreate() {
        super.onCreate()
        appContainer=AppContainer(this)
    }
}