package com.example.studypilot.ui.fitur.latihan.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class JenisLatihan {
    PRACTICE,
    QUIZ
}

data class MulaiUiState(
    val materialId: Int? = null,
    val topicId: Int? = null,
    val jenisLatihan: JenisLatihan? = null,
    val errorMessage: String? = null
)

class MulaiViewModel(
    materialId: Int?,
    topicId: Int?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MulaiUiState(
            materialId = materialId,
            topicId = topicId
        )
    )

    val uiState: StateFlow<MulaiUiState> = _uiState.asStateFlow()

    fun pilihPractice() {
        _uiState.update {
            it.copy(
                jenisLatihan = JenisLatihan.PRACTICE,
                errorMessage = null
            )
        }
    }

    fun pilihQuiz() {
        _uiState.update {
            it.copy(
                jenisLatihan = JenisLatihan.QUIZ,
                errorMessage = null
            )
        }
    }

    fun resetPilihan() {
        _uiState.update {
            it.copy(
                jenisLatihan = null,
                errorMessage = null
            )
        }
    }
}