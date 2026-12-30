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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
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
    val checkAnswerLabel = stringResource(R.string.practice_check_answer)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = state.session?.title ?: stringResource(R.string.practice_title_fallback),
            subjudul = stringResource(R.string.practice_subtitle),
            onBack = onBack,
            backEnabled = !state.isSubmittingAnswer && !state.isLoadingResult,
            actions = {
                if (totalSoalHeader > 0 && state.finalResult == null) {
                    Surface(
                        color = SurfaceLightBlue,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.practice_radius_10)
                        )
                    ) {
                        Text(
                            text = stringResource(
                                R.string.practice_header_counter,
                                state.currentIndex + 1,
                                totalSoalHeader
                            ),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.practice_badge_horizontal_12),
                                vertical = dimensionResource(R.dimen.practice_badge_vertical_7)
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
                        stringResource(R.string.practice_loading_result)
                    } else {
                        stringResource(R.string.practice_loading_questions)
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
                            text = stringResource(R.string.practice_empty),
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
                            .padding(
                                horizontal = dimensionResource(R.dimen.practice_screen_horizontal),
                                vertical = dimensionResource(R.dimen.practice_screen_vertical)
                            ),
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.practice_section_spacing)
                        )
                    ) {
                        // Progress latihan
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.practice_spacing_9)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.practice_progress_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )

                                Text(
                                    text = stringResource(
                                        R.string.practice_progress_counter,
                                        state.currentIndex + 1,
                                        totalSoal
                                    ),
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
                                    .height(dimensionResource(R.dimen.practice_progress_height))
                                    .clip(CircleShape),
                                color = MediumBlueSecondary,
                                trackColor = BorderLightBlue
                            )
                        }

                        // Pertanyaan
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = PureWhite,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.practice_radius_20)
                            ),
                            border = BorderStroke(
                                dimensionResource(R.dimen.practice_border_thin),
                                BorderLightBlue
                            ),
                            shadowElevation = dimensionResource(R.dimen.practice_elevation_1)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.practice_card_padding_20)
                                ),
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.practice_spacing_14)
                                )
                            ) {
                                Surface(
                                    color = SurfaceLightBlue,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.practice_radius_9)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.practice_question_badge,
                                            question.questionNumber
                                        ),
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.practice_badge_horizontal_12),
                                            vertical = dimensionResource(R.dimen.practice_badge_vertical_7)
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
                                    text = stringResource(R.string.practice_select_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondaryGray
                                )
                            }
                        }

                        // Pilihan jawaban
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.practice_spacing_12)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.practice_options_title),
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
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.practice_radius_12)
                                ),
                                border = BorderStroke(
                                    dimensionResource(R.dimen.practice_border_thin),
                                    ErrorRed.copy(alpha = 0.25f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.practice_card_padding_14)
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.practice_spacing_10)
                                    ),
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
                                    .height(dimensionResource(R.dimen.practice_button_height_54))
                                    .semantics { contentDescription = checkAnswerLabel },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.practice_radius_15)
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary
                                )
                            ) {
                                if (state.isSubmittingAnswer) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(
                                            dimensionResource(R.dimen.practice_loading_size)
                                        ),
                                        strokeWidth = dimensionResource(R.dimen.practice_loading_stroke),
                                        color = PureWhite
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = checkAnswerLabel
                                    )
                                }
                            }
                        } else {
                            val labelNext = if (isSoalTerakhir) {
                                stringResource(R.string.practice_view_final_result)
                            } else {
                                stringResource(R.string.practice_next_question)
                            }

                            Button(
                                onClick = viewModel::nextOrFinish,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.practice_button_height_54))
                                    .semantics { contentDescription = labelNext },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.practice_radius_15)
                                ),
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

                        Spacer(
                            modifier = Modifier.height(
                                dimensionResource(R.dimen.practice_spacing_8)
                            )
                        )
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
            .padding(dimensionResource(R.dimen.practice_card_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.practice_spacing_16)
            )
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
    val retryLabel = stringResource(R.string.button_retry)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.practice_card_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PureWhite,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.practice_radius_20)
            ),
            border = BorderStroke(
                dimensionResource(R.dimen.practice_border_thin),
                BorderLightBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.practice_card_padding_24)
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.practice_spacing_14)
                )
            ) {
                Text(
                    text = stringResource(R.string.practice_error_title),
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
                        .semantics { contentDescription = retryLabel },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.practice_radius_12)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary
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
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.practice_radius_15)
        ),
        border = BorderStroke(
            width = if (isSelected || isCorrectOption) {
                dimensionResource(R.dimen.practice_border_selected)
            } else {
                dimensionResource(R.dimen.practice_border_thin)
            },
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.practice_card_padding_15)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.practice_spacing_13)
            )
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.practice_option_key_size))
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
                        text = stringResource(R.string.hasil_correct),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }

                isWrongSelected -> {
                    Text(
                        text = stringResource(R.string.hasil_wrong),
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
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.practice_radius_18)
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.practice_border_thin),
            accentColor.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.practice_card_padding_18)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.practice_spacing_10)
            )
        ) {
            Text(
                text = if (feedback.isCorrect) {
                    stringResource(R.string.practice_feedback_correct)
                } else {
                    stringResource(R.string.practice_feedback_wrong)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )

            if (!feedback.isCorrect) {
                Text(
                    text = stringResource(
                        R.string.practice_correct_answer,
                        feedback.correctAnswer
                    ),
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
                text = stringResource(
                    R.string.practice_temp_score,
                    feedback.currentCorrectCount,
                    feedback.answeredCount
                ),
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
    val retryLabel = stringResource(R.string.practice_retry)
    val finishLabel = stringResource(R.string.practice_finish)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.practice_screen_horizontal),
            vertical = dimensionResource(R.dimen.practice_screen_vertical)
        ),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.practice_spacing_18)
        )
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = NavyPrimary,
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.practice_radius_22)
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        dimensionResource(R.dimen.practice_card_padding_22)
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.practice_spacing_16)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.practice_finished_title),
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
                            text = stringResource(R.string.practice_score_label),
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
                            label = stringResource(R.string.practice_total),
                            nilai = "${hasil.totalQuestions}",
                            warna = PureWhite
                        )

                        RingkasanNilaiPractice(
                            label = stringResource(R.string.hasil_correct),
                            nilai = "${hasil.correctCount}",
                            warna = Color(0xFF8BE0B0)
                        )

                        RingkasanNilaiPractice(
                            label = stringResource(R.string.hasil_wrong),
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
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.practice_spacing_5)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.practice_review_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )

                    Text(
                        text = stringResource(R.string.practice_review_subtitle),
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
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.practice_spacing_12)
                )
            ) {
                OutlinedButton(
                    onClick = onUlangi,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.practice_button_height_52))
                        .semantics { contentDescription = retryLabel },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.practice_radius_14)
                    ),
                    border = BorderStroke(
                        dimensionResource(R.dimen.practice_border_thin),
                        NavyPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = retryLabel,
                        tint = NavyPrimary
                    )
                }

                Button(
                    onClick = onSelesai,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.practice_button_height_52))
                        .semantics { contentDescription = finishLabel },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.practice_radius_14)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = finishLabel
                    )
                }
            }
        }

        item {
            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.practice_spacing_8)
                )
            )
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
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.practice_spacing_4)
        )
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
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.practice_radius_16)
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.practice_border_thin),
            BorderLightBlue
        )
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.practice_card_padding_16)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.practice_spacing_10)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SurfaceLightBlue,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.practice_radius_8)
                    )
                ) {
                    Text(
                        text = stringResource(
                            R.string.practice_question_number,
                            item.questionNumber
                        ),
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.practice_badge_horizontal_10),
                            vertical = dimensionResource(R.dimen.practice_badge_vertical_5)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MediumBlueSecondary
                    )
                }

                Surface(
                    color = warnaLatarStatus,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.practice_radius_8)
                    )
                ) {
                    Text(
                        text = if (isBenar) {
                            stringResource(R.string.hasil_correct)
                        } else {
                            stringResource(R.string.hasil_wrong)
                        },
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.practice_badge_horizontal_10),
                            vertical = dimensionResource(R.dimen.practice_badge_vertical_5)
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

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.practice_spacing_4)
                )
            ) {
                Text(
                    text = stringResource(
                        R.string.practice_your_answer,
                        item.selectedAnswer?.takeIf { it.isNotBlank() } ?: "-"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = warnaAksen,
                    fontWeight = FontWeight.Medium
                )

                if (!isBenar) {
                    Text(
                        text = stringResource(
                            R.string.practice_correct_answer,
                            item.correctAnswer?.takeIf { it.isNotBlank() } ?: "-"
                        ),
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