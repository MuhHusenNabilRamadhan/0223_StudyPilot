package com.example.studypilot.ui.fitur.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.ChatRequest
import com.example.studypilot.data.modeldata.ChatResult
import com.example.studypilot.data.modeldata.ConversationSummaryDto
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryAI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContextualAIUiState(
    val materiId: Int = 0,
    val judulMateri: String = "",
    val memuat: Boolean = true,
    val mengirim: Boolean = false,
    val percakapanAktifId: Int? = null,
    val daftarPercakapan: List<ConversationSummaryDto> = emptyList(),
    val hasilChat: ChatResult? = null,
    val inputPesan: String = "",
    val pesanError: String? = null
)

class ContextualAIViewModel(
    private val materiId: Int,
    private val judulMateri: String,
    private val repositoryAI: RepositoryAI
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ContextualAIUiState(
            materiId = materiId,
            judulMateri = judulMateri
        )
    )

    val uiState: StateFlow<ContextualAIUiState> =
        _uiState.asStateFlow()

    init {
        muatPercakapan()
    }

    fun muatPercakapan() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(memuat = true, pesanError = null)
            }

            when (val hasil = repositoryAI.getContextualConversations(materiId)) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            daftarPercakapan = hasil.data
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            memuat = false,
                            pesanError = hasil.message
                        )
                    }
                }

                is Hasil.Loading -> Unit
            }
        }
    }

    fun ubahInput(value: String) {
        _uiState.update {
            it.copy(inputPesan = value, pesanError = null)
        }
    }

    fun kirimPesan() {
        val state = _uiState.value
        val pesan = state.inputPesan.trim()

        if (pesan.isBlank() || state.mengirim) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mengirim = true,
                    inputPesan = "",
                    pesanError = null
                )
            }

            val request = ChatRequest(
                materiId = materiId,
                percakapanId = state.percakapanAktifId,
                pesan = pesan
            )

            when (val hasil = repositoryAI.sendContextualChat(materiId, request)) {
                is Hasil.Sukses -> {
                    val idBaru = hasil.data.conversationId
                        .takeIf { it > 0L }
                        ?.toInt()
                        ?: state.percakapanAktifId

                    _uiState.update {
                        it.copy(
                            mengirim = false,
                            percakapanAktifId = idBaru,
                            hasilChat = hasil.data
                        )
                    }

                    muatPercakapan()
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            mengirim = false,
                            inputPesan = pesan,
                            pesanError = hasil.message
                        )
                    }
                }

                is Hasil.Loading -> Unit
            }
        }
    }

    fun pilihPercakapan(id: Int) {
        _uiState.update {
            it.copy(percakapanAktifId = id, hasilChat = null)
        }
    }

    fun percakapanBaru() {
        _uiState.update {
            it.copy(
                percakapanAktifId = null,
                hasilChat = null,
                inputPesan = "",
                pesanError = null
            )
        }
    }
}