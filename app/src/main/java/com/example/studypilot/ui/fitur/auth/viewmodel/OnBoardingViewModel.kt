package com.example.studypilot.ui.fitur.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.local.SessionManager
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    fun selesaikanOnboarding(onSelesai: () -> Unit = {}) {
        viewModelScope.launch {
            sessionManager.setOnboardingDone(true)
            onSelesai()
        }
    }
}