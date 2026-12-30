package com.example.studypilot.ui.fitur.materi.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.data.modeldata.CourseDto
import com.example.studypilot.ui.fitur.materi.viewmodel.MateriViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun DaftarMataKuliahScreen(
    viewModel: MateriViewModel,
    onBack: () -> Unit = {},
    onTambahMataKuliah: () -> Unit = {},
    onEditMataKuliah: (Int) -> Unit = {},
    onPilihMataKuliah: (Int) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var mataKuliahAkanDihapus by remember { mutableStateOf<CourseDto?>(null) }

    val labelBack = stringResource(R.string.button_back)
    val labelAdd = stringResource(R.string.course_list_add)
    val labelRetry = stringResource(R.string.course_list_retry)
    val labelAddFirst = stringResource(R.string.course_list_add_first)
    val labelCancel = stringResource(R.string.course_list_cancel)
    val labelDelete = stringResource(R.string.course_list_delete)
    val labelClose = stringResource(R.string.course_list_close)

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.muatData()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    mataKuliahAkanDihapus?.let { target ->
        AlertDialog(
            onDismissRequest = {
                if (state.sedangMenghapusMataKuliah == null) {
                    mataKuliahAkanDihapus = null
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.course_list_delete_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.course_list_delete_message,
                        target.namaMk
                    )
                )
            },
            dismissButton = {
                OutlinedIconButton(
                    onClick = { mataKuliahAkanDihapus = null },
                    enabled = state.sedangMenghapusMataKuliah == null,
                    modifier = Modifier.semantics { contentDescription = labelCancel }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = labelCancel
                    )
                }
            },
            confirmButton = {
                FilledIconButton(
                    onClick = {
                        mataKuliahAkanDihapus = null
                        viewModel.hapusMataKuliah(target.id)
                    },
                    enabled = state.sedangMenghapusMataKuliah == null,
                    modifier = Modifier.semantics {
                        contentDescription = labelDelete
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = labelDelete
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
            judul = stringResource(R.string.course_list_title),
            subjudul = stringResource(R.string.course_list_subtitle),
            onBack = onBack,
            backContentDescription = labelBack,
            actions = {
                Button(
                    onClick = onTambahMataKuliah,
                    modifier = Modifier.semantics { contentDescription = labelAdd },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.course_list_radius_12)
                    ),
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(R.dimen.course_list_padding_14),
                        vertical = dimensionResource(R.dimen.course_list_padding_10)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = labelAdd
                    )
                }
            }
        )

        // Refresh tidak menghilangkan daftar yang sudah tampil.
        if (state.sedangRefresh || state.sedangMenghapusMataKuliah != null) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        when {
            // Loading awal ketika belum ada data.
            state.sedangMemuat && state.daftarMataKuliah.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.course_list_spacing_12)
                        )
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = stringResource(R.string.course_list_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Error ketika belum ada data yang bisa ditampilkan.
            state.pesanError != null && state.daftarMataKuliah.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.course_list_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.course_list_spacing_14)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.course_list_error_icon),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.error
                        )

                        Text(
                            text = stringResource(R.string.course_list_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = state.pesanError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = viewModel::muatData,
                            modifier = Modifier.semantics {
                                contentDescription = labelRetry
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = labelRetry
                            )
                        }
                    }
                }
            }

            // Kondisi daftar kosong.
            state.daftarMataKuliah.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.course_list_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.course_list_spacing_12)
                        )
                    ) {
                        state.pesanSukses?.let { pesan ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.course_list_radius_12)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = dimensionResource(R.dimen.course_list_padding_12),
                                        vertical = dimensionResource(R.dimen.course_list_padding_8)
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pesan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(onClick = viewModel::hapusPesan) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = labelClose,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.course_list_radius_22)
                            ),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.course_list_empty_icon_size)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.course_list_card_icon),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.course_list_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.course_list_empty_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onTambahMataKuliah,
                            modifier = Modifier.semantics {
                                contentDescription = labelAddFirst
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = labelAddFirst
                            )
                        }
                    }
                }
            }

            // Data tersedia: tetap tampil selama refresh berlangsung.
            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    state.pesanSukses?.let { pesan ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(
                                        R.dimen.course_list_horizontal
                                    ),
                                    vertical = dimensionResource(R.dimen.course_list_padding_8)
                                ),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.course_list_radius_12)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = dimensionResource(R.dimen.course_list_padding_12),
                                    end = dimensionResource(R.dimen.course_list_padding_4),
                                    top = dimensionResource(R.dimen.course_list_padding_4),
                                    bottom = dimensionResource(R.dimen.course_list_padding_4)
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pesan,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                IconButton(onClick = viewModel::hapusPesan) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = labelClose,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // Jika refresh gagal tetapi data lama tersedia,
                    // data lama tetap tampil dan pesan error tetap terlihat.
                    state.pesanError?.let { pesan ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(
                                        R.dimen.course_list_horizontal
                                    ),
                                    vertical = dimensionResource(R.dimen.course_list_padding_8)
                                ),
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.course_list_radius_12)
                            )
                        ) {
                            Text(
                                text = pesan,
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.course_list_padding_12)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = dimensionResource(
                                R.dimen.course_list_horizontal
                            ),
                            vertical = dimensionResource(
                                R.dimen.course_list_content_vertical
                            )
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.course_list_card_spacing)
                        )
                    ) {
                        item {
                            Text(
                                text = stringResource(
                                    R.string.course_list_count,
                                    state.daftarMataKuliah.size
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    bottom = dimensionResource(R.dimen.course_list_padding_2)
                                )
                            )
                        }

                        items(
                            items = state.daftarMataKuliah,
                            key = { "list_mk_${it.mataKuliah.id}" }
                        ) { barisMk ->
                            ItemKartuMataKuliah(
                                mataKuliah = barisMk.mataKuliah,
                                jumlahTopikAktual = barisMk.daftarTopik.size,
                                sedangMenghapus = state.sedangMenghapusMataKuliah == barisMk.mataKuliah.id,
                                onPilih = {
                                    viewModel.toggleMataKuliah(
                                        barisMk.mataKuliah.id
                                    )
                                    onPilihMataKuliah(barisMk.mataKuliah.id)
                                },
                                onEdit = {
                                    onEditMataKuliah(barisMk.mataKuliah.id)
                                },
                                onHapus = {
                                    mataKuliahAkanDihapus = barisMk.mataKuliah
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemKartuMataKuliah(
    mataKuliah: CourseDto,
    jumlahTopikAktual: Int,
    sedangMenghapus: Boolean = false,
    onPilih: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val totalTopik = if (jumlahTopikAktual > 0) {
        jumlahTopikAktual
    } else {
        mataKuliah.jumlahTopik
    }
    val labelEdit = stringResource(R.string.course_list_edit)
    val labelOpen = stringResource(R.string.course_list_open)
    val labelDelete = stringResource(R.string.course_list_delete)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !sedangMenghapus, onClick = onPilih),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.course_list_card_radius)
        ),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            dimensionResource(R.dimen.course_list_border_thin),
            MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = dimensionResource(R.dimen.course_list_elevation_1)
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.course_list_card_padding)
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.course_list_spacing_12)
            )
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.course_list_radius_12)
                    ),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(
                        modifier = Modifier.size(
                            dimensionResource(R.dimen.course_list_card_icon_size)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.course_list_card_icon),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(
                    Modifier.width(dimensionResource(R.dimen.course_list_padding_12))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.course_list_spacing_4)
                    )
                ) {
                    mataKuliah.kodeMk
                        ?.takeIf { it.isNotBlank() }
                        ?.let { kode ->
                            Text(
                                text = kode,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                    Text(
                        text = mataKuliah.namaMk,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        enabled = !sedangMenghapus
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = labelEdit,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onHapus,
                        enabled = !sedangMenghapus,
                        modifier = Modifier.semantics {
                            contentDescription = labelDelete
                        }
                    ) {
                        if (sedangMenghapus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.course_list_loading_size)
                                ),
                                strokeWidth = dimensionResource(R.dimen.course_list_loading_stroke),
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = labelDelete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            mataKuliah.deskripsi
                ?.takeIf { it.isNotBlank() }
                ?.let { deskripsi ->
                    Text(
                        text = deskripsi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.course_list_radius_50)
                    ),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(
                            R.string.course_list_topic_count,
                            totalTopik
                        ),
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.course_list_padding_12),
                            vertical = dimensionResource(R.dimen.course_list_padding_7)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = labelOpen,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}