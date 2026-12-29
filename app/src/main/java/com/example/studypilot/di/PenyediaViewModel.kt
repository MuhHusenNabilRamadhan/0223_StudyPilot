package com.example.studypilot.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studypilot.ui.fitur.ai.viewmodel.ContextualAIViewModel
import com.example.studypilot.ui.fitur.ai.viewmodel.RuleBasedAIViewModel
import com.example.studypilot.ui.fitur.auth.viewmodel.LoginViewModel
import com.example.studypilot.ui.fitur.auth.viewmodel.OnboardingViewModel
import com.example.studypilot.ui.fitur.auth.viewmodel.RegisterViewModel
import com.example.studypilot.ui.fitur.auth.viewmodel.SplashViewModel
import com.example.studypilot.ui.fitur.dashboard.viewmodel.DashboardViewModel
import com.example.studypilot.ui.fitur.latihan.viewmodel.HasilViewModel
import com.example.studypilot.ui.fitur.latihan.viewmodel.MulaiViewModel
import com.example.studypilot.ui.fitur.latihan.viewmodel.PracticeViewModel
import com.example.studypilot.ui.fitur.latihan.viewmodel.QuizViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.DetailMateriViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.EditMateriViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.EntryMateriViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.FormMataKuliahViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.FormTopikViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.MateriViewModel
import com.example.studypilot.ui.fitur.profil.viewmodel.ProfilViewModel
import com.example.studypilot.ui.fitur.riwayat.viewmodel.RiwayatViewModel

object PenyediaViewModel {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        // ==================== AUTH ====================
        initializer {
            SplashViewModel(
                repositoryAuth = aplikasiStudyPilot().container.repositoryAuth,
                sessionManager = aplikasiStudyPilot().container.sessionManager
            )
        }

        initializer {
            OnboardingViewModel(
                sessionManager = aplikasiStudyPilot().container.sessionManager
            )
        }

        initializer {
            LoginViewModel(
                repositoryAuth = aplikasiStudyPilot().container.repositoryAuth
            )
        }

        initializer {
            RegisterViewModel(
                repositoryAuth = aplikasiStudyPilot().container.repositoryAuth
            )
        }

        // ==================== DASHBOARD ====================
        initializer {
            DashboardViewModel(
                repositoryDashboard = aplikasiStudyPilot().container.repositoryDashboard
            )
        }

        // ==================== MATERI ====================
        initializer {
            MateriViewModel(
                repositoryMataKuliah = aplikasiStudyPilot().container.repositoryMataKuliah,
                repositoryTopik = aplikasiStudyPilot().container.repositoryTopik,
                repositoryMateri = aplikasiStudyPilot().container.repositoryMateri
            )
        }

        initializer {
            FormMataKuliahViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = aplikasiStudyPilot().container.repositoryMataKuliah
            )
        }

        initializer {
            FormTopikViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryMataKuliah = aplikasiStudyPilot().container.repositoryMataKuliah,
                repositoryTopik = aplikasiStudyPilot().container.repositoryTopik
            )
        }

        initializer {
            DetailMateriViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryMateri = aplikasiStudyPilot().container.repositoryMateri
            )
        }

        initializer {
            EntryMateriViewModel(
                savedStateHandle = createSavedStateHandle(),
                appContext = aplikasiStudyPilot().applicationContext,
                repositoryMataKuliah = aplikasiStudyPilot().container.repositoryMataKuliah,
                repositoryTopik = aplikasiStudyPilot().container.repositoryTopik,
                repositoryMateri = aplikasiStudyPilot().container.repositoryMateri
            )
        }

        initializer {
            EditMateriViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryMateri = aplikasiStudyPilot().container.repositoryMateri
            )
        }

        // ==================== LATIHAN ====================
        initializer {
            HasilViewModel(
                repository = aplikasiStudyPilot().container.repositoryQuiz
            )
        }

        // ==================== RIWAYAT & PROFIL ====================
        initializer {
            RiwayatViewModel(
                repositoryDashboard = aplikasiStudyPilot().container.repositoryDashboard
            )
        }

        initializer {
            ProfilViewModel(
                repositoryAuth = aplikasiStudyPilot().container.repositoryAuth,
                sessionManager = aplikasiStudyPilot().container.sessionManager
            )
        }
    }

    // ==================== FACTORY DINAMIS ====================

    fun ruleBasedAIFactory(
        initialConversationId: Int? = null
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            RuleBasedAIViewModel(
                repositoryAI = aplikasiStudyPilot().container.repositoryAI,
                initialConversationId = initialConversationId
            )
        }
    }

    fun contextualAIFactory(
        materiId: Int,
        judulMateri: String
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ContextualAIViewModel(
                materiId = materiId,
                judulMateri = judulMateri,
                repositoryAI = aplikasiStudyPilot().container.repositoryAI
            )
        }
    }

    fun mulaiFactory(
        materialId: Int?,
        topicId: Int?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            MulaiViewModel(
                materialId = materialId,
                topicId = topicId
            )
        }
    }

    fun practiceFactory(
        materialId: Int?,
        topicId: Int?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            PracticeViewModel(
                materialId = materialId,
                topicId = topicId,
                repository = aplikasiStudyPilot().container.repositoryPractice
            )
        }
    }

    fun quizFactory(
        materialId: Int?,
        topicId: Int?
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            QuizViewModel(
                materialId = materialId,
                topicId = topicId,
                repository = aplikasiStudyPilot().container.repositoryQuiz
            )
        }
    }

    fun hasilFactory(
        quizId: Int? = null,
        evaluationId: Int? = null
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HasilViewModel(
                repository = aplikasiStudyPilot().container.repositoryQuiz
            )
        }
    }
}

fun CreationExtras.aplikasiStudyPilot(): AplikasiStudyPilot =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiStudyPilot)