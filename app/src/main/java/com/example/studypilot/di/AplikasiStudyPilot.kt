
package com.example.studypilot.di

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AplikasiStudyPilot : Application() {

    lateinit var container: ContainerApp
        private set

    private val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        container = ContainerApp(this)

        applicationScope.launch {
            container.sessionManager.initialize()
        }
    }
}
