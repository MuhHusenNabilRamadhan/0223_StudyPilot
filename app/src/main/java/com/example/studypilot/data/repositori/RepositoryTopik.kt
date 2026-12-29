package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiTopik
import com.example.studypilot.domain.repositori.TopikRepository

class RepositoryTopik(
    private val service: ServiceApiTopik
) : BaseRepository(), TopikRepository {

    override suspend fun getTopics(courseId: Int) =
        safeApiCall { service.getTopics(courseId.toLong()) }

    override suspend fun searchTopics(courseId: Int, keyword: String) =
        safeApiCall { service.searchTopics(courseId.toLong(), keyword) }

    override suspend fun getTopicDetail(id: Int) =
        safeApiCall { service.getTopicDetail(id.toLong()) }

    override suspend fun createTopic(courseId: Int, request: TopicRequest) =
        safeApiCall { service.createTopic(courseId.toLong(), request) }

    override suspend fun updateTopic(id: Int, request: TopicRequest) =
        safeApiCall { service.updateTopic(id.toLong(), request) }

    override suspend fun deleteTopic(id: Int) =
        safeUnitApiCall { service.deleteTopic(id.toLong()) }
}