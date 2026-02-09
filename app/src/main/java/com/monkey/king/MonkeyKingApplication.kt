package com.monkey.king

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MonkeyKingApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: MonkeyKingApplication
            private set
    }
}
