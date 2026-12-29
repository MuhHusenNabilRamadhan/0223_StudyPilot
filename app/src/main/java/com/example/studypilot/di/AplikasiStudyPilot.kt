package com.example.studypilot.di

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AplikasiStudyPilot : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = ContainerApp(this)

        // Warm-up token cache di background thread agar request awal tidak menunggu disk/Keystore.
        appScope.launch {
            container.sessionManager.initialize()
        }
    }
}