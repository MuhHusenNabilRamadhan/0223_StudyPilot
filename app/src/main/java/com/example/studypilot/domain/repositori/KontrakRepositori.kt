package com.example.studypilot.domain.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.repositori.Hasil
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface AuthRepository {
    suspend fun register(request: RegisterRequest): Hasil<AuthDataDto>
    suspend fun login(request: LoginRequest): Hasil<AuthDataDto>
    suspend fun logout(): Hasil<Unit>
    suspend fun getProfile(): Hasil<UserDto>
    suspend fun updateProfile(request: UpdateProfileRequest): Hasil<UserDto>
    fun hasActiveSession(): Boolean
}

interface MataKuliahRepository {
    suspend fun getCourses(): Hasil<List<CourseDto>>
    suspend fun searchCourses(keyword: String): Hasil<List<CourseDto>>
    suspend fun getCourseDetail(id: Int): Hasil<CourseDto>
    suspend fun createCourse(request: CourseRequest): Hasil<CourseDto>
    suspend fun updateCourse(id: Int, request: CourseRequest): Hasil<CourseDto>
    suspend fun deleteCourse(id: Int): Hasil<Unit>
}

interface TopikRepository {
    suspend fun getTopics(courseId: Int): Hasil<List<TopicDto>>
    suspend fun searchTopics(courseId: Int, keyword: String): Hasil<List<TopicDto>>
    suspend fun getTopicDetail(id: Int): Hasil<TopicDto>
    suspend fun createTopic(courseId: Int, request: TopicRequest): Hasil<TopicDto>
    suspend fun updateTopic(id: Int, request: TopicRequest): Hasil<TopicDto>
    suspend fun deleteTopic(id: Int): Hasil<Unit>
}

interface MateriRepository {
    suspend fun getMaterials(topicId: Int): Hasil<List<MaterialDto>>
    suspend fun searchMaterials(topicId: Int, keyword: String): Hasil<List<MaterialDto>>
    suspend fun getMaterialDetail(id: Int): Hasil<MaterialDto>
    suspend fun createTextMaterial(request: MaterialTextCreateRequest): Hasil<MaterialDto>
    suspend fun createMultipartMaterial(
        topicId: Int,
        title: RequestBody,
        sourceType: RequestBody,
        files: List<MultipartBody.Part>
    ): Hasil<MaterialDto>
    suspend fun updateMaterial(id: Int, request: MaterialUpdateRequest): Hasil<MaterialDto>
    suspend fun deleteMaterial(id: Int): Hasil<Unit>
    suspend fun getMaterialFile(id: Int): Hasil<MaterialFileDto>
    suspend fun uploadMaterialFile(
        id: Int,
        sourceType: RequestBody,
        files: List<MultipartBody.Part>
    ): Hasil<MaterialDto>
    suspend fun getProcessingStatus(id: Int): Hasil<ProcessingStatusDto>
    suspend fun processMaterial(id: Int): Hasil<ProcessingStatusDto>
}

interface DashboardRepository {
    suspend fun getDashboard(): Hasil<DashboardDto>
    suspend fun getRecommendations(): Hasil<List<RecommendationDto>>
    suspend fun getLearningProgress(): Hasil<LearningProgressDto>
    suspend fun getLearningHistory(): Hasil<LearningHistoryDto>
}

interface AIRepository {
    suspend fun sendRuleBasedChat(request: RuleBasedChatRequest): Hasil<RuleBasedChatResponseDto>
    suspend fun getRuleBasedConversations(): Hasil<List<ConversationSummaryDto>>
    suspend fun getRuleBasedConversationDetail(id: Int): Hasil<ConversationDetailDto>
    suspend fun sendContextualChat(
        materialId: Int,
        request: ContextualChatRequest
    ): Hasil<ContextualChatResponseDto>
    suspend fun getContextualConversations(materialId: Int): Hasil<List<ConversationSummaryDto>>
}

interface PracticeRepository {
    suspend fun generatePractice(request: PracticeGenerateRequest): Hasil<PracticeSessionDto>
    suspend fun submitPracticeAnswer(
        practiceId: Int,
        request: PracticeSubmitAnswerRequest
    ): Hasil<PracticeAnswerFeedbackDto>
    suspend fun getPracticeResult(id: Int): Hasil<PracticeResultDto>
}

interface QuizRepository {
    suspend fun generateQuiz(request: QuizGenerateRequest): Hasil<QuizSessionDto>
    suspend fun submitQuiz(
        quizId: Int,
        request: QuizSubmitRequest
    ): Hasil<EvaluationDto>
    suspend fun getQuizResult(id: Int): Hasil<EvaluationDto>
    suspend fun getEvaluationDetail(id: Int): Hasil<EvaluationDto>
}