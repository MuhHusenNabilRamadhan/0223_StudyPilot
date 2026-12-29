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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.materi.viewmodel.FormMataKuliahViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun FormMataKuliahScreen(
    viewModel: FormMataKuliahViewModel,
    onBack: () -> Unit = {},
    onSelesai: () -> Unit = onBack,
    onHapusSelesai: () -> Unit = onSelesai
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tampilkanDialogHapus by remember { mutableStateOf(false) }
    val sedangSibuk = state.menyimpan || state.sedangMenghapus

    val judulHalaman = if (state.id == null) {
        stringResource(R.string.course_form_add_title)
    } else {
        stringResource(R.string.course_form_edit_title)
    }

    val labelBack = stringResource(R.string.button_back)
    val labelClose = stringResource(R.string.course_form_close)
    val labelSave = if (state.id == null) {
        stringResource(R.string.course_form_save)
    } else {
        stringResource(R.string.course_form_update)
    }

    LaunchedEffect(state.selesai) {
        if (state.selesai) {
            onSelesai()
        }
    }

    LaunchedEffect(state.terhapus) {
        if (state.terhapus) {
            onHapusSelesai()
        }
    }

    if (tampilkanDialogHapus) {
        AlertDialog(
            onDismissRequest = {
                if (!state.sedangMenghapus) {
                    tampilkanDialogHapus = false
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
                val namaMk = state.namaMk.trim().ifBlank { "mata kuliah ini" }
                Text(
                    text = "Apakah kamu yakin ingin menghapus \"$namaMk\"? Semua topik, materi, dan berkas terkait akan ikut terhapus permanen."
                )
            },
            dismissButton = {
                OutlinedIconButton(
                    onClick = { tampilkanDialogHapus = false },
                    enabled = !state.sedangMenghapus,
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
                        tampilkanDialogHapus = false
                        viewModel.hapus()
                    },
                    enabled = !state.sedangMenghapus,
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
            judul = judulHalaman,
            subjudul = stringResource(R.string.course_form_subtitle),
            onBack = onBack,
            backEnabled = !sedangSibuk,
            backContentDescription = labelBack
        )

        if (state.memuat) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()

                    Text(
                        text = stringResource(R.string.course_form_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.course_form_horizontal),
                        vertical = dimensionResource(R.dimen.course_form_content_vertical)
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.course_form_section_spacing)
                )
            ) {
                // Pengantar form
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.course_form_heading),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = stringResource(R.string.course_form_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Kartu form
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.course_form_card_radius)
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
                            dimensionResource(R.dimen.course_form_card_padding)
                        ),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Kode Mata Kuliah
                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.course_form_code_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.kodeMk,
                                onValueChange = viewModel::ubahKodeMk,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        stringResource(R.string.course_form_code_hint)
                                    )
                                },
                                isError = state.galat["kode_mk"] != null,
                                supportingText = {
                                    state.galat["kode_mk"]?.let {
                                        Text(it)
                                    }
                                },
                                singleLine = true,
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        // Nama Mata Kuliah
                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.course_form_name_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.namaMk,
                                onValueChange = viewModel::ubahNamaMk,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        stringResource(R.string.course_form_name_hint)
                                    )
                                },
                                isError = state.galat["nama_mk"] != null,
                                supportingText = {
                                    state.galat["nama_mk"]?.let {
                                        Text(it)
                                    }
                                },
                                singleLine = true,
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        // Deskripsi
                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.course_form_description_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.deskripsi,
                                onValueChange = viewModel::ubahDeskripsi,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        stringResource(R.string.course_form_description_hint)
                                    )
                                },
                                isError = state.galat["deskripsi"] != null,
                                supportingText = {
                                    state.galat["deskripsi"]?.let {
                                        Text(it)
                                    }
                                },
                                minLines = 3,
                                maxLines = 5,
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        // Pesan error umum
                        state.pesanGalat?.let { pesan ->
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pesan,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(
                                        onClick = viewModel::pesanDitampilkan
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = labelClose,
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Tombol simpan (icon-only)
                        Button(
                            onClick = viewModel::simpan,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(
                                    dimensionResource(R.dimen.course_form_button_height)
                                )
                                .semantics { contentDescription = labelSave },
                            enabled = !sedangSibuk,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (state.menyimpan) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = labelSave
                                )
                            }
                        }

                        // Tombol hapus (khusus mode edit, icon-only)
                        if (state.id != null) {
                            OutlinedButton(
                                onClick = { tampilkanDialogHapus = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(
                                        dimensionResource(R.dimen.course_form_button_height)
                                    )
                                    .semantics {
                                        contentDescription = "Hapus Mata Kuliah"
                                    },
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (!sedangSibuk) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                if (state.sedangMenghapus) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Mata Kuliah"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}