package com.example.studypilot.ui.fitur.latihan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.EvaluationDto
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HasilUiState(
    val isLoading: Boolean = false,
    val evaluation: EvaluationDto? = null,
    val errorMessage: String? = null
)

class HasilViewModel(
    private val repository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HasilUiState())
    val uiState: StateFlow<HasilUiState> = _uiState.asStateFlow()

    fun loadQuizResult(quizId: Int) {
        viewModelScope.launch {
            _uiState.value = HasilUiState(isLoading = true)

            when (val result = repository.getQuizResult(quizId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            evaluation = result.data,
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

    fun loadEvaluationDetail(evaluationId: Int) {
        viewModelScope.launch {
            _uiState.value = HasilUiState(isLoading = true)

            when (val result = repository.getEvaluationDetail(evaluationId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            evaluation = result.data,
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

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}