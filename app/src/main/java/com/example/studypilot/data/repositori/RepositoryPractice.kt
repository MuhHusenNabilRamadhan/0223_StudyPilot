package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiPractice
import com.example.studypilot.domain.repositori.PracticeRepository

class RepositoryPractice(
    private val service: ServiceApiPractice
) : BaseRepository(), PracticeRepository {

    override suspend fun generatePractice(request: PracticeGenerateRequest) =
        safeApiCall { service.generatePractice(request) }

    override suspend fun submitPracticeAnswer(
        practiceId: Int,
        request: PracticeSubmitAnswerRequest
    ) = safeApiCall { service.submitPracticeAnswer(practiceId.toLong(), request) }

    override suspend fun getPracticeResult(id: Int) =
        safeApiCall { service.getPracticeResult(id.toLong()) }
}