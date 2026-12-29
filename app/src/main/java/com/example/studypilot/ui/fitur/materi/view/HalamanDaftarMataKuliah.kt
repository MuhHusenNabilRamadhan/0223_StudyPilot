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
import androidx.compose.ui.unit.dp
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
                    text = "Hapus Mata Kuliah?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus \"${target.namaMk}\"? Semua topik, materi, dan berkas terkait akan ikut terhapus permanen."
                )
            },
            dismissButton = {
                OutlinedIconButton(
                    onClick = { mataKuliahAkanDihapus = null },
                    enabled = state.sedangMenghapusMataKuliah == null,
                    modifier = Modifier.semantics { contentDescription = "Batal" }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Batal"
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
                        contentDescription = "Hapus Mata Kuliah"
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Mata Kuliah"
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
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(
                        horizontal = 14.dp,
                        vertical = 10.dp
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "!",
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
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.pesanSukses?.let { pesan ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 8.dp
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
                                            contentDescription = "Tutup",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(
                                modifier = Modifier.size(76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "▤",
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
                                    vertical = 8.dp
                                ),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    end = 4.dp,
                                    top = 4.dp,
                                    bottom = 4.dp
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
                                        contentDescription = "Tutup",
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
                                    vertical = 8.dp
                                ),
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = pesan,
                                modifier = Modifier.padding(12.dp),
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
                                modifier = Modifier.padding(bottom = 2.dp)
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !sedangMenghapus, onClick = onPilih),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.course_list_card_radius)
        ),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.course_list_card_padding)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(
                        modifier = Modifier.size(46.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "▤",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            contentDescription = "Hapus Mata Kuliah"
                        }
                    ) {
                        if (sedangMenghapus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Mata Kuliah",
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
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(
                            R.string.course_list_topic_count,
                            totalTopik
                        ),
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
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