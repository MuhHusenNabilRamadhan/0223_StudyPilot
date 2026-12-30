package com.example.studypilot.ui.fitur.riwayat.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.data.modeldata.AiConversationHistoryItemDto
import com.example.studypilot.data.modeldata.LastStudiedMaterialDto
import com.example.studypilot.data.modeldata.LatestEvaluationSummaryDto
import com.example.studypilot.data.modeldata.PracticeHistoryItemDto
import com.example.studypilot.data.modeldata.QuizHistoryItemDto
import com.example.studypilot.ui.fitur.riwayat.viewmodel.RiwayatUiState
import com.example.studypilot.ui.fitur.riwayat.viewmodel.RiwayatViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

private enum class FilterRiwayat(@StringRes val labelRes: Int) {
    SEMUA(R.string.riwayat_filter_all),
    LATIHAN(R.string.riwayat_filter_practice),
    KUIS(R.string.riwayat_filter_quiz),
    AI(R.string.riwayat_filter_ai),
    EVALUASI(R.string.riwayat_filter_evaluation)
}

@Composable
fun RiwayatScreen(
    viewModel: RiwayatViewModel,
    onBack: () -> Unit = {},
    onBukaMateri: (Long) -> Unit = {},
    onBukaHasilEvaluasi: (Long) -> Unit = {},
    onBukaPercakapanAI: (AiConversationHistoryItemDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var filterAktif by remember { mutableStateOf(FilterRiwayat.SEMUA) }
    val retryLabel = stringResource(R.string.button_retry)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.riwayat_title),
            subjudul = stringResource(R.string.riwayat_subtitle),
            onBack = onBack,
            backContentDescription = stringResource(R.string.action_back),
            actions = {
                IconButton(onClick = viewModel::muat) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.riwayat_reload),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        when (val currentState = state) {
            is RiwayatUiState.Memuat -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.riwayat_spacing_14)
                        )
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = stringResource(R.string.riwayat_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is RiwayatUiState.Gagal -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.riwayat_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.riwayat_radius_20)
                        ),
                        tonalElevation = dimensionResource(R.dimen.riwayat_elevation_2)
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.riwayat_padding_24)
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.riwayat_spacing_14)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.riwayat_error_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = currentState.pesan,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = viewModel::muat,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { contentDescription = retryLabel },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.riwayat_radius_12)
                                )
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

            is RiwayatUiState.Berhasil -> {
                val data = currentState.data

                val semuaKosong =
                    data.lastStudiedMaterial == null &&
                            data.practiceHistory.isEmpty() &&
                            data.quizHistory.isEmpty() &&
                            data.aiConversations.isEmpty() &&
                            data.previousEvaluations.isEmpty()

                if (semuaKosong) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(dimensionResource(R.dimen.riwayat_padding_24)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.riwayat_radius_20)
                            ),
                            tonalElevation = dimensionResource(R.dimen.riwayat_elevation_1)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.riwayat_padding_24)
                                ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.riwayat_spacing_10)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.riwayat_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = stringResource(R.string.riwayat_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    // Filter kategori
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = dimensionResource(R.dimen.riwayat_screen_horizontal),
                            vertical = dimensionResource(R.dimen.riwayat_filter_vertical)
                        ),
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.riwayat_spacing_9)
                        )
                    ) {
                        items(FilterRiwayat.entries) { filter ->
                            FilterChip(
                                selected = filterAktif == filter,
                                onClick = { filterAktif = filter },
                                label = {
                                    Text(
                                        text = stringResource(filter.labelRes),
                                        fontWeight = if (filterAktif == filter) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.riwayat_radius_12)
                                )
                            )
                        }
                    }

                    val adaDataFilter = when (filterAktif) {
                        FilterRiwayat.SEMUA -> true
                        FilterRiwayat.LATIHAN -> data.practiceHistory.isNotEmpty()
                        FilterRiwayat.KUIS -> data.quizHistory.isNotEmpty()
                        FilterRiwayat.AI -> data.aiConversations.isNotEmpty()
                        FilterRiwayat.EVALUASI -> data.previousEvaluations.isNotEmpty()
                    }

                    if (!adaDataFilter) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(R.dimen.riwayat_padding_24)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.riwayat_radius_18)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.riwayat_padding_24)
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.riwayat_spacing_8)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.riwayat_filter_empty_title,
                                            stringResource(filterAktif.labelRes)
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = stringResource(R.string.riwayat_filter_empty_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                horizontal = dimensionResource(R.dimen.riwayat_screen_horizontal),
                                vertical = dimensionResource(R.dimen.riwayat_list_vertical)
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.riwayat_spacing_14)
                            )
                        ) {
                            if (filterAktif == FilterRiwayat.SEMUA) {
                                data.lastStudiedMaterial?.let { materi ->
                                    item {
                                        KartuRiwayatTerakhirDipelajari(
                                            materi = materi,
                                            onBukaMateri = {
                                                onBukaMateri(materi.id)
                                            }
                                        )
                                    }
                                }
                            }

                            if (
                                (filterAktif == FilterRiwayat.SEMUA ||
                                        filterAktif == FilterRiwayat.LATIHAN) &&
                                data.practiceHistory.isNotEmpty()
                            ) {
                                item {
                                    JudulBagianRiwayat(
                                        judul = stringResource(R.string.riwayat_section_practice),
                                        jumlah = data.practiceHistory.size
                                    )
                                }

                                items(
                                    items = data.practiceHistory,
                                    key = { "practice_${it.id}" }
                                ) { item ->
                                    ItemRiwayatLatihan(
                                        item = item,
                                        onBukaMateri = {
                                            onBukaMateri(item.materialId)
                                        }
                                    )
                                }
                            }

                            if (
                                (filterAktif == FilterRiwayat.SEMUA ||
                                        filterAktif == FilterRiwayat.KUIS) &&
                                data.quizHistory.isNotEmpty()
                            ) {
                                item {
                                    JudulBagianRiwayat(
                                        judul = stringResource(R.string.riwayat_section_quiz),
                                        jumlah = data.quizHistory.size
                                    )
                                }

                                items(
                                    items = data.quizHistory,
                                    key = { "quiz_${it.id}" }
                                ) { item ->
                                    ItemRiwayatKuis(
                                        item = item,
                                        onKlik = {
                                            val idTujuan = item.evaluationId

                                            if (idTujuan != null) {
                                                onBukaHasilEvaluasi(idTujuan)
                                            } else {
                                                onBukaMateri(item.materialId)
                                            }
                                        }
                                    )
                                }
                            }

                            if (
                                (filterAktif == FilterRiwayat.SEMUA ||
                                        filterAktif == FilterRiwayat.AI) &&
                                data.aiConversations.isNotEmpty()
                            ) {
                                item {
                                    JudulBagianRiwayat(
                                        judul = stringResource(R.string.riwayat_section_ai),
                                        jumlah = data.aiConversations.size
                                    )
                                }

                                items(
                                    items = data.aiConversations,
                                    key = { "ai_${it.id}" }
                                ) { percakapan ->
                                    ItemRiwayatAI(
                                        percakapan = percakapan,
                                        onKlik = {
                                            onBukaPercakapanAI(percakapan)
                                        }
                                    )
                                }
                            }

                            if (
                                (filterAktif == FilterRiwayat.SEMUA ||
                                        filterAktif == FilterRiwayat.EVALUASI) &&
                                data.previousEvaluations.isNotEmpty()
                            ) {
                                item {
                                    JudulBagianRiwayat(
                                        judul = stringResource(R.string.riwayat_section_evaluation),
                                        jumlah = data.previousEvaluations.size
                                    )
                                }

                                items(
                                    items = data.previousEvaluations,
                                    key = { "eval_${it.id}" }
                                ) { evaluasi ->
                                    ItemRiwayatEvaluasi(
                                        evaluasi = evaluasi,
                                        onKlik = {
                                            onBukaHasilEvaluasi(evaluasi.id)
                                        }
                                    )
                                }
                            }

                            item {
                                Spacer(
                                    modifier = Modifier.height(
                                        dimensionResource(R.dimen.riwayat_spacing_8)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JudulBagianRiwayat(
    judul: String,
    jumlah: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.riwayat_section_top)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.riwayat_radius_8)
            )
        ) {
            Text(
                text = jumlah.toString(),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.riwayat_badge_horizontal_10),
                    vertical = dimensionResource(R.dimen.riwayat_badge_vertical_4)
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun KartuRiwayatTerakhirDipelajari(
    materi: LastStudiedMaterialDto,
    onBukaMateri: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.riwayat_radius_20)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBukaMateri)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.riwayat_padding_18)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.riwayat_spacing_8)
            )
        ) {
            Text(
                text = stringResource(R.string.riwayat_last_studied_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = materi.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            val info = listOfNotNull(
                materi.courseName,
                materi.topicTitle
            ).joinToString(" • ")

            if (info.isNotBlank()) {
                Text(
                    text = info,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                        alpha = 0.85f
                    )
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.riwayat_open_material),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun ItemRiwayatLatihan(
    item: PracticeHistoryItemDto,
    onBukaMateri: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.riwayat_radius_16)
        ),
        tonalElevation = dimensionResource(R.dimen.riwayat_elevation_1),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBukaMateri)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.riwayat_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.riwayat_spacing_8)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.materialTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = stringResource(
                        R.string.riwayat_score_format,
                        item.score.toString()
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (item.topicTitle.isNotBlank()) {
                Text(
                    text = stringResource(
                        R.string.riwayat_topic_format,
                        item.topicTitle
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        R.string.riwayat_practice_correct_count,
                        item.correctCount,
                        item.totalQuestions
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                item.createdAt?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemRiwayatKuis(
    item: QuizHistoryItemDto,
    onKlik: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.riwayat_radius_16)
        ),
        tonalElevation = dimensionResource(R.dimen.riwayat_elevation_1),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.riwayat_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.riwayat_spacing_8)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.materialTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = stringResource(
                        R.string.riwayat_score_format,
                        item.score.toString()
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (item.topicTitle.isNotBlank()) {
                Text(
                    text = stringResource(
                        R.string.riwayat_topic_format,
                        item.topicTitle
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.masteryCategory} • ${item.difficulty}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                item.createdAt?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemRiwayatAI(
    percakapan: AiConversationHistoryItemDto,
    onKlik: () -> Unit
) {
    val labelTipe = if (percakapan.aiType == "contextual") {
        stringResource(R.string.riwayat_ai_type_contextual)
    } else {
        stringResource(R.string.riwayat_ai_type_rule_based)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.riwayat_radius_16)
        ),
        tonalElevation = dimensionResource(R.dimen.riwayat_elevation_1),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.riwayat_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.riwayat_spacing_8)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = percakapan.title.ifBlank {
                        stringResource(R.string.riwayat_ai_untitled)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.riwayat_radius_8)
                    )
                ) {
                    Text(
                        text = labelTipe,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.riwayat_badge_horizontal_9),
                            vertical = dimensionResource(R.dimen.riwayat_badge_vertical_5)
                        )
                    )
                }
            }

            percakapan.lastMessage?.let { pesan ->
                if (pesan.isNotBlank()) {
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            percakapan.updatedAt?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ItemRiwayatEvaluasi(
    evaluasi: LatestEvaluationSummaryDto,
    onKlik: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.riwayat_radius_16)
        ),
        tonalElevation = dimensionResource(R.dimen.riwayat_elevation_1),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.riwayat_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.riwayat_spacing_8)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = evaluasi.topicTitle
                        ?: stringResource(
                            R.string.riwayat_evaluation_fallback,
                            evaluasi.quizId.toString()
                        ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = stringResource(
                        R.string.riwayat_score_format,
                        evaluasi.score.toString()
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        R.string.riwayat_evaluation_meta,
                        evaluasi.masteryCategory,
                        evaluasi.difficulty
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                evaluasi.createdAt?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}