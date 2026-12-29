package com.example.studypilot.ui.fitur.ai.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.data.modeldata.ChatMessageDto
import com.example.studypilot.data.modeldata.ChatResult
import com.example.studypilot.data.modeldata.ConversationSummaryDto
import com.example.studypilot.ui.fitur.ai.viewmodel.ContextualAIViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun ContextualAIScreen(
    viewModel: ContextualAIViewModel,
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val tutupKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    val kirimDanTutupKeyboard = {
        if (!state.mengirim && state.inputPesan.isNotBlank()) {
            tutupKeyboard()
            viewModel.kirimPesan()
        }
    }

    val judulMateri = state.judulMateri.ifBlank {
        "Materi #${state.materiId}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        HeaderStudyPilot(
            judul = "Contextual AI",
            subjudul = judulMateri,
            onBack = {
                tutupKeyboard()
                onBack()
            },
            backEnabled = !state.mengirim,
            actions = {
                IconButton(
                    onClick = {
                        tutupKeyboard()
                        viewModel.percakapanBaru()
                    },
                    enabled = !state.mengirim
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Chat Baru",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        // Riwayat percakapan
        RiwayatContextualAI(
            daftarPercakapan = state.daftarPercakapan,
            percakapanAktifId = state.percakapanAktifId,
            memuat = state.memuat,
            mengirim = state.mengirim,
            onPercakapanBaru = {
                tutupKeyboard()
                viewModel.percakapanBaru()
            },
            onPilihPercakapan = { id ->
                tutupKeyboard()
                viewModel.pilihPercakapan(id)
            }
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Area percakapan
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = tutupKeyboard
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Informasi konteks materi
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "AI",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 10.dp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Mode Diskusi Kontekstual",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "Diskusikan materi \"$judulMateri\". Jawaban AI akan mengacu pada isi materi yang dipilih.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Pesan error
            state.pesanError?.let { pesan ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = pesan,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = viewModel::muatPercakapan
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat Ulang",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Hasil chat atau panduan awal
            val hasilChat = state.hasilChat

            if (hasilChat != null) {
                TampilanHasilChatContextual(hasil = hasilChat)
            } else {
                PanduanTanyaKontekstual(
                    percakapanAktifId = state.percakapanAktifId,
                    onPilihSaran = viewModel::ubahInput
                )
            }

            // Status AI sedang memproses
            if (state.mengirim) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )

                        Text(
                            text = "AI sedang menganalisis isi materi...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Komposer pesan
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.inputPesan,
                    onValueChange = viewModel::ubahInput,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text("Tanyakan isi materi ini...")
                    },
                    enabled = !state.mengirim,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { kirimDanTutupKeyboard() }
                    )
                )

                Button(
                    onClick = kirimDanTutupKeyboard,
                    enabled = !state.mengirim && state.inputPesan.isNotBlank(),
                    modifier = Modifier
                        .size(54.dp)
                        .semantics { contentDescription = "Kirim" },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    if (state.mengirim) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RiwayatContextualAI(
    daftarPercakapan: List<ConversationSummaryDto>,
    percakapanAktifId: Int?,
    memuat: Boolean,
    mengirim: Boolean,
    onPercakapanBaru: () -> Unit,
    onPilihPercakapan: (Int) -> Unit
) {
    if (memuat && daftarPercakapan.isEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )

            Text(
                text = "Memuat riwayat percakapan...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else if (daftarPercakapan.isNotEmpty()) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "RIWAYAT PERCAKAPAN",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "chat_baru") {
                    FilterChip(
                        selected = percakapanAktifId == null,
                        onClick = onPercakapanBaru,
                        enabled = !mengirim,
                        label = {
                            Text("Sesi Baru")
                        }
                    )
                }

                items(
                    items = daftarPercakapan,
                    key = { "percakapan_${it.id}" }
                ) { percakapan ->
                    FilterChip(
                        selected = percakapanAktifId == percakapan.id.toInt(),
                        onClick = {
                            onPilihPercakapan(percakapan.id.toInt())
                        },
                        enabled = !mengirim,
                        label = {
                            Text(
                                text = percakapan.title.ifBlank {
                                    "Sesi #${percakapan.id}"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PanduanTanyaKontekstual(
    percakapanAktifId: Int?,
    onPilihSaran: (String) -> Unit
) {
    val saranPertanyaan = listOf(
        "Buatkan ringkasan poin-poin utama dari materi ini.",
        "Jelaskan konsep paling penting dalam materi ini dengan bahasa sederhana.",
        "Apa saja istilah kunci yang perlu saya pahami dari materi ini?"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (percakapanAktifId != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Melanjutkan sesi percakapan #$percakapanAktifId. Ketik pertanyaanmu di bawah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Mulai Diskusi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Pilih salah satu pertanyaan berikut atau tulis pertanyaanmu sendiri.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        saranPertanyaan.forEachIndexed { index, saran ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onPilihSaran(saran)
                    },
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${index + 1}",
                            modifier = Modifier.padding(
                                horizontal = 11.dp,
                                vertical = 8.dp
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = saran,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun TampilanHasilChatContextual(
    hasil: ChatResult
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        hasil.userMessage?.let { pesanUser ->
            BubblePesanContextual(
                pesan = pesanUser,
                isUser = true,
                foundInMaterial = null
            )
        }

        hasil.assistantMessage?.let { pesanAi ->
            BubblePesanContextual(
                pesan = pesanAi,
                isUser = false,
                foundInMaterial = pesanAi.foundInMaterial
                    ?: hasil.foundInMaterial
            )
        }
    }
}

@Composable
private fun BubblePesanContextual(
    pesan: ChatMessageDto,
    isUser: Boolean,
    foundInMaterial: Boolean?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Surface(
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) {
                null
            } else {
                BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 5.dp,
                bottomEnd = if (isUser) 5.dp else 18.dp
            ),
            modifier = Modifier.fillMaxWidth(0.9f),
            shadowElevation = if (isUser) 0.dp else 1.dp
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) "Kamu" else "StudyPilot AI",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isUser) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )

                    if (!isUser && foundInMaterial != null) {
                        Surface(
                            color = if (foundInMaterial) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (foundInMaterial) {
                                    "Sesuai Materi"
                                } else {
                                    "Penjelasan Umum"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = if (foundInMaterial) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                },
                                modifier = Modifier.padding(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                )
                            )
                        }
                    }
                }

                Text(
                    text = pesan.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                pesan.createdAt?.let { waktu ->
                    Text(
                        text = waktu,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUser) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}