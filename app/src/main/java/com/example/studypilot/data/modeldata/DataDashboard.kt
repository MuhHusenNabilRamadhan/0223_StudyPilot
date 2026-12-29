package com.example.studypilot.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ============================================================
// DASHBOARD
// ============================================================

@Serializable
data class DashboardDto(
    val user: User? = null,

    @SerialName("ringkasan")
    val ringkasan: DashboardSummaryDto = DashboardSummaryDto(),

    @SerialName("materi_terakhir")
    val materiTerakhir: LastStudiedMaterialDto? = null,

    @SerialName("aktivitas_terakhir")
    val aktivitasTerakhir: List<AktivitasRingkasanDto> = emptyList(),

    @SerialName("penguasaan_topik")
    val penguasaanTopik: List<TopicMasterySummaryDto> = emptyList(),

    @SerialName("rekomendasi")
    val daftarRekomendasi: List<RecommendationDto> = emptyList()
) {
    val overallProgressPercentage: Float
        get() = ringkasan.progresPersen

    val totalCourses: Int
        get() = ringkasan.totalMataKuliah

    val totalMaterials: Int
        get() = ringkasan.totalMateri

    // Fallback ke aktivitasTerakhir jika materi_terakhir dari backend null/kosong.
    val lastStudiedMaterial: LastStudiedMaterialDto?
        get() = materiTerakhir
            ?.takeIf { it.id > 0L || it.title.isNotBlank() }
            ?: aktivitasTerakhir
                .firstOrNull { (it.materialId ?: 0L) > 0L }
                ?.toLastStudiedMaterial()

    // Daftar materi terbaru unik (maksimal 5 item).
    val recentMaterials: List<LastStudiedMaterialDto>
        get() = buildList {
            materiTerakhir
                ?.takeIf { it.id > 0L && it.title.isNotBlank() }
                ?.let(::add)

            aktivitasTerakhir
                .filter { (it.materialId ?: 0L) > 0L }
                .map { it.toLastStudiedMaterial() }
                .forEach { item ->
                    if (none { it.id == item.id }) {
                        add(item)
                    }
                }
        }.take(5)

    val latestEvaluation: LatestEvaluationSummaryDto?
        get() = aktivitasTerakhir
            .firstOrNull {
                it.jenisAktivitas == "quiz" &&
                        it.status == "selesai"
            }
            ?.toEvaluationSummary()

    val topicMasterySummary: List<TopicMasterySummaryDto>
        get() = penguasaanTopik

    val recommendations: List<RecommendationDto>
        get() = daftarRekomendasi
}

@Serializable
data class DashboardSummaryDto(
    @SerialName("rata_rata_nilai")
    val rataRataNilai: Float = 0f,

    @SerialName("total_mata_kuliah")
    val totalMataKuliah: Int = 0,

    @SerialName("total_materi")
    val totalMateri: Int = 0,

    @SerialName("total_materi_siap")
    val totalMateriSiap: Int = 0,

    @SerialName("total_practice_selesai")
    val totalPracticeSelesai: Int = 0,

    @SerialName("total_quiz_selesai")
    val totalQuizSelesai: Int = 0,

    @SerialName("progres_persen")
    val progresPersen: Float = 0f
)

// ============================================================
// MATERI TERAKHIR
// ============================================================

@Serializable
data class LastStudiedMaterialDto(
    val id: Long = 0L,

    @SerialName("topik_id")
    val topicId: Long = 0L,

    @SerialName("mata_kuliah_id")
    val courseId: Long? = null,

    @SerialName("judul_materi")
    val title: String = "",

    @SerialName("mata_kuliah_nama")
    val courseName: String? = null,

    @SerialName("topik_nama")
    val topicTitle: String? = null,

    @SerialName("status_pemrosesan")
    val processingStatus: String = "selesai"
)

// ============================================================
// AKTIVITAS
// Digunakan oleh Dashboard dan Riwayat.
// ============================================================

@Serializable
data class AktivitasRingkasanDto(
    val id: Long = 0L,

    @SerialName("jenis_aktivitas")
    val jenisAktivitas: String = "",

    @SerialName("tingkat_kesulitan")
    val tingkatKesulitan: String? = null,

    val status: String = "",

    val nilai: Float? = null,

    val analisis: String? = null,

    @SerialName("topik_id")
    val topicId: Long? = null,

    @SerialName("topik_nama")
    val topicTitle: String? = null,

    @SerialName("materi_id")
    val materialId: Long? = null,

    @SerialName("materi_judul")
    val materialTitle: String? = null,

    @SerialName("mata_kuliah_nama")
    val courseName: String? = null,

    @SerialName("jumlah_soal")
    val totalQuestions: Int = 0,

    @SerialName("jumlah_dijawab")
    val answeredCount: Int = 0,

    @SerialName("jumlah_benar")
    val correctCount: Int = 0,

    @SerialName("waktu_mulai")
    val startedAt: String? = null,

    @SerialName("waktu_selesai")
    val finishedAt: String? = null
) {
    val createdAt: String?
        get() = finishedAt ?: startedAt

    fun toEvaluationSummary(): LatestEvaluationSummaryDto {
        val skor = nilai?.toInt() ?: 0

        return LatestEvaluationSummaryDto(
            id = id,
            quizId = id,
            score = skor,
            masteryCategory = kategoriPenguasaan(skor),
            difficulty = tingkatKesulitan ?: "mudah",
            topicTitle = topicTitle,
            createdAt = createdAt
        )
    }

    fun toPracticeHistory(): PracticeHistoryItemDto {
        return PracticeHistoryItemDto(
            id = id,
            materialId = materialId ?: 0L,
            materialTitle = materialTitle?.takeIf { it.isNotBlank() } ?: "Materi",
            topicId = topicId ?: 0L,
            topicTitle = topicTitle.orEmpty(),
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            score = nilai?.toInt() ?: 0,
            createdAt = createdAt
        )
    }

    fun toQuizHistory(): QuizHistoryItemDto {
        val skor = nilai?.toInt() ?: 0

        return QuizHistoryItemDto(
            id = id,
            evaluationId = id,
            materialId = materialId ?: 0L,
            materialTitle = materialTitle?.takeIf { it.isNotBlank() } ?: "Kuis",
            topicId = topicId ?: 0L,
            topicTitle = topicTitle.orEmpty(),
            difficulty = tingkatKesulitan ?: "mudah",
            score = skor,
            masteryCategory = kategoriPenguasaan(skor),
            status = status,
            createdAt = createdAt
        )
    }

    fun toLastStudiedMaterial(): LastStudiedMaterialDto {
        return LastStudiedMaterialDto(
            id = materialId ?: 0L,
            topicId = topicId ?: 0L,
            title = materialTitle?.takeIf { it.isNotBlank() } ?: "Materi",
            courseName = courseName,
            topicTitle = topicTitle
        )
    }
}

private fun kategoriPenguasaan(nilai: Int): String {
    return when {
        nilai < 50 -> "Belum Menguasai"
        nilai < 75 -> "Cukup Memahami"
        else -> "Menguasai"
    }
}

// ============================================================
// RINGKASAN EVALUASI
// ============================================================

@Serializable
data class LatestEvaluationSummaryDto(
    val id: Long = 0L,

    @SerialName("quiz_id")
    val quizId: Long = 0L,

    val score: Int = 0,

    @SerialName("mastery_category")
    val masteryCategory: String = "Belum Menguasai",

    val difficulty: String = "mudah",

    @SerialName("topic_title")
    val topicTitle: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)

// ============================================================
// PENGUASAAN TOPIK
// ============================================================

@Serializable
data class TopicMasterySummaryDto(
    @SerialName("topik_id")
    val topicId: Long = 0L,

    @SerialName("topik_nama")
    val topicTitle: String = "",

    @SerialName("mata_kuliah_nama")
    val courseName: String? = null,

    @SerialName("tingkat_penguasaan")
    val masteryPercentage: Float = 0f,

    @SerialName("status_penguasaan")
    val statusPenguasaan: String? = null,

    @SerialName("tingkat_kesulitan_berikutnya")
    val nextDifficulty: String = "mudah",

    @SerialName("jumlah_quiz")
    val totalQuiz: Int = 0
) {
    val courseId: Long = 0L

    val masteryCategory: String
        get() = when (statusPenguasaan) {
            "dikuasai" -> "Menguasai"
            "cukup" -> "Cukup Memahami"
            "perlu_perhatian" -> "Belum Menguasai"
            else -> "Belum Ada Evaluasi"
        }
}

// ============================================================
// REKOMENDASI
// ============================================================

@Serializable
data class RecommendationDto(
    val id: Long = 0L,

    @SerialName("topik_id")
    val topicId: Long? = null,

    @SerialName("topik_nama")
    val topicTitle: String? = null,

    @SerialName("materi_id")
    val materialId: Long? = null,

    @SerialName("materi_judul")
    val materialTitle: String? = null,

    @SerialName("isi_rekomendasi")
    val description: String = "",

    @SerialName("tingkat_kesulitan_saran")
    val suggestedDifficulty: String? = null,

    @SerialName("tingkat_penguasaan")
    val masteryPercentage: Float? = null,

    @SerialName("created_at")
    val createdAt: String? = null
) {
    val title: String
        get() = materialTitle
            ?.takeIf { it.isNotBlank() }
            ?: topicTitle
                ?.takeIf { it.isNotBlank() }
            ?: "Rekomendasi Belajar"

    val reason: String?
        get() = masteryPercentage?.let {
            "Tingkat penguasaan saat ini: ${it.toInt()}%"
        }

    val type: String = "belajar"
    val courseId: Long? = null
    val actionType: String = "open_material"
}

// ============================================================
// PERKEMBANGAN BELAJAR
// ============================================================

@Serializable
data class LearningProgressDto(
    @SerialName("overall_progress_percentage")
    val overallProgressPercentage: Float = 0f,

    @SerialName("total_courses")
    val totalCourses: Int = 0,

    @SerialName("mastered_topics")
    val masteredTopics: Int = 0,

    @SerialName("total_topics")
    val totalTopics: Int = 0,

    @SerialName("average_quiz_score")
    val averageQuizScore: Float = 0f,

    @SerialName("last_studied_material")
    val lastStudiedMaterial: LastStudiedMaterialDto? = null,

    @SerialName("topic_progress")
    val topicProgress: List<TopicProgressDto> = emptyList()
)

@Serializable
data class TopicProgressDto(
    @SerialName("topic_id")
    val topicId: Long = 0L,

    @SerialName("course_id")
    val courseId: Long = 0L,

    @SerialName("course_name")
    val courseName: String = "",

    @SerialName("meeting_number")
    val meetingNumber: Int = 1,

    @SerialName("topic_title")
    val topicTitle: String = "",

    @SerialName("mastery_percentage")
    val masteryPercentage: Float = 0f,

    @SerialName("mastery_category")
    val masteryCategory: String = "Belum Menguasai",

    @SerialName("current_quiz_difficulty")
    val currentQuizDifficulty: String = "mudah",

    @SerialName("last_quiz_score")
    val lastQuizScore: Int? = null
)

// ============================================================
// RIWAYAT BELAJAR
// ============================================================

@Serializable
data class LearningHistoryDto(
    val aktivitas: List<AktivitasRingkasanDto> = emptyList(),

    val percakapan: List<ConversationHistoryDto> = emptyList()
) {
    val lastStudiedMaterial: LastStudiedMaterialDto?
        get() = aktivitas
            .firstOrNull { (it.materialId ?: 0L) > 0L }
            ?.toLastStudiedMaterial()

    val practiceHistory: List<PracticeHistoryItemDto>
        get() = aktivitas
            .filter { it.jenisAktivitas == "practice" }
            .map { it.toPracticeHistory() }

    val quizHistory: List<QuizHistoryItemDto>
        get() = aktivitas
            .filter { it.jenisAktivitas == "quiz" }
            .map { it.toQuizHistory() }

    val previousEvaluations: List<LatestEvaluationSummaryDto>
        get() = aktivitas
            .filter {
                it.jenisAktivitas == "quiz" &&
                        it.status == "selesai"
            }
            .map { it.toEvaluationSummary() }

    val aiConversations: List<AiConversationHistoryItemDto>
        get() = percakapan.map { it.toHistoryItem() }
}

// ============================================================
// RIWAYAT PRACTICE
// ============================================================

@Serializable
data class PracticeHistoryItemDto(
    val id: Long = 0L,

    @SerialName("material_id")
    val materialId: Long = 0L,

    @SerialName("material_title")
    val materialTitle: String = "",

    @SerialName("topic_id")
    val topicId: Long = 0L,

    @SerialName("topic_title")
    val topicTitle: String = "",

    @SerialName("correct_count")
    val correctCount: Int = 0,

    @SerialName("total_questions")
    val totalQuestions: Int = 0,

    val score: Int = 0,

    @SerialName("created_at")
    val createdAt: String? = null
)

// ============================================================
// RIWAYAT QUIZ
// ============================================================

@Serializable
data class QuizHistoryItemDto(
    val id: Long = 0L,

    @SerialName("evaluation_id")
    val evaluationId: Long? = null,

    @SerialName("material_id")
    val materialId: Long = 0L,

    @SerialName("material_title")
    val materialTitle: String = "",

    @SerialName("topic_id")
    val topicId: Long = 0L,

    @SerialName("topic_title")
    val topicTitle: String = "",

    val difficulty: String = "mudah",

    val score: Int = 0,

    @SerialName("mastery_category")
    val masteryCategory: String = "Belum Menguasai",

    val status: String = "selesai",

    @SerialName("created_at")
    val createdAt: String? = null
)

// ============================================================
// RIWAYAT PERCAKAPAN AI
// ============================================================

@Serializable
data class ConversationHistoryDto(
    val id: Long = 0L,

    @SerialName("jenis_ai")
    val aiType: String = "rule_based",

    @SerialName("materi_id")
    val materialId: Long? = null,

    @SerialName("materi_judul")
    val materialTitle: String? = null,

    val judul: String = "",

    @SerialName("jumlah_pesan")
    val messageCount: Int = 0,

    @SerialName("created_at")
    val createdAt: String? = null,

    val pesan: List<ChatMessageHistoryDto>? = null
) {
    fun toHistoryItem(): AiConversationHistoryItemDto {
        return AiConversationHistoryItemDto(
            id = id,
            aiType = aiType,
            materialId = materialId,
            title = judul,
            lastMessage = pesan?.lastOrNull()?.isi,
            updatedAt = createdAt
        )
    }
}

@Serializable
data class ChatMessageHistoryDto(
    val id: Long = 0L,

    @SerialName("percakapan_id")
    val conversationId: Long = 0L,

    val peran: String = "",

    val isi: String = "",

    @SerialName("bersumber_materi")
    val bersumberMateri: Boolean? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class AiConversationHistoryItemDto(
    val id: Long = 0L,

    @SerialName("ai_type")
    val aiType: String = "rule_based",

    @SerialName("material_id")
    val materialId: Long? = null,

    val title: String = "",

    @SerialName("last_message")
    val lastMessage: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)

// ============================================================
// ALIAS
// ============================================================

typealias Dashboard = DashboardDto
typealias Riwayat = LearningHistoryDto