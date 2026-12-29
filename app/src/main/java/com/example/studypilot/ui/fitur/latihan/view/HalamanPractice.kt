package com.example.studypilot.ui.fitur.latihan.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.data.modeldata.PracticeAnswerFeedbackDto
import com.example.studypilot.data.modeldata.PracticeResultDto
import com.example.studypilot.data.modeldata.PracticeResultItemDto
import com.example.studypilot.data.modeldata.QuestionOptionDto
import com.example.studypilot.ui.fitur.latihan.viewmodel.PracticeViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot
import com.example.studypilot.ui.theme.*

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val totalSoalHeader = state.session?.questions?.size ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = state.session?.title ?: "Latihan Soal",
            subjudul = "Latihan interaktif",
            onBack = onBack,
            backEnabled = !state.isSubmittingAnswer && !state.isLoadingResult,
            actions = {
                if (totalSoalHeader > 0 && state.finalResult == null) {
                    Surface(
                        color = SurfaceLightBlue,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${state.currentIndex + 1}/$totalSoalHeader",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                }
            }
        )

        when {
            state.isLoading || state.isLoadingResult -> {
                TampilanMemuatPractice(
                    pesan = if (state.isLoadingResult) {
                        "Menyusun hasil latihan..."
                    } else {
                        "Menyiapkan soal latihan..."
                    }
                )
            }

            state.errorMessage != null -> {
                TampilanErrorPractice(
                    pesan = state.errorMessage.orEmpty(),
                    onCobaLagi = viewModel::startPractice
                )
            }

            state.finalResult != null -> {
                TampilanHasilAkhirPractice(
                    hasil = state.finalResult!!,
                    onUlangi = viewModel::startPractice,
                    onSelesai = onBack
                )
            }

            state.session != null -> {
                val session = state.session!!
                val question = session.questions.getOrNull(state.currentIndex)

                if (question == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Soal latihan tidak tersedia.",
                            color = TextSecondaryGray
                        )
                    }
                } else {
                    val totalSoal = session.questions.size
                    val isSoalTerakhir =
                        state.currentIndex == totalSoal - 1

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Progress latihan
                        Column(
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progres Latihan",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )

                                Text(
                                    text = "${state.currentIndex + 1} dari $totalSoal soal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondaryGray
                                )
                            }

                            LinearProgressIndicator(
                                progress = {
                                    ((state.currentIndex + 1).toFloat() /
                                            totalSoal.toFloat()).coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MediumBlueSecondary,
                                trackColor = BorderLightBlue
                            )
                        }

                        // Pertanyaan
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = PureWhite,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, BorderLightBlue),
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    color = SurfaceLightBlue,
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text(
                                        text = "PERTANYAAN ${question.questionNumber}",
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 7.dp
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MediumBlueSecondary
                                    )
                                }

                                Text(
                                    text = question.questionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextDarkNavy
                                )

                                Text(
                                    text = "Pilih satu jawaban yang paling tepat.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondaryGray
                                )
                            }
                        }

                        // Pilihan jawaban
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Pilihan Jawaban",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )

                            question.options.forEach { opsi ->
                                ItemOpsiPractice(
                                    opsi = opsi,
                                    isSelected = state.selectedOptionKey == opsi.key,
                                    feedback = state.currentFeedback,
                                    enabled = state.currentFeedback == null &&
                                            !state.isSubmittingAnswer,
                                    onClick = {
                                        viewModel.selectOption(opsi.key)
                                    }
                                )
                            }
                        }

                        // Umpan balik
                        state.currentFeedback?.let { feedback ->
                            KartuUmpanBalikPractice(feedback)
                        }

                        // Galat aksi
                        state.actionError?.let { pesan ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = ErrorSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pesan,
                                        color = ErrorRed,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        // Tombol aksi (icon-only)
                        if (state.currentFeedback == null) {
                            Button(
                                onClick = viewModel::submitCurrentAnswer,
                                enabled = !state.isSubmittingAnswer &&
                                        state.selectedOptionKey != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .semantics { contentDescription = "Periksa Jawaban" },
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary
                                )
                            ) {
                                if (state.isSubmittingAnswer) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(21.dp),
                                        strokeWidth = 2.dp,
                                        color = PureWhite
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Periksa Jawaban"
                                    )
                                }
                            }
                        } else {
                            val labelNext = if (isSoalTerakhir) {
                                "Lihat Hasil Akhir"
                            } else {
                                "Soal Berikutnya"
                            }

                            Button(
                                onClick = viewModel::nextOrFinish,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .semantics { contentDescription = labelNext },
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = if (isSoalTerakhir) {
                                        Icons.Default.Check
                                    } else {
                                        Icons.AutoMirrored.Filled.ArrowForward
                                    },
                                    contentDescription = labelNext
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TampilanMemuatPractice(pesan: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MediumBlueSecondary
            )

            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )
        }
    }
}

@Composable
private fun TampilanErrorPractice(
    pesan: String,
    onCobaLagi: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PureWhite,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BorderLightBlue)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Soal Belum Tersedia",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )

                Text(
                    text = pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray
                )

                Button(
                    onClick = onCobaLagi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Coba Lagi" },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary
                    )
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

@Composable
private fun ItemOpsiPractice(
    opsi: QuestionOptionDto,
    isSelected: Boolean,
    feedback: PracticeAnswerFeedbackDto?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val isCorrectOption =
        feedback != null && opsi.key == feedback.correctAnswer

    val isWrongSelected =
        feedback != null && isSelected && !feedback.isCorrect

    val containerColor = when {
        isCorrectOption -> SuccessSurface
        isWrongSelected -> ErrorSurface
        isSelected -> SurfaceTintBlue
        else -> PureWhite
    }

    val borderColor = when {
        isCorrectOption -> SuccessGreen
        isWrongSelected -> ErrorRed
        isSelected -> MediumBlueSecondary
        else -> BorderLightBlue
    }

    val keyBackground = when {
        isCorrectOption -> SuccessGreen
        isWrongSelected -> ErrorRed
        isSelected -> NavyPrimary
        else -> SurfaceLightBlue
    }

    val keyTextColor = when {
        isCorrectOption || isWrongSelected || isSelected -> PureWhite
        else -> NavyPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        color = containerColor,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(
            width = if (isSelected || isCorrectOption) 1.8.dp else 1.dp,
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(keyBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opsi.key,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = keyTextColor
                )
            }

            Text(
                text = opsi.text,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isCorrectOption) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = TextDarkNavy
            )

            when {
                isCorrectOption -> {
                    Text(
                        text = "Benar",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }

                isWrongSelected -> {
                    Text(
                        text = "Salah",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuUmpanBalikPractice(
    feedback: PracticeAnswerFeedbackDto
) {
    val containerColor = if (feedback.isCorrect) {
        SuccessSurface
    } else {
        ErrorSurface
    }

    val accentColor = if (feedback.isCorrect) {
        SuccessGreen
    } else {
        ErrorRed
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            accentColor.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (feedback.isCorrect) {
                    "Jawaban Benar!"
                } else {
                    "Jawaban Kurang Tepat"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )

            if (!feedback.isCorrect) {
                Text(
                    text = "Jawaban benar: ${feedback.correctAnswer}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDarkNavy
                )
            }

            if (feedback.explanation.isNotBlank()) {
                Text(
                    text = feedback.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDarkNavy
                )
            }

            HorizontalDivider(
                color = accentColor.copy(alpha = 0.2f)
            )

            Text(
                text = "Benar sementara: ${feedback.currentCorrectCount} dari ${feedback.answeredCount} soal",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondaryGray
            )
        }
    }
}

@Composable
private fun TampilanHasilAkhirPractice(
    hasil: PracticeResultDto,
    onUlangi: () -> Unit,
    onSelesai: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 22.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = NavyPrimary,
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Latihan Selesai",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )

                    Text(
                        text = hasil.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.8f)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SKOR LATIHAN",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite.copy(alpha = 0.75f)
                        )

                        Text(
                            text = "${hasil.score}",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }

                    HorizontalDivider(
                        color = PureWhite.copy(alpha = 0.2f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RingkasanNilaiPractice(
                            label = "Total",
                            nilai = "${hasil.totalQuestions}",
                            warna = PureWhite
                        )

                        RingkasanNilaiPractice(
                            label = "Benar",
                            nilai = "${hasil.correctCount}",
                            warna = Color(0xFF8BE0B0)
                        )

                        RingkasanNilaiPractice(
                            label = "Salah",
                            nilai = "${hasil.wrongCount}",
                            warna = Color(0xFFFFB0B0)
                        )
                    }
                }
            }
        }

        if (hasil.items.isNotEmpty()) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Pembahasan Soal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )

                    Text(
                        text = "Pelajari kembali jawaban dan penjelasan setiap soal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray
                    )
                }
            }

            items(
                hasil.items,
                key = { "review_${it.questionNumber}" }
            ) { item ->
                ItemPembahasanPractice(item)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onUlangi,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .semantics { contentDescription = "Latihan Lagi" },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NavyPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Latihan Lagi",
                        tint = NavyPrimary
                    )
                }

                Button(
                    onClick = onSelesai,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .semantics { contentDescription = "Selesai" },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selesai"
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RingkasanNilaiPractice(
    label: String,
    nilai: String,
    warna: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite.copy(alpha = 0.75f)
        )

        Text(
            text = nilai,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = warna
        )
    }
}

@Composable
private fun ItemPembahasanPractice(
    item: PracticeResultItemDto
) {
    val isBenar = item.isCorrect
    val warnaAksen = if (isBenar) SuccessGreen else ErrorRed
    val warnaLatarStatus = if (isBenar) SuccessSurface else ErrorSurface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderLightBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SurfaceLightBlue,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "SOAL ${item.questionNumber}",
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MediumBlueSecondary
                    )
                }

                Surface(
                    color = warnaLatarStatus,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isBenar) "Benar" else "Salah",
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = warnaAksen
                    )
                }
            }

            item.questionText?.takeIf { it.isNotBlank() }?.let { teksSoal ->
                Text(
                    text = teksSoal,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDarkNavy
                )
            }

            HorizontalDivider(color = BorderLightBlue)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Jawaban kamu: ${item.selectedAnswer?.takeIf { it.isNotBlank() } ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = warnaAksen,
                    fontWeight = FontWeight.Medium
                )

                if (!isBenar) {
                    Text(
                        text = "Jawaban benar: ${item.correctAnswer?.takeIf { it.isNotBlank() } ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item.explanation?.takeIf { it.isNotBlank() }?.let { penjelasan ->
                Text(
                    text = penjelasan,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryGray
                )
            }
        }
    }
}