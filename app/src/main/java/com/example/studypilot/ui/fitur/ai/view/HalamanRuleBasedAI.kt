package com.example.studypilot.ui.fitur.ai.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.studypilot.ui.fitur.ai.viewmodel.RuleBasedAIViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun RuleBasedAIScreen(
    viewModel: RuleBasedAIViewModel,
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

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
    val sendLabel = stringResource(R.string.contextual_ai_send)

    LaunchedEffect(state.daftarPesan.size) {
        if (state.daftarPesan.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.rule_ai_title),
            subjudul = stringResource(R.string.rule_ai_subtitle),
            onBack = {
                tutupKeyboard()
                onBack()
            }
        )

        if (state.daftarPercakapan.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.rule_ai_horizontal_20),
                        vertical = dimensionResource(R.dimen.ai_padding_12)
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_8))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.rule_ai_history_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = stringResource(R.string.rule_ai_history_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = {
                            tutupKeyboard()
                            viewModel.percakapanBaru()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.rule_ai_new_conversation),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = dimensionResource(R.dimen.rule_ai_history_max_height)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_6))
                ) {
                    items(
                        items = state.daftarPercakapan,
                        key = { it.id }
                    ) { percakapan ->
                        val idPercakapan = percakapan.id.toInt()
                        val terpilih = state.percakapanAktifId == idPercakapan

                        Surface(
                            color = if (terpilih) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                dimensionResource(R.dimen.ai_border_width),
                                if (terpilih) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_12)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tutupKeyboard()
                                    viewModel.pilihPercakapan(idPercakapan)
                                }
                        ) {
                            Text(
                                text = percakapan.title.ifBlank {
                                    stringResource(R.string.rule_ai_conversation_fallback, percakapan.id)
                                },
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.ai_padding_12),
                                    vertical = dimensionResource(R.dimen.ai_padding_10)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (terpilih) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = tutupKeyboard
                )
        ) {
            when {
                state.memuat -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_12))
                    ) {
                        CircularProgressIndicator()

                        Text(
                            text = stringResource(R.string.rule_ai_loading_conversation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                state.daftarPesan.isNotEmpty() -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = dimensionResource(R.dimen.rule_ai_horizontal_18)),
                        reverseLayout = true,
                        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.rule_ai_horizontal_18)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_14))
                    ) {
                        items(
                            items = state.daftarPesan.reversed(),
                            key = { it.key }
                        ) { pesan ->
                            ChatBubble(
                                message = pesan.content,
                                isUser = pesan.isUser
                            )
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center)
                            .padding(horizontal = dimensionResource(R.dimen.rule_ai_horizontal_28)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ai_padding_12))
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.rule_ai_vertical_22))
                        ) {
                            Text(
                                text = stringResource(R.string.contextual_ai_badge),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.rule_ai_vertical_22),
                                    vertical = dimensionResource(R.dimen.ai_padding_16)
                                )
                            )
                        }

                        Text(
                            text = stringResource(R.string.rule_ai_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = stringResource(R.string.rule_ai_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        state.pesanError?.let { pesan ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_12)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.ai_padding_16),
                        vertical = dimensionResource(R.dimen.ai_padding_6)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.ai_padding_12),
                        vertical = dimensionResource(R.dimen.ai_padding_8)
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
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
                        horizontal = dimensionResource(R.dimen.ai_padding_14),
                        vertical = dimensionResource(R.dimen.ai_padding_12)
                    ),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = state.inputPesan,
                    onValueChange = viewModel::ubahInput,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.rule_ai_input_placeholder)) },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_18)),
                    maxLines = 4,
                    enabled = !state.mengirim,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { kirimDanTutupKeyboard() })
                )

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.ai_padding_8)))

                Button(
                    onClick = kirimDanTutupKeyboard,
                    enabled = !state.mengirim && state.inputPesan.isNotBlank(),
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.rule_ai_send_button_size))
                        .semantics { contentDescription = sendLabel },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_14)),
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
private fun ChatBubble(
    message: String,
    isUser: Boolean
) {
    val radiusLarge = dimensionResource(R.dimen.ai_radius_18)
    val radiusSmall = dimensionResource(R.dimen.ai_radius_4)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(dimensionResource(R.dimen.ai_radius_10))
            ) {
                Text(
                    text = stringResource(R.string.contextual_ai_badge),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(dimensionResource(R.dimen.ai_padding_9))
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.ai_padding_8)))
        }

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
            modifier = Modifier.widthIn(max = dimensionResource(R.dimen.rule_ai_bubble_max_width))
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.ai_padding_14),
                    vertical = dimensionResource(R.dimen.ai_padding_12)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}