package com.shakify.app

import android.app.Application
import com.shakify.app.di.AppContainer

class ShakifyApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    fun reloadContainer() {
        container = AppContainer(this)
    }
}
