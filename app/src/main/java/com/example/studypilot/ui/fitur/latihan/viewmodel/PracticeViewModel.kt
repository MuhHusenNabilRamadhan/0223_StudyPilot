package com.example.studypilot.ui.fitur.latihan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.PracticeAnswerFeedbackDto
import com.example.studypilot.data.modeldata.PracticeGenerateRequest
import com.example.studypilot.data.modeldata.PracticeResultDto
import com.example.studypilot.data.modeldata.PracticeSessionDto
import com.example.studypilot.data.modeldata.PracticeSubmitAnswerRequest
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.PracticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val isLoading: Boolean = true,
    val isSubmittingAnswer: Boolean = false,
    val isLoadingResult: Boolean = false,
    val session: PracticeSessionDto? = null,
    val currentIndex: Int = 0,
    val selectedOptionKey: String? = null,
    val currentFeedback: PracticeAnswerFeedbackDto? = null,
    val finalResult: PracticeResultDto? = null,
    val errorMessage: String? = null,
    val actionError: String? = null
)

class PracticeViewModel(
    private val materialId: Int?,
    private val topicId: Int?,
    private val repository: PracticeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        startPractice()
    }

    fun startPractice() {
        viewModelScope.launch {
            _uiState.value = PracticeUiState(isLoading = true)

            when (
                val result = repository.generatePractice(
                    PracticeGenerateRequest(
                        materialId = materialId?.toLong(),
                        topicId = topicId?.toLong(),
                        questionCount = 5
                    )
                )
            ) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            session = result.data,
                            currentIndex = 0,
                            errorMessage = null
                        )
                    }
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

    fun selectOption(key: String) {
        val state = _uiState.value

        if (state.currentFeedback != null || state.isSubmittingAnswer) return

        _uiState.update {
            it.copy(
                selectedOptionKey = key,
                actionError = null
            )
        }
    }

    fun submitCurrentAnswer() {
        val state = _uiState.value
        val session = state.session ?: return
        val question = session.questions.getOrNull(state.currentIndex) ?: return
        val selectedKey = state.selectedOptionKey

        if (selectedKey == null) {
            _uiState.update {
                it.copy(actionError = "Pilih salah satu jawaban terlebih dahulu.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmittingAnswer = true,
                    actionError = null
                )
            }

            when (
                val result = repository.submitPracticeAnswer(
                    practiceId = session.practiceId.toInt(),
                    request = PracticeSubmitAnswerRequest(
                        questionId = question.id,
                        selectedAnswer = selectedKey
                    )
                )
            ) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingAnswer = false,
                            currentFeedback = result.data
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingAnswer = false,
                            actionError = result.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun nextOrFinish() {
        val state = _uiState.value
        val session = state.session ?: return

        if (state.currentFeedback == null) return

        val nextIndex = state.currentIndex + 1

        if (nextIndex < session.questions.size) {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedOptionKey = null,
                    currentFeedback = null,
                    actionError = null
                )
            }
        } else {
            loadFinalResult(session.practiceId.toInt())
        }
    }

    private fun loadFinalResult(practiceId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingResult = true,
                    actionError = null
                )
            }

            when (val result = repository.getPracticeResult(practiceId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isLoadingResult = false,
                            finalResult = result.data
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            isLoadingResult = false,
                            actionError = result.message
                        )
                    }
                }

                Hasil.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                actionError = null
            )
        }
    }
}