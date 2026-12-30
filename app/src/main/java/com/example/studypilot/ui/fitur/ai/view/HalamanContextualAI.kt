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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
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
        stringResource(R.string.contextual_ai_material_fallback, state.materiId)
    }
    val sendLabel = stringResource(R.string.contextual_ai_send)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.contextual_ai_title),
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
                        contentDescription = stringResource(R.string.contextual_ai_new_chat),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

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
                .padding(
                    horizontal = dimensionResource(R.dimen.ai_padding_16),
                    vertical = dimensionResource(R.dimen.ai_padding_16)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_16))
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_18))
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_16)),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_12))
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_12))
                    ) {
                        Text(
                            text = stringResource(R.string.contextual_ai_badge),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.ai_padding_12),
                                vertical = dimensionResource(R.dimen.ai_padding_10)
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_5))
                    ) {
                        Text(
                            text = stringResource(R.string.contextual_ai_mode_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = stringResource(R.string.contextual_ai_mode_desc, judulMateri),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            state.pesanError?.let { pesan ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_14))
                ) {
                    Row(
                        modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_12)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_8))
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
                                contentDescription = stringResource(R.string.contextual_ai_reload),
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            val hasilChat = state.hasilChat

            if (hasilChat != null) {
                TampilanHasilChatContextual(hasil = hasilChat)
            } else {
                PanduanTanyaKontekstual(
                    percakapanAktifId = state.percakapanAktifId,
                    onPilihSaran = viewModel::ubahInput
                )
            }

            if (state.mengirim) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_14)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_14)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_12))
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.ai_progress_size)),
                            strokeWidth = dimensionResource(R.dimen.ai_progress_stroke)
                        )

                        Text(
                            text = stringResource(R.string.contextual_ai_analyzing),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = dimensionResource(R.dimen.ai_elevation_4)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.ai_padding_16),
                        vertical = dimensionResource(R.dimen.ai_padding_12)
                    ),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_10))
            ) {
                OutlinedTextField(
                    value = state.inputPesan,
                    onValueChange = viewModel::ubahInput,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(stringResource(R.string.contextual_ai_input_placeholder))
                    },
                    enabled = !state.mengirim,
                    maxLines = 4,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_16)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { kirimDanTutupKeyboard() })
                )

                Button(
                    onClick = kirimDanTutupKeyboard,
                    enabled = !state.mengirim && state.inputPesan.isNotBlank(),
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.ai_send_button_size))
                        .semantics { contentDescription = sendLabel },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_16)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    if (state.mengirim) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.ai_progress_size)),
                            strokeWidth = dimensionResource(R.dimen.ai_progress_stroke),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = sendLabel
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
                .padding(
                    horizontal = dimensionResource(R.dimen.ai_padding_16),
                    vertical = dimensionResource(R.dimen.ai_padding_14)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_10))
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ai_progress_small)),
                strokeWidth = dimensionResource(R.dimen.ai_progress_stroke)
            )

            Text(
                text = stringResource(R.string.contextual_ai_loading_history),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else if (daftarPercakapan.isNotEmpty()) {
        Column(
            modifier = Modifier.padding(vertical = dimensionResource(R.dimen.ai_padding_8)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_6))
        ) {
            Text(
                text = stringResource(R.string.contextual_ai_history_header),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.ai_padding_16)),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.ai_padding_16)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_8))
            ) {
                item(key = "chat_baru") {
                    FilterChip(
                        selected = percakapanAktifId == null,
                        onClick = onPercakapanBaru,
                        enabled = !mengirim,
                        label = { Text(stringResource(R.string.contextual_ai_new_session)) }
                    )
                }

                items(
                    items = daftarPercakapan,
                    key = { "percakapan_${it.id}" }
                ) { percakapan ->
                    FilterChip(
                        selected = percakapanAktifId == percakapan.id.toInt(),
                        onClick = { onPilihPercakapan(percakapan.id.toInt()) },
                        enabled = !mengirim,
                        label = {
                            Text(
                                text = percakapan.title.ifBlank {
                                    stringResource(R.string.contextual_ai_session_fallback, percakapan.id)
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
        stringResource(R.string.contextual_ai_suggestion_1),
        stringResource(R.string.contextual_ai_suggestion_2),
        stringResource(R.string.contextual_ai_suggestion_3)
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_14))
    ) {
        if (percakapanAktifId != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_14))
            ) {
                Text(
                    text = stringResource(R.string.contextual_ai_continue_session, percakapanAktifId),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_14))
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_5))
        ) {
            Text(
                text = stringResource(R.string.contextual_ai_start_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.contextual_ai_start_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        saranPertanyaan.forEachIndexed { index, saran ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPilihSaran(saran) },
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    dimensionResource(R.dimen.ai_border_width),
                    MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_16))
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_15)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_12))
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_10))
                    ) {
                        Text(
                            text = "${index + 1}",
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.ai_padding_11),
                                vertical = dimensionResource(R.dimen.ai_padding_8)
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
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_14))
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
                foundInMaterial = pesanAi.foundInMaterial ?: hasil.foundInMaterial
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
    val radiusLarge = dimensionResource(R.dimen.ai_radius_18)
    val radiusSmall = dimensionResource(R.dimen.ai_radius_5)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(
                dimensionResource(R.dimen.ai_border_width),
                MaterialTheme.colorScheme.outlineVariant
            ),
            shape = RoundedCornerShape(
                topStart = radiusLarge,
                topEnd = radiusLarge,
                bottomStart = if (isUser) radiusLarge else radiusSmall,
                bottomEnd = if (isUser) radiusSmall else radiusLarge
            ),
            modifier = Modifier.fillMaxWidth(0.9f),
            shadowElevation = if (isUser) dimensionResource(R.dimen.ai_elevation_0) else dimensionResource(R.dimen.ai_elevation_1)
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_14)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_9))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) {
                            stringResource(R.string.contextual_ai_sender_user)
                        } else {
                            stringResource(R.string.contextual_ai_sender_ai)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )

                    if (!isUser && foundInMaterial != null) {
                        Surface(
                            color = if (foundInMaterial) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_8))
                        ) {
                            Text(
                                text = if (foundInMaterial) {
                                    stringResource(R.string.contextual_ai_in_material)
                                } else {
                                    stringResource(R.string.contextual_ai_general_explanation)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = if (foundInMaterial) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                },
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.ai_padding_8),
                                    vertical = dimensionResource(R.dimen.ai_padding_4)
                                )
                            )
                        }
                    }
                }

                Text(
                    text = pesan.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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