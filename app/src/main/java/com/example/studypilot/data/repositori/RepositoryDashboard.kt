package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiDashboard
import com.example.studypilot.domain.repositori.DashboardRepository

class RepositoryDashboard(
    private val service: ServiceApiDashboard
) : BaseRepository(), DashboardRepository {

    override suspend fun getDashboard() =
        safeApiCall { service.getDashboard() }

    override suspend fun getRecommendations() =
        safeApiCall { service.getRecommendations() }

    override suspend fun getLearningProgress() =
        safeApiCall { service.getLearningProgress() }

    override suspend fun getLearningHistory() =
        safeApiCall { service.getLearningHistory() }

    suspend fun riwayat() = getLearningHistory()
}