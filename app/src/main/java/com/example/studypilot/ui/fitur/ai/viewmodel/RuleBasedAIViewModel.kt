package com.example.studypilot.ui.fitur.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.ConversationDetailDto
import com.example.studypilot.data.modeldata.ConversationSummaryDto
import com.example.studypilot.data.modeldata.RuleBasedChatRequest
import com.example.studypilot.data.modeldata.RuleBasedChatResponseDto
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.data.repositori.RepositoryAI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PesanChatRuleBasedUi(
    val key: String,
    val content: String,
    val isUser: Boolean
)

data class RuleBasedAIUiState(
    val memuat: Boolean = true,
    val mengirim: Boolean = false,
    val daftarPercakapan: List<ConversationSummaryDto> = emptyList(),
    val percakapanAktifId: Int? = null,
    val detailPercakapan: ConversationDetailDto? = null,
    val hasilChat: RuleBasedChatResponseDto? = null,
    val daftarPesan: List<PesanChatRuleBasedUi> = emptyList(),
    val inputPesan: String = "",
    val pesanError: String? = null
)

class RuleBasedAIViewModel(
    private val repositoryAI: RepositoryAI,
    initialConversationId: Int? = null
) : ViewModel() {

    private var urutanPesan = 0L

    private val _uiState = MutableStateFlow(
        RuleBasedAIUiState(
            percakapanAktifId = initialConversationId
        )
    )

    val uiState: StateFlow<RuleBasedAIUiState> =
        _uiState.asStateFlow()

    init {
        muatPercakapan(tampilkanLoading = initialConversationId == null)
        if (initialConversationId != null) {
            pilihPercakapan(initialConversationId)
        }
    }

    fun muatPercakapan(tampilkanLoading: Boolean = true) {
        viewModelScope.launch {
            if (tampilkanLoading) {
                _uiState.update {
                    it.copy(memuat = true, pesanError = null)
                }
            }

            when (val hasil = repositoryAI.getRuleBasedConversations()) {
                is Hasil.Sukses -> {
                    _uiState.update {
                        it.copy(
                            memuat = if (tampilkanLoading) false else it.memuat,
                            daftarPercakapan = hasil.data
                        )
                    }
                }

                is Hasil.Gagal -> {
                    _uiState.update {
                        it.copy(
                            memuat = if (tampilkanLoading) false else it.memuat,
                            pesanError = if (tampilkanLoading) hasil.message else it.pesanError
                        )
                    }
                }

                is Hasil.Loading -> Unit
            }
        }
    }

    fun pilihPercakapan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    memuat = true,
                    percakapanAktifId = id,
                    detailPercakapan = null,
                    hasilChat = null,
                    daftarPesan = emptyList(),
                    pesanError = null
                )
            }

            when (val hasil = repositoryAI.getRuleBasedConversationDetail(id)) {
                is Hasil.Sukses -> {
                    val pesanUi = hasil.data.messages.mapIndexed { index, pesan ->
                        PesanChatRuleBasedUi(
                            key = "hist_${id}_$index",
                            content = pesan.content,
                            isUser = pesan.isUser
                        )
                    }

                    _uiState.update {
                        it.copy(
                            memuat = false,
                            detailPercakapan = hasil.data,
                            daftarPesan = pesanUi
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

    fun percakapanBaru() {
        _uiState.update {
            it.copy(
                percakapanAktifId = null,
                detailPercakapan = null,
                hasilChat = null,
                daftarPesan = emptyList(),
                inputPesan = "",
                pesanError = null
            )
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

            val request = RuleBasedChatRequest(
                conversationId = state.percakapanAktifId?.toLong(),
                message = pesan
            )

            when (val hasil = repositoryAI.sendRuleBasedChat(request)) {
                is Hasil.Sukses -> {
                    val idBaru = hasil.data.conversationId
                        .takeIf { it > 0L }
                        ?.toInt()
                        ?: state.percakapanAktifId

                    val teksUser = hasil.data.userMessage?.content
                        ?.takeIf { it.isNotBlank() }
                        ?: pesan

                    val pesanTambahan = buildList {
                        add(
                            PesanChatRuleBasedUi(
                                key = "u_${++urutanPesan}",
                                content = teksUser,
                                isUser = true
                            )
                        )
                        hasil.data.assistantMessage?.content
                            ?.takeIf { it.isNotBlank() }
                            ?.let { isiAi ->
                                add(
                                    PesanChatRuleBasedUi(
                                        key = "a_${++urutanPesan}",
                                        content = isiAi,
                                        isUser = false
                                    )
                                )
                            }
                    }

                    _uiState.update {
                        it.copy(
                            mengirim = false,
                            percakapanAktifId = idBaru,
                            hasilChat = hasil.data,
                            daftarPesan = it.daftarPesan + pesanTambahan
                        )
                    }

                    muatPercakapan(tampilkanLoading = false)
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
}