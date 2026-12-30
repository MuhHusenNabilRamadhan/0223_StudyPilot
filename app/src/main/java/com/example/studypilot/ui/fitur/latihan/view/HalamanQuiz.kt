package com.example.studypilot.ui.fitur.latihan.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.data.modeldata.EvaluationDto
import com.example.studypilot.data.modeldata.QuestionOptionDto
import com.example.studypilot.ui.fitur.latihan.viewmodel.QuizViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit = {},
    onQuizCompleted: (EvaluationDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tampilDialogSubmit by remember { mutableStateOf(false) }

    LaunchedEffect(state.completedEvaluation) {
        state.completedEvaluation?.let { evaluasi ->
            onQuizCompleted(evaluasi)
        }
    }

    if (tampilDialogSubmit) {
        val totalSoal = state.session?.questions?.size ?: 0
        val terjawab = state.selectedAnswers.size

        AlertDialog(
            onDismissRequest = { tampilDialogSubmit = false },
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.quiz_radius_24)
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.quiz_submit_title),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.quiz_spacing_8)
                    )
                ) {
                    Text(
                        text = stringResource(
                            R.string.quiz_submit_count,
                            terjawab,
                            totalSoal
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.quiz_submit_warning),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                IconButton(
                    onClick = {
                        tampilDialogSubmit = false
                        viewModel.submitQuiz(timedOut = false)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.quiz_submit_confirm),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            dismissButton = {
                IconButton(onClick = { tampilDialogSubmit = false }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.quiz_submit_review),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = state.session?.title ?: stringResource(R.string.quiz_title_fallback),
            subjudul = stringResource(R.string.quiz_subtitle),
            onBack = onBack,
            backEnabled = !state.isSubmitting,
            backContentDescription = stringResource(R.string.quiz_exit),
            actions = {
                if (
                    state.session != null &&
                    !state.isAttemptInvalidated &&
                    state.completedEvaluation == null
                ) {
                    val waktuKritis = state.remainingSeconds <= 60

                    Surface(
                        color = if (waktuKritis) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.quiz_radius_12)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.quiz_padding_12),
                                vertical = dimensionResource(R.dimen.quiz_padding_7)
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.quiz_timer_label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (waktuKritis) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                            Text(
                                text = formatWaktuDetik(state.remainingSeconds),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (waktuKritis) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                    }
                }
            }
        )

        when {
            state.isLoading -> {
                TampilanMemuatQuiz()
            }

            state.errorMessage != null -> {
                TampilanErrorQuiz(
                    pesan = state.errorMessage.orEmpty(),
                    onCobaLagi = viewModel::startQuiz
                )
            }

            state.isAttemptInvalidated -> {
                TampilanQuizDibatalkan(
                    pesan = state.invalidationMessage
                        ?: stringResource(R.string.quiz_disconnected_default),
                    onBack = onBack,
                    onMulaiUlang = viewModel::startQuiz
                )
            }

            state.completedEvaluation != null -> {
                TampilanQuizSelesai(
                    evaluasi = state.completedEvaluation!!,
                    onLihatEvaluasi = {
                        onQuizCompleted(state.completedEvaluation!!)
                    }
                )
            }

            state.session != null -> {
                val session = state.session!!
                val questions = session.questions
                val currentQuestion = questions.getOrNull(state.currentIndex)

                if (currentQuestion == null) {
                    TampilanSoalTidakTersedia()
                } else {
                    val questionId = currentQuestion.id
                    val selectedOptionKey = state.selectedAnswers[questionId]
                    val isSoalPertama = state.currentIndex == 0
                    val isSoalTerakhir = state.currentIndex == questions.lastIndex

                    Column(modifier = Modifier.fillMaxSize()) {
                        InformasiQuiz(
                            difficulty = session.difficulty,
                            jumlahTerjawab = state.selectedAnswers.size,
                            totalSoal = questions.size
                        )

                        NavigasiNomorSoal(
                            questions = questions,
                            currentIndex = state.currentIndex,
                            selectedAnswers = state.selectedAnswers,
                            enabled = !state.isSubmitting,
                            questionId = { it.id },
                            onPilihSoal = viewModel::goToQuestion
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(dimensionResource(R.dimen.quiz_padding_20)),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.quiz_spacing_18)
                            )
                        ) {
                            KartuPertanyaanQuiz(
                                nomorSoal = currentQuestion.questionNumber,
                                totalSoal = questions.size,
                                pertanyaan = currentQuestion.questionText
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.quiz_spacing_12)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.quiz_select_answer),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                currentQuestion.options.forEach { opsi ->
                                    ItemOpsiQuiz(
                                        opsi = opsi,
                                        isSelected = selectedOptionKey == opsi.key,
                                        enabled = !state.isSubmitting,
                                        onClick = {
                                            viewModel.selectAnswer(questionId, opsi.key)
                                        }
                                    )
                                }
                            }

                            state.submitError?.let { pesan ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.quiz_radius_14)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            dimensionResource(R.dimen.quiz_padding_14)
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.quiz_spacing_10)
                                        )
                                    ) {
                                        Text(
                                            text = pesan,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = viewModel::clearSubmitError
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(R.string.quiz_close),
                                                tint = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        NavigasiBawahQuiz(
                            isFirst = isSoalPertama,
                            isLast = isSoalTerakhir,
                            isSubmitting = state.isSubmitting,
                            onPrevious = viewModel::previousQuestion,
                            onNext = viewModel::nextQuestion,
                            onSubmit = { tampilDialogSubmit = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InformasiQuiz(
    difficulty: String,
    jumlahTerjawab: Int,
    totalSoal: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.quiz_padding_20),
                vertical = dimensionResource(R.dimen.quiz_padding_16)
            ),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.quiz_spacing_12)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.quiz_radius_8)
                )
            ) {
                Text(
                    text = stringResource(R.string.quiz_level_label, difficulty),
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.quiz_padding_12),
                        vertical = dimensionResource(R.dimen.quiz_padding_7)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Text(
                text = stringResource(
                    R.string.quiz_answered_progress,
                    jumlahTerjawab,
                    totalSoal
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = {
                if (totalSoal > 0) {
                    jumlahTerjawab.toFloat() / totalSoal
                } else {
                    0f
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.quiz_progress_height))
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun <T> NavigasiNomorSoal(
    questions: List<T>,
    currentIndex: Int,
    selectedAnswers: Map<Long, String>,
    enabled: Boolean,
    questionId: (T) -> Long,
    onPilihSoal: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.quiz_padding_20),
            vertical = dimensionResource(R.dimen.quiz_padding_12)
        ),
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.quiz_spacing_10)
        )
    ) {
        itemsIndexed(questions) { index, item ->
            val id = questionId(item)
            val isAktif = index == currentIndex
            val sudahDijawab = selectedAnswers.containsKey(id)

            val backgroundColor = when {
                isAktif -> MaterialTheme.colorScheme.primary
                sudahDijawab -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            val textColor = when {
                isAktif -> MaterialTheme.colorScheme.onPrimary
                sudahDijawab -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                color = backgroundColor,
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.quiz_radius_12)
                ),
                border = if (isAktif) {
                    BorderStroke(
                        dimensionResource(R.dimen.quiz_border_thin),
                        MaterialTheme.colorScheme.primary
                    )
                } else {
                    null
                },
                modifier = Modifier
                    .size(dimensionResource(R.dimen.quiz_nav_item_size))
                    .clickable(enabled = enabled) {
                        onPilihSoal(index)
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuPertanyaanQuiz(
    nomorSoal: Int,
    totalSoal: Int,
    pertanyaan: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.quiz_radius_20)
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.quiz_border_thin),
            MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.quiz_padding_20)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.quiz_spacing_14)
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.quiz_spacing_8)
                )
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.quiz_radius_8)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.quiz_question_badge, nomorSoal),
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.quiz_padding_11),
                            vertical = dimensionResource(R.dimen.quiz_padding_6)
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = stringResource(R.string.quiz_of_total, totalSoal),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = pertanyaan,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ItemOpsiQuiz(
    opsi: QuestionOptionDto,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        color = backgroundColor,
        border = BorderStroke(
            width = if (isSelected) {
                dimensionResource(R.dimen.quiz_border_selected)
            } else {
                dimensionResource(R.dimen.quiz_border_thin)
            },
            color = borderColor
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.quiz_radius_16)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.quiz_padding_15)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.quiz_spacing_14)
            )
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.quiz_option_key_size))
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opsi.key,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Text(
                text = opsi.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Text(
                    text = stringResource(R.string.quiz_checkmark),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun NavigasiBawahQuiz(
    isFirst: Boolean,
    isLast: Boolean,
    isSubmitting: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    val labelLanjut = if (isLast) {
        stringResource(R.string.quiz_submit_action)
    } else {
        stringResource(R.string.quiz_next)
    }
    val labelPrevious = stringResource(R.string.quiz_previous)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = dimensionResource(R.dimen.quiz_bottom_elevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.quiz_padding_20),
                    vertical = dimensionResource(R.dimen.quiz_padding_14)
                ),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.quiz_spacing_12)
            )
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = !isFirst && !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.quiz_button_height_52))
                    .semantics { contentDescription = labelPrevious },
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.quiz_radius_14)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = labelPrevious
                )
            }

            Button(
                onClick = if (isLast) onSubmit else onNext,
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.quiz_button_height_52))
                    .semantics { contentDescription = labelLanjut },
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.quiz_radius_14)
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(
                            dimensionResource(R.dimen.quiz_loading_size)
                        ),
                        strokeWidth = dimensionResource(R.dimen.quiz_loading_stroke),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = if (isLast) {
                            Icons.Default.Check
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = labelLanjut
                    )
                }
            }
        }
    }
}

@Composable
private fun TampilanMemuatQuiz() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.quiz_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.quiz_spacing_16)
            )
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.quiz_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TampilanErrorQuiz(
    pesan: String,
    onCobaLagi: () -> Unit
) {
    val retryLabel = stringResource(R.string.button_retry)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.quiz_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.quiz_radius_20)
            ),
            border = BorderStroke(
                dimensionResource(R.dimen.quiz_border_thin),
                MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.quiz_padding_24)
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.quiz_spacing_14)
                )
            ) {
                Text(
                    text = stringResource(R.string.quiz_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Button(
                    onClick = onCobaLagi,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.quiz_radius_12)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.quiz_button_height_48))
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

@Composable
private fun TampilanQuizDibatalkan(
    pesan: String,
    onBack: () -> Unit,
    onMulaiUlang: () -> Unit
) {
    val backLabel = stringResource(R.string.action_back)
    val restartLabel = stringResource(R.string.quiz_restart)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.quiz_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.quiz_radius_20)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.quiz_padding_22)
                ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.quiz_spacing_14)
                )
            ) {
                Text(
                    text = stringResource(R.string.quiz_invalidated_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Text(
                    text = pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.quiz_spacing_10)
                    )
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.quiz_button_height_48))
                            .semantics { contentDescription = backLabel },
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.quiz_radius_12)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = backLabel
                        )
                    }

                    Button(
                        onClick = onMulaiUlang,
                        modifier = Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.quiz_button_height_48))
                            .semantics { contentDescription = restartLabel },
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.quiz_radius_12)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = restartLabel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TampilanQuizSelesai(
    evaluasi: EvaluationDto,
    onLihatEvaluasi: () -> Unit
) {
    val detailLabel = stringResource(R.string.quiz_view_detail)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.quiz_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.quiz_radius_24)
            ),
            border = BorderStroke(
                dimensionResource(R.dimen.quiz_border_thin),
                MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.quiz_padding_24)
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.quiz_spacing_16)
                )
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(
                        dimensionResource(R.dimen.quiz_finished_icon_size)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.quiz_checkmark),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.quiz_finished_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(R.string.quiz_finished_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(
                                dimensionResource(R.dimen.quiz_radius_16)
                            )
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(dimensionResource(R.dimen.quiz_padding_18)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.quiz_spacing_6)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.hasil_final_score).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${evaluasi.score} / ${evaluasi.maxScore}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = evaluasi.masteryCategory,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onLihatEvaluasi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.quiz_button_height_52))
                        .semantics { contentDescription = detailLabel },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.quiz_radius_14)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = detailLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun TampilanSoalTidakTersedia() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.quiz_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.quiz_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatWaktuDetik(totalDetik: Int): String {
    val menit = (totalDetik / 60).toString().padStart(2, '0')
    val detik = (totalDetik % 60).toString().padStart(2, '0')
    return "$menit:$detik"
}