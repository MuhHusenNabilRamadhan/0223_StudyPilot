package com.example.studypilot.ui.fitur.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.local.SessionManager
import com.example.studypilot.data.repositori.RepositoryAuth
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Loading : SplashDestination
    data object Onboarding : SplashDestination
    data object Login : SplashDestination
    data object Dashboard : SplashDestination
}

class SplashViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _destination =
        MutableStateFlow<SplashDestination>(SplashDestination.Loading)

    val destination: StateFlow<SplashDestination> =
        _destination.asStateFlow()

    init {
        periksaSesi()
    }

    private fun periksaSesi() {
        viewModelScope.launch {
            val (adaSesi, onboardingSelesai) = coroutineScope {
                val delayMinimal = async { delay(900L) }
                val cekSesi = async {
                    sessionManager.initialize()
                    val aktif = repositoryAuth.hasActiveSession()
                    val onboarding = if (aktif) true else sessionManager.isOnboardingDone()
                    aktif to onboarding
                }
                val hasil = cekSesi.await()
                delayMinimal.await()
                hasil
            }

            _destination.value = when {
                adaSesi -> SplashDestination.Dashboard
                onboardingSelesai -> SplashDestination.Login
                else -> SplashDestination.Onboarding
            }
        }
    }
}