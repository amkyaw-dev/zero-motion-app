package com.motion.app

import android.app.Application
import com.motion.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class MotionApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (GlobalContext.getOrNull() != null) return
        startKoin {
            androidLogger()
            androidContext(this@MotionApp)
            modules(appModule)
        }
    }
}