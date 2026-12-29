package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiQuiz
import com.example.studypilot.domain.repositori.QuizRepository

class RepositoryQuiz(
    private val service: ServiceApiQuiz
) : BaseRepository(), QuizRepository {

    override suspend fun generateQuiz(request: QuizGenerateRequest) =
        safeApiCall { service.generateQuiz(request) }

    override suspend fun submitQuiz(
        quizId: Int,
        request: QuizSubmitRequest
    ) = safeApiCall { service.submitQuiz(quizId.toLong(), request) }

    override suspend fun getQuizResult(id: Int) =
        safeApiCall { service.getQuizResult(id.toLong()) }

    override suspend fun getEvaluationDetail(id: Int) =
        safeApiCall { service.getEvaluationDetail(id.toLong()) }
}