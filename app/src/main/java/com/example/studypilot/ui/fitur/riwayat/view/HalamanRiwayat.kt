package com.example.studypilot.ui.fitur.riwayat.view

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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.data.modeldata.AiConversationHistoryItemDto
import com.example.studypilot.data.modeldata.LastStudiedMaterialDto
import com.example.studypilot.data.modeldata.LatestEvaluationSummaryDto
import com.example.studypilot.data.modeldata.PracticeHistoryItemDto
import com.example.studypilot.data.modeldata.QuizHistoryItemDto
import com.example.studypilot.ui.fitur.riwayat.viewmodel.RiwayatUiState
import com.example.studypilot.ui.fitur.riwayat.viewmodel.RiwayatViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

private enum class FilterRiwayat(val label: String) {
    SEMUA("Semua"),
    LATIHAN("Latihan"),
    KUIS("Kuis"),
    AI("Percakapan AI"),
    EVALUASI("Evaluasi")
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = "Riwayat Belajar",
            subjudul = "Lihat aktivitas pembelajaranmu",
            onBack = onBack,
            backContentDescription = "Kembali",
            actions = {
                IconButton(onClick = viewModel::muat) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat Ulang",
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Memuat riwayat belajar...",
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
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Riwayat Belum Dapat Dimuat",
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
                                    .semantics { contentDescription = "Coba Lagi" },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Coba Lagi"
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
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Belum Ada Riwayat",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Aktivitas belajar yang kamu lakukan akan muncul di halaman ini.",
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
                            horizontal = 20.dp,
                            vertical = 14.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(FilterRiwayat.entries) { filter ->
                            FilterChip(
                                selected = filterAktif == filter,
                                onClick = { filterAktif = filter },
                                label = {
                                    Text(
                                        text = filter.label,
                                        fontWeight = if (filterAktif == filter) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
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
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Belum Ada ${filterAktif.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = "Belum ada aktivitas pada kategori ini.",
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
                                horizontal = 20.dp,
                                vertical = 8.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                        judul = "Riwayat Latihan",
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
                                        judul = "Riwayat Kuis",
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
                                        judul = "Percakapan AI",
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
                                        judul = "Evaluasi Sebelumnya",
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
                                Spacer(modifier = Modifier.height(8.dp))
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
            .padding(top = 8.dp),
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
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = jumlah.toString(),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBukaMateri)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "TERAKHIR DIPELAJARI",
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
                contentDescription = "Buka Materi",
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
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBukaMateri)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = "Skor: ${item.score}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (item.topicTitle.isNotBlank()) {
                Text(
                    text = "Topik: ${item.topicTitle}",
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
                    text = "Benar ${item.correctCount} dari ${item.totalQuestions} soal",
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
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = "Skor: ${item.score}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (item.topicTitle.isNotBlank()) {
                Text(
                    text = "Topik: ${item.topicTitle}",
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
        "Contextual AI"
    } else {
        "Rule-Based AI"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = percakapan.title.ifBlank {
                        "Percakapan Tanpa Judul"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = labelTipe,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 5.dp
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
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = evaluasi.topicTitle
                        ?: "Evaluasi Kuis #${evaluasi.quizId}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Skor: ${evaluasi.score}",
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
                    text = "${evaluasi.masteryCategory} • Tingkat: ${evaluasi.difficulty}",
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