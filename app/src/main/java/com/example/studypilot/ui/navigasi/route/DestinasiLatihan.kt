package com.example.studypilot.ui.navigasi.route

object DestinasiMulaiLatihan : DestinasiNavigasi {
    const val ARG_MATERIAL_ID = "materialId"
    const val ARG_TOPIC_ID = "topicId"
    override val route =
        "mulai_latihan?$ARG_MATERIAL_ID={$ARG_MATERIAL_ID}&$ARG_TOPIC_ID={$ARG_TOPIC_ID}"
    override val titleRes = "Mulai Latihan"

    fun buatRute(materialId: Int? = null, topicId: Int? = null): String =
        "mulai_latihan?$ARG_MATERIAL_ID=${materialId ?: -1}&$ARG_TOPIC_ID=${topicId ?: -1}"
}

object DestinasiPractice : DestinasiNavigasi {
    const val ARG_MATERIAL_ID = "materialId"
    const val ARG_TOPIC_ID = "topicId"
    override val route =
        "practice?$ARG_MATERIAL_ID={$ARG_MATERIAL_ID}&$ARG_TOPIC_ID={$ARG_TOPIC_ID}"
    override val titleRes = "Practice"

    fun buatRute(materialId: Int? = null, topicId: Int? = null): String =
        "practice?$ARG_MATERIAL_ID=${materialId ?: -1}&$ARG_TOPIC_ID=${topicId ?: -1}"
}

object DestinasiQuiz : DestinasiNavigasi {
    const val ARG_MATERIAL_ID = "materialId"
    const val ARG_TOPIC_ID = "topicId"
    override val route =
        "quiz?$ARG_MATERIAL_ID={$ARG_MATERIAL_ID}&$ARG_TOPIC_ID={$ARG_TOPIC_ID}"
    override val titleRes = "Quiz"

    fun buatRute(materialId: Int? = null, topicId: Int? = null): String =
        "quiz?$ARG_MATERIAL_ID=${materialId ?: -1}&$ARG_TOPIC_ID=${topicId ?: -1}"
}

object DestinasiHasilLatihan : DestinasiNavigasi {
    const val ARG_QUIZ_ID = "quizId"
    const val ARG_EVALUATION_ID = "evaluationId"
    override val route =
        "hasil_latihan?$ARG_QUIZ_ID={$ARG_QUIZ_ID}&$ARG_EVALUATION_ID={$ARG_EVALUATION_ID}"
    override val titleRes = "Hasil Evaluasi"

    fun buatRute(quizId: Int? = null, evaluationId: Int? = null): String =
        "hasil_latihan?$ARG_QUIZ_ID=${quizId ?: -1}&$ARG_EVALUATION_ID=${evaluationId ?: -1}"
}