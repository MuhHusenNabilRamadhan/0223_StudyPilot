package com.example.studypilot.ui.fitur.latihan.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.latihan.viewmodel.JenisLatihan
import com.example.studypilot.ui.fitur.latihan.viewmodel.MulaiViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun MulaiScreen(
    viewModel: MulaiViewModel,
    onBack: () -> Unit = {},
    onMulaiPractice: (materialId: Int?, topicId: Int?) -> Unit = { _, _ -> },
    onMulaiQuiz: (materialId: Int?, topicId: Int?) -> Unit = { _, _ -> }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.jenisLatihan) {
        when (state.jenisLatihan) {
            JenisLatihan.PRACTICE -> {
                viewModel.resetPilihan()
                onMulaiPractice(state.materialId, state.topicId)
            }

            JenisLatihan.QUIZ -> {
                viewModel.resetPilihan()
                onMulaiQuiz(state.materialId, state.topicId)
            }

            null -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.mulai_title),
            subjudul = stringResource(R.string.mulai_subtitle),
            onBack = onBack,
            backContentDescription = stringResource(R.string.action_back)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = dimensionResource(R.dimen.mulai_screen_horizontal),
                    vertical = dimensionResource(R.dimen.mulai_screen_vertical)
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.mulai_section_spacing)
            )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.mulai_spacing_8)
                )
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_pill_radius)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.mulai_center_badge),
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.mulai_badge_horizontal_12),
                            vertical = dimensionResource(R.dimen.mulai_badge_vertical_6)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Text(
                    text = stringResource(R.string.mulai_mode_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = stringResource(R.string.mulai_mode_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val infoKonteks = listOfNotNull(
                state.materialId?.let {
                    stringResource(R.string.contextual_ai_material_fallback, it)
                },
                state.topicId?.let {
                    stringResource(R.string.mulai_topic_fallback, it)
                }
            ).joinToString(" • ")

            if (infoKonteks.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_card_radius_16)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            dimensionResource(R.dimen.mulai_card_padding_16)
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.mulai_spacing_12)
                        )
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.mulai_card_radius_10)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.mulai_target_badge),
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.mulai_badge_horizontal_10),
                                    vertical = dimensionResource(R.dimen.mulai_badge_vertical_8)
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.mulai_spacing_3)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.mulai_context_title),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )

                            Text(
                                text = infoKonteks,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            state.errorMessage?.let { pesan ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_card_radius_14)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(
                            dimensionResource(R.dimen.mulai_card_padding_16)
                        )
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.mulai_spacing_14)
                )
            ) {
                Text(
                    text = stringResource(R.string.mulai_type_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                KartuModeLatihan(
                    badge = stringResource(R.string.mulai_practice_badge),
                    judul = stringResource(R.string.mulai_practice_title),
                    deskripsi = stringResource(R.string.mulai_practice_desc),
                    teksTombol = stringResource(R.string.mulai_practice_button),
                    isUtama = false,
                    onPilih = viewModel::pilihPractice
                )

                KartuModeLatihan(
                    badge = stringResource(R.string.mulai_quiz_badge),
                    judul = stringResource(R.string.mulai_quiz_title),
                    deskripsi = stringResource(R.string.mulai_quiz_desc),
                    teksTombol = stringResource(R.string.mulai_quiz_button),
                    isUtama = true,
                    onPilih = viewModel::pilihQuiz
                )
            }

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.mulai_spacing_8)
                )
            )
        }
    }
}

@Composable
private fun KartuModeLatihan(
    badge: String,
    judul: String,
    deskripsi: String,
    teksTombol: String,
    isUtama: Boolean,
    onPilih: () -> Unit
) {
    val warnaLatar = if (isUtama) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val warnaBorder = if (isUtama) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        color = warnaLatar,
        border = BorderStroke(
            dimensionResource(R.dimen.mulai_border_width),
            warnaBorder
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.mulai_card_radius_20)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPilih)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.mulai_card_padding_20)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.mulai_spacing_14)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isUtama) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_card_radius_8)
                    )
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.mulai_badge_horizontal_10),
                            vertical = dimensionResource(R.dimen.mulai_badge_vertical_6)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isUtama) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }

                if (isUtama) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.mulai_pill_radius)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.mulai_quiz_eval_chip),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.mulai_badge_horizontal_10),
                                vertical = dimensionResource(R.dimen.mulai_badge_vertical_5)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }
            }

            Text(
                text = judul,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = deskripsi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            if (isUtama) {
                Button(
                    onClick = onPilih,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.mulai_button_height)),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_card_radius_12)
                    )
                ) {
                    Text(
                        text = teksTombol,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onPilih,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.mulai_button_height)),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.mulai_card_radius_12)
                    )
                ) {
                    Text(
                        text = teksTombol,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}