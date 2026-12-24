package com.jarvis.topper

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point for JARVIS: Project Topper 2.0.
 * Initializes Hilt dependency injection.
 */
@HiltAndroidApp
class JarvisApp : Application() {

    override fun onCreate() {
        super.onCreate()
    }
}
