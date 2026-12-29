package com.example.studypilot.ui.fitur.latihan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.EvaluationDto
import com.example.studypilot.data.modeldata.QuizAnswerItemRequest
import com.example.studypilot.data.modeldata.QuizGenerateRequest
import com.example.studypilot.data.modeldata.QuizSessionDto
import com.example.studypilot.data.modeldata.QuizSubmitRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DURASI_QUIZ_DETIK = 600

data class QuizUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val session: QuizSessionDto? = null,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Long, String> = emptyMap(),
    val remainingSeconds: Int = DURASI_QUIZ_DETIK,
    val totalDurationSeconds: Int = DURASI_QUIZ_DETIK,
    val isAttemptInvalidated: Boolean = false,
    val invalidationMessage: String? = null,
    val completedEvaluation: EvaluationDto? = null,
    val errorMessage: String? = null,
    val submitError: String? = null
)

class QuizViewModel(
    private val materialId: Int?,
    private val topicId: Int?,
    private val repository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        startQuiz()
    }

    fun startQuiz() {
        timerJob?.cancel()

        viewModelScope.launch {
            _uiState.value = QuizUiState(isLoading = true)

            when (
                val result = repository.generateQuiz(
                    QuizGenerateRequest(
                        materialId = materialId?.toLong(),
                        topicId = topicId?.toLong()
                    )
                )
            ) {
                is Hasil.Sukses -> {
                    val session = result.data
                    val duration = session.durationSeconds
                        .takeIf { it > 0 }
                        ?: DURASI_QUIZ_DETIK

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            session = session,
                            currentIndex = 0,
                            selectedAnswers = emptyMap(),
                            remainingSeconds = duration,
                            totalDurationSeconds = duration,
                            errorMessage = null
                        )
                    }

                    startCountdown()
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (
                _uiState.value.remainingSeconds > 0 &&
                _uiState.value.completedEvaluation == null &&
                !_uiState.value.isAttemptInvalidated
            ) {
                delay(1000L)

                _uiState.update { state ->
                    state.copy(
                        remainingSeconds =
                            (state.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }

                if (_uiState.value.remainingSeconds == 0) {
                    submitQuiz(timedOut = true)
                    break
                }
            }
        }
    }

    fun selectAnswer(questionId: Long, optionKey: String) {
        val state = _uiState.value

        if (state.isSubmitting || state.isAttemptInvalidated) return
        if (state.completedEvaluation != null) return

        _uiState.update {
            it.copy(
                selectedAnswers = it.selectedAnswers + (questionId to optionKey),
                submitError = null
            )
        }
    }

    fun goToQuestion(index: Int) {
        val total = _uiState.value.session?.questions?.size ?: return

        if (index in 0 until total) {
            _uiState.update {
                it.copy(currentIndex = index)
            }
        }
    }

    fun nextQuestion() {
        goToQuestion(_uiState.value.currentIndex + 1)
    }

    fun previousQuestion() {
        goToQuestion(_uiState.value.currentIndex - 1)
    }

    fun submitQuiz(timedOut: Boolean = false) {
        val state = _uiState.value
        val session = state.session ?: return

        if (
            state.isSubmitting ||
            state.isAttemptInvalidated ||
            state.completedEvaluation != null
        ) return

        timerJob?.cancel()

        val elapsed = (
                state.totalDurationSeconds - state.remainingSeconds
                ).coerceAtLeast(0)

        val answerPayload = session.questions.map { question ->
            QuizAnswerItemRequest(
                questionId = question.id,
                selectedAnswer = state.selectedAnswers[question.id]
            )
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitError = null
                )
            }

            when (
                val result = repository.submitQuiz(
                    quizId = session.quizId.toInt(),
                    request = QuizSubmitRequest(
                        answers = answerPayload,
                        elapsedSeconds = elapsed,
                        timedOut = timedOut
                    )
                )
            ) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            completedEvaluation = result.data
                        )
                    }
                }

                is Hasil.Gagal -> {
                    if (result.isNetworkError) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                isAttemptInvalidated = true,
                                invalidationMessage =
                                    "Koneksi terputus saat Quiz berlangsung. " +
                                            "Percobaan Quiz ini dinyatakan gagal dan tidak dihitung. " +
                                            "Silakan mulai percobaan baru."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submitError = result.message
                            )
                        }
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun clearSubmitError() {
        _uiState.update {
            it.copy(submitError = null)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}