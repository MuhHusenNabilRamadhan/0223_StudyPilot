package com.example.studypilot.di

import android.content.Context
import com.example.studypilot.data.local.SessionManager
import com.example.studypilot.data.remote.ApiConfig
import com.example.studypilot.data.remote.AuthInterceptor
import com.example.studypilot.data.remote.service.*
import com.example.studypilot.data.repositori.*
import okhttp3.Interceptor
import retrofit2.Retrofit

class ContainerApp(context: Context) {

    private val appContext = context.applicationContext

    // LOCAL
    val sessionManager: SessionManager by lazy {
        SessionManager(appContext)
    }

    // NETWORK
    private val authInterceptor: Interceptor by lazy {
        AuthInterceptor(sessionManager)
    }

    private val okHttpClient by lazy {
        ApiConfig.createOkHttpClient(
            interceptors = listOf(authInterceptor)
        )
    }

    private val retrofit: Retrofit by lazy {
        ApiConfig.createRetrofit(okHttpClient)
    }

    // SERVICE API
    val serviceAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    val serviceMataKuliah: ServiceApiMataKuliah by lazy {
        retrofit.create(ServiceApiMataKuliah::class.java)
    }

    val serviceTopik: ServiceApiTopik by lazy {
        retrofit.create(ServiceApiTopik::class.java)
    }

    val serviceMateri: ServiceApiMateri by lazy {
        retrofit.create(ServiceApiMateri::class.java)
    }

    val serviceDashboard: ServiceApiDashboard by lazy {
        retrofit.create(ServiceApiDashboard::class.java)
    }

    val serviceRuleBasedAI: ServiceApiRuleBasedAI by lazy {
        retrofit.create(ServiceApiRuleBasedAI::class.java)
    }

    val serviceContextualAI: ServiceApiContextualAI by lazy {
        retrofit.create(ServiceApiContextualAI::class.java)
    }

    val servicePractice: ServiceApiPractice by lazy {
        retrofit.create(ServiceApiPractice::class.java)
    }

    val serviceQuiz: ServiceApiQuiz by lazy {
        retrofit.create(ServiceApiQuiz::class.java)
    }

    // REPOSITORY
    val repositoryAuth: RepositoryAuth by lazy {
        RepositoryAuth(serviceAuth, sessionManager)
    }

    val repositoryMataKuliah: RepositoryMataKuliah by lazy {
        RepositoryMataKuliah(serviceMataKuliah)
    }

    val repositoryTopik: RepositoryTopik by lazy {
        RepositoryTopik(serviceTopik)
    }

    val repositoryMateri: RepositoryMateri by lazy {
        RepositoryMateri(serviceMateri)
    }

    val repositoryDashboard: RepositoryDashboard by lazy {
        RepositoryDashboard(serviceDashboard)
    }

    val repositoryAI: RepositoryAI by lazy {
        RepositoryAI(serviceRuleBasedAI, serviceContextualAI)
    }

    val repositoryPractice: RepositoryPractice by lazy {
        RepositoryPractice(servicePractice)
    }

    val repositoryQuiz: RepositoryQuiz by lazy {
        RepositoryQuiz(serviceQuiz)
    }
}