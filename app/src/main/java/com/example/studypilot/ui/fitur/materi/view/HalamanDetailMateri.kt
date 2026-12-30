package com.example.studypilot.ui.fitur.materi.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.domain.model.StatusPemrosesan
import com.example.studypilot.ui.fitur.materi.viewmodel.DetailMateriViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun DetailMateriScreen(
    viewModel: DetailMateriViewModel,
    onBack: () -> Unit = {},
    onEditMateri: (Int) -> Unit = {},
    onTanyaAI: (Int) -> Unit = {},
    onMulaiLatihan: (Int) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    var tampilDialogHapus by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.layarAktif(true)
                Lifecycle.Event.ON_STOP -> viewModel.layarAktif(false)
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            viewModel.layarAktif(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(state.terhapus) {
        if (state.terhapus) {
            onBack()
        }
    }

    if (tampilDialogHapus) {
        AlertDialog(
            onDismissRequest = {
                tampilDialogHapus = false
            },
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.detail_materi_radius_22)
            ),
            title = {
                Text(
                    text = stringResource(R.string.detail_materi_delete_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.detail_materi_delete_message)
                )
            },
            confirmButton = {
                IconButton(
                    onClick = {
                        tampilDialogHapus = false
                        viewModel.hapus()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.detail_materi_delete_confirm),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                IconButton(
                    onClick = {
                        tampilDialogHapus = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.course_list_cancel),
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
            eyebrow = stringResource(R.string.detail_materi_eyebrow),
            judul = stringResource(R.string.detail_materi_title),
            onBack = onBack,
            backEnabled = !state.menghapus,
            backContentDescription = stringResource(R.string.action_back)
        )

        when {
            state.memuat -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.detail_materi_spacing_14)
                        )
                    ) {
                        CircularProgressIndicator()

                        Text(
                            text = stringResource(R.string.detail_materi_loading),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            state.gagalMuat != null && state.materi == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.detail_materi_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.detail_materi_spacing_14)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.detail_materi_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = state.gagalMuat.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = {
                                viewModel.muat(tampilkanMemuat = true)
                            },
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.detail_materi_radius_12)
                            )
                        ) {
                            Text(stringResource(R.string.button_retry))
                        }
                    }
                }
            }

            state.materi != null -> {
                val materi = state.materi!!
                val statusSelesai = materi.statusPemrosesan == StatusPemrosesan.SELESAI
                val statusGagal = materi.statusPemrosesan == StatusPemrosesan.GAGAL
                val bisaAksiBelajar = statusSelesai && !state.menghapus && !state.memprosesUlang

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = dimensionResource(R.dimen.detail_materi_screen_horizontal),
                            vertical = dimensionResource(R.dimen.detail_materi_screen_vertical)
                        ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.detail_materi_section_spacing)
                    )
                ) {
                    state.pesanInfo?.let { pesan ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.detail_materi_radius_14)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.detail_materi_padding_14),
                                    vertical = dimensionResource(R.dimen.detail_materi_padding_10)
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pesan,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = viewModel::pesanDitampilkan
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.course_list_close),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.detail_materi_spacing_5)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.detail_materi_info_eyebrow),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.detail_materi_info_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            dimensionResource(R.dimen.detail_materi_border_thin),
                            MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = 0.7f
                            )
                        ),
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.detail_materi_radius_22)
                        ),
                        shadowElevation = dimensionResource(R.dimen.detail_materi_elevation_2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.detail_materi_padding_18)
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.detail_materi_spacing_14)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.detail_materi_radius_14)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.course_list_card_icon),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.detail_materi_padding_14),
                                            vertical = dimensionResource(R.dimen.detail_materi_padding_10)
                                        )
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.width(
                                        dimensionResource(R.dimen.detail_materi_padding_12)
                                    )
                                )

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = stringResource(R.string.detail_materi_learning_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = materi.jenisFile
                                            ?.takeIf { it.isNotBlank() }
                                            ?.uppercase()
                                            ?: stringResource(R.string.detail_materi_default_file_type),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            Text(
                                text = materi.judulMateri,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            materi.deskripsi
                                ?.takeIf { it.isNotBlank() }
                                ?.let { deskripsi ->
                                    Text(
                                        text = deskripsi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.detail_materi_radius_12)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            dimensionResource(R.dimen.detail_materi_padding_12)
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.detail_materi_status_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )

                                        Text(
                                            text = materi.statusPemrosesan.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (materi.statusPemrosesan.sedangBerjalan) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(
                                                dimensionResource(R.dimen.detail_materi_loading_size_22)
                                            ),
                                            strokeWidth = dimensionResource(R.dimen.detail_materi_loading_stroke),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            materi.catatanPemrosesan
                                ?.takeIf { it.isNotBlank() }
                                ?.let { catatan ->
                                    Text(
                                        text = catatan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                            materi.lokasiFile
                                ?.takeIf { it.isNotBlank() }
                                ?.let { lokasi ->
                                    InfoMateriItem(
                                        label = stringResource(R.string.detail_materi_file_location),
                                        value = lokasi
                                    )
                                }

                            materi.createdAt?.let { tanggal ->
                                InfoMateriItem(
                                    label = stringResource(R.string.detail_materi_upload_date),
                                    value = tanggal
                                )
                            }
                        }
                    }

                    materi.isiTeks
                        ?.takeIf { it.isNotBlank() }
                        ?.let { isi ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    dimensionResource(R.dimen.detail_materi_border_thin),
                                    MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.detail_materi_radius_18)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.detail_materi_padding_18)
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.detail_materi_spacing_12)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.detail_materi_content_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Text(
                                        text = isi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                    // AKSI PEMBELAJARAN (aktif hanya saat StatusPemrosesan.SELESAI)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.detail_materi_spacing_10)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.detail_materi_actions_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = if (statusSelesai) {
                                stringResource(R.string.detail_materi_actions_ready)
                            } else {
                                stringResource(R.string.detail_materi_actions_locked)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.detail_materi_spacing_10)
                            )
                        ) {
                            Button(
                                onClick = { onTanyaAI(materi.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.detail_materi_button_height)),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.detail_materi_radius_14)
                                ),
                                enabled = bisaAksiBelajar
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_materi_ask_ai),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = { onMulaiLatihan(materi.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.detail_materi_button_height)),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.detail_materi_radius_14)
                                ),
                                enabled = bisaAksiBelajar
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_materi_practice_quiz),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // PROSES ULANG — hanya muncul saat StatusPemrosesan.GAGAL
                    if (statusGagal) {
                        OutlinedButton(
                            onClick = viewModel::prosesUlang,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.detail_materi_button_height)),
                            enabled = !state.memprosesUlang && !state.menghapus,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.detail_materi_radius_14)
                            )
                        ) {
                            if (state.memprosesUlang) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(
                                        dimensionResource(R.dimen.detail_materi_loading_size_19)
                                    ),
                                    strokeWidth = dimensionResource(R.dimen.detail_materi_loading_stroke)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.detail_materi_reprocess),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // HAPUS MATERI
                    OutlinedButton(
                        onClick = { tampilDialogHapus = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.detail_materi_button_height)),
                        enabled = !state.menghapus && !state.memprosesUlang,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.detail_materi_radius_14)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.detail_materi_border_thin),
                            MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        )
                    ) {
                        if (state.menghapus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.detail_materi_loading_size_19)
                                ),
                                strokeWidth = dimensionResource(R.dimen.detail_materi_loading_stroke),
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.detail_materi_delete_button),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(
                            dimensionResource(R.dimen.detail_materi_padding_10)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoMateriItem(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.detail_materi_spacing_3)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}