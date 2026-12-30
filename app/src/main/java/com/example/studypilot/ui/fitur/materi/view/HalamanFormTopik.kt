package com.example.studypilot.ui.fitur.materi.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.materi.viewmodel.FormTopikViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun FormTopikScreen(
    viewModel: FormTopikViewModel,
    onBack: () -> Unit = {},
    onSelesai: () -> Unit = onBack
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dropdownTerbuka by remember { mutableStateOf(false) }

    val judulHalaman = if (state.id == null) {
        stringResource(R.string.topic_form_add_title)
    } else {
        stringResource(R.string.topic_form_edit_title)
    }

    val labelBack = stringResource(R.string.button_back)
    val labelClose = stringResource(R.string.topic_form_close)
    val labelSave = if (state.id == null) {
        stringResource(R.string.topic_form_save)
    } else {
        stringResource(R.string.topic_form_update)
    }

    LaunchedEffect(state.selesai) {
        if (state.selesai) {
            onSelesai()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = judulHalaman,
            subjudul = stringResource(R.string.topic_form_subtitle),
            onBack = onBack,
            backEnabled = !state.menyimpan,
            backContentDescription = labelBack
        )

        if (state.memuat || state.memuatMataKuliah) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.topic_form_spacing_12)
                    )
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(R.string.topic_form_loading),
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
                        horizontal = dimensionResource(R.dimen.topic_form_horizontal),
                        vertical = dimensionResource(R.dimen.topic_form_content_vertical)
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.topic_form_section_spacing)
                )
            ) {
                // Informasi form
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.topic_form_spacing_6)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.topic_form_heading),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.topic_form_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Kartu form
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.topic_form_card_radius)
                    ),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        dimensionResource(R.dimen.topic_form_border_thin),
                        MaterialTheme.colorScheme.outlineVariant
                    ),
                    shadowElevation = dimensionResource(R.dimen.topic_form_elevation_1)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            dimensionResource(R.dimen.topic_form_card_padding)
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.topic_form_spacing_18)
                        )
                    ) {
                        // Pilihan Mata Kuliah
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.topic_form_spacing_7)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.topic_form_course_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            val labelMkTerpilih =
                                state.mataKuliahTerpilih?.let { mk ->
                                    if (!mk.kodeMk.isNullOrBlank()) {
                                        "${mk.kodeMk} - ${mk.namaMk}"
                                    } else {
                                        mk.namaMk
                                    }
                                }.orEmpty()

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = labelMkTerpilih,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text(
                                            if (state.daftarMataKuliah.isEmpty()) {
                                                stringResource(R.string.topic_form_no_course)
                                            } else {
                                                stringResource(R.string.topic_form_choose_course)
                                            }
                                        )
                                    },
                                    isError = state.galat["mata_kuliah_id"] != null,
                                    supportingText = {
                                        state.galat["mata_kuliah_id"]?.let {
                                            Text(it)
                                        }
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = if (dropdownTerbuka) {
                                                Icons.Default.KeyboardArrowUp
                                            } else {
                                                Icons.Default.KeyboardArrowDown
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !state.menyimpan &&
                                            state.daftarMataKuliah.isNotEmpty(),
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.topic_form_radius_14)
                                    )
                                )

                                if (!state.menyimpan &&
                                    state.daftarMataKuliah.isNotEmpty()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable {
                                                dropdownTerbuka = true
                                            }
                                    )
                                }

                                DropdownMenu(
                                    expanded = dropdownTerbuka,
                                    onDismissRequest = {
                                        dropdownTerbuka = false
                                    },
                                    modifier = Modifier.fillMaxWidth(0.88f)
                                ) {
                                    state.daftarMataKuliah.forEach { mk ->
                                        val teksItem =
                                            if (!mk.kodeMk.isNullOrBlank()) {
                                                "${mk.kodeMk} - ${mk.namaMk}"
                                            } else {
                                                mk.namaMk
                                            }

                                        DropdownMenuItem(
                                            text = {
                                                Text(teksItem)
                                            },
                                            onClick = {
                                                viewModel.pilihMataKuliah(mk.id)
                                                dropdownTerbuka = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        // Nama Topik
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.topic_form_spacing_7)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.topic_form_name_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.namaTopik,
                                onValueChange = viewModel::ubahNamaTopik,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(stringResource(R.string.topic_form_name_hint))
                                },
                                isError = state.galat["nama_topik"] != null,
                                supportingText = {
                                    state.galat["nama_topik"]?.let {
                                        Text(it)
                                    }
                                },
                                singleLine = true,
                                enabled = !state.menyimpan,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.topic_form_radius_14)
                                )
                            )
                        }

                        // Nomor Pertemuan
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.topic_form_spacing_7)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.topic_form_meeting_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.pertemuanKe,
                                onValueChange = viewModel::ubahPertemuanKe,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(stringResource(R.string.topic_form_meeting_hint))
                                },
                                isError = state.galat["pertemuan_ke"] != null,
                                supportingText = {
                                    state.galat["pertemuan_ke"]?.let {
                                        Text(it)
                                    }
                                },
                                singleLine = true,
                                enabled = !state.menyimpan,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.topic_form_radius_14)
                                )
                            )
                        }

                        // Deskripsi
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.topic_form_spacing_7)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.topic_form_description_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = state.deskripsi,
                                onValueChange = viewModel::ubahDeskripsi,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(stringResource(R.string.topic_form_description_hint))
                                },
                                isError = state.galat["deskripsi"] != null,
                                supportingText = {
                                    state.galat["deskripsi"]?.let {
                                        Text(it)
                                    }
                                },
                                minLines = 3,
                                maxLines = 5,
                                enabled = !state.menyimpan,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.topic_form_radius_14)
                                )
                            )
                        }

                        // Error umum
                        state.pesanGalat?.let { pesan ->
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.topic_form_radius_12)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.topic_form_padding_12)
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.topic_form_spacing_8)
                                    ),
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
                                .height(dimensionResource(R.dimen.topic_form_button_height))
                                .semantics { contentDescription = labelSave },
                            enabled = !state.menyimpan,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.topic_form_radius_14)
                            )
                        ) {
                            if (state.menyimpan) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(
                                        dimensionResource(R.dimen.topic_form_loading_size)
                                    ),
                                    strokeWidth = dimensionResource(R.dimen.topic_form_loading_stroke),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = labelSave
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}