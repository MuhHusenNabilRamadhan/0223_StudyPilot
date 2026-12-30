package com.example.studypilot.ui.fitur.latihan.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.data.modeldata.EvaluationDto
import com.example.studypilot.data.modeldata.RecommendationDto
import com.example.studypilot.ui.fitur.latihan.viewmodel.HasilViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun HasilScreen(
    viewModel: HasilViewModel,
    quizId: Int? = null,
    evaluationId: Int? = null,
    onBack: () -> Unit = {},
    onKlikRekomendasi: (RecommendationDto) -> Unit = {},
    onKembaliKeDashboard: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val retryLabel = stringResource(R.string.button_retry)
    val homeLabel = stringResource(R.string.hasil_back_dashboard)

    LaunchedEffect(quizId, evaluationId) {
        if (state.evaluation == null && !state.isLoading) {
            when {
                evaluationId != null && evaluationId > 0 -> {
                    viewModel.loadEvaluationDetail(evaluationId)
                }

                quizId != null && quizId > 0 -> {
                    viewModel.loadQuizResult(quizId)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.hasil_title),
            subjudul = stringResource(R.string.hasil_subtitle),
            onBack = onBack,
            backContentDescription = stringResource(R.string.action_back)
        )

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.hasil_spacing_14)
                        )
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.hasil_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            state.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.hasil_card_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.hasil_card_radius_20)
                        ),
                        tonalElevation = dimensionResource(R.dimen.hasil_elevation_2)
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.hasil_card_padding_24)
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.hasil_spacing_14)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.hasil_error_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = {
                                    viewModel.clearError()
                                    when {
                                        evaluationId != null && evaluationId > 0 -> {
                                            viewModel.loadEvaluationDetail(evaluationId)
                                        }

                                        quizId != null && quizId > 0 -> {
                                            viewModel.loadQuizResult(quizId)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.hasil_card_radius_12)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { contentDescription = retryLabel }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = retryLabel
                                )
                            }
                        }
                    }
                }
            }

            state.evaluation != null -> {
                val evaluasi = state.evaluation!!

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(R.dimen.hasil_screen_padding),
                        vertical = dimensionResource(R.dimen.hasil_screen_padding)
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.hasil_section_spacing)
                    )
                ) {
                    // Skor utama
                    item {
                        KartuSkorEvaluasi(evaluasi = evaluasi)
                    }

                    // Analisis kemampuan
                    if (evaluasi.abilityAnalysis.isNotBlank()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.hasil_card_radius_18)
                                ),
                                tonalElevation = dimensionResource(R.dimen.hasil_elevation_1)
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.hasil_card_padding_18)
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.hasil_spacing_10)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.hasil_analysis_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = evaluasi.abilityAnalysis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Rekomendasi belajar
                    if (evaluasi.learningRecommendations.isNotEmpty()) {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.hasil_spacing_4)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.hasil_recommendation_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Text(
                                    text = stringResource(R.string.hasil_recommendation_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = evaluasi.learningRecommendations,
                            key = { "rek_${it.id}_${it.title}" }
                        ) { rekomendasi ->
                            ItemRekomendasiEvaluasi(
                                rekomendasi = rekomendasi,
                                onKlik = {
                                    onKlikRekomendasi(rekomendasi)
                                }
                            )
                        }
                    }

                    // Tombol kembali ke dashboard (icon-only)
                    item {
                        Spacer(
                            modifier = Modifier.height(
                                dimensionResource(R.dimen.hasil_spacing_4)
                            )
                        )

                        Button(
                            onClick = onKembaliKeDashboard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.hasil_button_height))
                                .semantics { contentDescription = homeLabel },
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.hasil_card_radius_14)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = homeLabel
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(
                                dimensionResource(R.dimen.hasil_spacing_12)
                            )
                        )
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.hasil_card_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.hasil_card_radius_18)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.hasil_empty),
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.hasil_card_padding_24)
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuSkorEvaluasi(
    evaluasi: EvaluationDto
) {
    val persentase = if (evaluasi.maxScore > 0) {
        (evaluasi.score.toFloat() / evaluasi.maxScore.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.hasil_card_radius_22)
        )
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.hasil_card_padding_20)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.hasil_spacing_16)
            )
        ) {
            Text(
                text = stringResource(R.string.hasil_summary_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = evaluasi.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.hasil_spacing_4)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.hasil_final_score),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${evaluasi.score} / ${evaluasi.maxScore}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.hasil_card_radius_12)
                    )
                ) {
                    Text(
                        text = evaluasi.masteryCategory,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.hasil_badge_horizontal),
                            vertical = dimensionResource(R.dimen.hasil_badge_vertical)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.hasil_spacing_8)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.hasil_mastery_progress),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${(persentase * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                LinearProgressIndicator(
                    progress = { persentase },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.hasil_progress_height)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                    alpha = 0.18f
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InformasiSkor(
                    label = stringResource(R.string.hasil_correct),
                    value = evaluasi.correctCount.toString()
                )

                InformasiSkor(
                    label = stringResource(R.string.hasil_wrong),
                    value = evaluasi.wrongCount.toString()
                )

                InformasiSkor(
                    label = stringResource(R.string.hasil_level),
                    value = evaluasi.difficulty
                )
            }

            evaluasi.nextRecommendedDifficulty?.let { saranLevel ->
                if (saranLevel.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.hasil_next_level, saranLevel),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            evaluasi.createdAt?.let { waktu ->
                Text(
                    text = waktu,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = 0.75f
                    )
                )
            }
        }
    }
}

@Composable
private fun InformasiSkor(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.hasil_spacing_4)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                alpha = 0.75f
            )
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun ItemRekomendasiEvaluasi(
    rekomendasi: RecommendationDto,
    onKlik: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.hasil_card_radius_16)
        ),
        tonalElevation = dimensionResource(R.dimen.hasil_elevation_1)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.hasil_card_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.hasil_spacing_8)
            )
        ) {
            Text(
                text = rekomendasi.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (rekomendasi.description.isNotBlank()) {
                Text(
                    text = rekomendasi.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            rekomendasi.reason?.let { alasan ->
                if (alasan.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.hasil_reason, alasan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rekomendasi.suggestedDifficulty?.let {
                        stringResource(R.string.hasil_suggested_level, it)
                    } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(onClick = onKlik) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.hasil_next),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}