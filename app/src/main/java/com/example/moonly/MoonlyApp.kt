package com.example.moonly

import android.app.Application
import com.example.moonly.data.AppContainer

class MoonlyApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}