package com.example.studypilot.ui.fitur.materi.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.materi.viewmodel.EntryMateriViewModel
import com.example.studypilot.ui.fitur.materi.viewmodel.ModeUnggahMateri
import com.example.studypilot.ui.komponen.HeaderStudyPilot
import com.example.studypilot.util.FileUploadHelper
import java.util.Locale

@Composable
fun EntryMateriScreen(
    viewModel: EntryMateriViewModel,
    onBack: () -> Unit = {},
    onSelesai: () -> Unit = onBack
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var dropdownTopikTerbuka by remember { mutableStateOf(false) }

    val labelRetry = stringResource(R.string.button_retry)
    val labelPickDoc = stringResource(R.string.entry_materi_doc_pick)
    val labelAddImage = stringResource(R.string.entry_materi_image_add)
    val labelUpload = stringResource(R.string.entry_materi_upload)

    val pemilihDokumen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val meta = FileUploadHelper.readFileMeta(context, uri)
            viewModel.pilihDokumen(meta)
        }
    }

    val pemilihGambar = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val daftarMeta = uris.map { uri ->
                FileUploadHelper.readFileMeta(context, uri)
            }
            viewModel.tambahGambar(daftarMeta)
        }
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
            judul = stringResource(R.string.entry_materi_title),
            subjudul = stringResource(R.string.entry_materi_subtitle),
            onBack = onBack,
            backEnabled = !state.mengunggah,
            backContentDescription = stringResource(R.string.action_back)
        )

        when {
            state.memuatTopik -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_14)
                        )
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.entry_materi_loading_topics),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            state.gagalMuat != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.entry_materi_padding_24)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.entry_materi_radius_20)
                        ),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            dimensionResource(R.dimen.entry_materi_border_thin),
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.entry_materi_padding_24)
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.entry_materi_spacing_14)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.entry_materi_error_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = state.gagalMuat.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = viewModel::muatTopik,
                                modifier = Modifier.semantics {
                                    contentDescription = labelRetry
                                },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.entry_materi_radius_12)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = labelRetry
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = dimensionResource(R.dimen.entry_materi_screen_horizontal),
                            vertical = dimensionResource(R.dimen.entry_materi_screen_vertical)
                        ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.entry_materi_section_spacing)
                    )
                ) {
                    // Pengantar
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_8)
                        )
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.entry_materi_radius_50)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.edit_materi_eyebrow),
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.entry_materi_padding_12),
                                    vertical = dimensionResource(R.dimen.entry_materi_padding_6)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Text(
                            text = stringResource(R.string.entry_materi_heading),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = stringResource(R.string.entry_materi_intro),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // 01 - Lokasi Materi
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_12)
                        )
                    ) {
                        LabelBagianEntry(
                            nomor = stringResource(R.string.edit_materi_section_file_number),
                            judul = stringResource(R.string.entry_materi_section_location_title),
                            deskripsi = stringResource(R.string.entry_materi_section_location_desc)
                        )

                        val labelTopik = state.topikTerpilih?.let { topik ->
                            val mk = topik.mataKuliahNama
                                ?.let { "$it • " }
                                .orEmpty()
                            val pertemuan = topik.pertemuanKe
                                ?.let { "P$it - " }
                                .orEmpty()

                            "$mk$pertemuan${topik.namaTopik}"
                        }.orEmpty()

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = labelTopik,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(stringResource(R.string.entry_materi_topic_label)) },
                                placeholder = {
                                    Text(stringResource(R.string.entry_materi_topic_placeholder))
                                },
                                isError = state.galat["topik"] != null,
                                supportingText = {
                                    state.galat["topik"]?.let {
                                        Text(text = it)
                                    }
                                },
                                trailingIcon = {
                                    if (!state.topikTerkunci) {
                                        Icon(
                                            imageVector = if (dropdownTopikTerbuka) {
                                                Icons.Default.KeyboardArrowUp
                                            } else {
                                                Icons.Default.KeyboardArrowDown
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                singleLine = true,
                                enabled = !state.mengunggah && !state.topikTerkunci,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.entry_materi_radius_14)
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            if (
                                !state.mengunggah &&
                                !state.topikTerkunci &&
                                state.daftarTopik.isNotEmpty()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable {
                                            dropdownTopikTerbuka = true
                                        }
                                )
                            }

                            DropdownMenu(
                                expanded = dropdownTopikTerbuka,
                                onDismissRequest = {
                                    dropdownTopikTerbuka = false
                                },
                                modifier = Modifier.fillMaxWidth(0.88f)
                            ) {
                                state.daftarTopik.forEach { topik ->
                                    val mk = topik.mataKuliahNama
                                        ?.let { "$it • " }
                                        .orEmpty()
                                    val pertemuan = topik.pertemuanKe
                                        ?.let { "P$it - " }
                                        .orEmpty()

                                    DropdownMenuItem(
                                        text = {
                                            Text("$mk$pertemuan${topik.namaTopik}")
                                        },
                                        onClick = {
                                            viewModel.pilihTopik(topik.id)
                                            dropdownTopikTerbuka = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 02 - Informasi Materi
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_12)
                        )
                    ) {
                        LabelBagianEntry(
                            nomor = stringResource(R.string.edit_materi_section_info_number_alt),
                            judul = stringResource(R.string.edit_materi_section_info_title),
                            deskripsi = stringResource(R.string.entry_materi_section_info_desc)
                        )

                        OutlinedTextField(
                            value = state.judul,
                            onValueChange = viewModel::ubahJudul,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.edit_materi_title_label)) },
                            placeholder = {
                                Text(stringResource(R.string.entry_materi_title_placeholder))
                            },
                            isError = state.galat["judul_materi"] != null,
                            supportingText = {
                                state.galat["judul_materi"]?.let {
                                    Text(text = it)
                                }
                            },
                            singleLine = true,
                            enabled = !state.mengunggah,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.entry_materi_radius_14)
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    // 03 - Jenis Konten
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_12)
                        )
                    ) {
                        LabelBagianEntry(
                            nomor = stringResource(R.string.entry_materi_section_type_number),
                            judul = stringResource(R.string.entry_materi_section_type_title),
                            deskripsi = stringResource(R.string.entry_materi_section_type_desc)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.entry_materi_spacing_8)
                            )
                        ) {
                            ModeUnggahMateri.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.mode == mode,
                                    onClick = {
                                        viewModel.ubahMode(mode)
                                    },
                                    enabled = !state.mengunggah,
                                    label = {
                                        Text(
                                            text = mode.label,
                                            fontWeight = if (state.mode == mode) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            }
                                        )
                                    },
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.entry_materi_radius_12)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 04 - Konten Materi
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_12)
                        )
                    ) {
                        LabelBagianEntry(
                            nomor = stringResource(R.string.entry_materi_section_content_number),
                            judul = stringResource(R.string.entry_materi_section_content_title),
                            deskripsi = stringResource(R.string.entry_materi_section_content_desc)
                        )

                        when (state.mode) {
                            ModeUnggahMateri.DOKUMEN -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.entry_materi_radius_18)
                                    ),
                                    border = BorderStroke(
                                        dimensionResource(R.dimen.entry_materi_border_thin),
                                        if (state.galat["file"] != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            dimensionResource(R.dimen.entry_materi_padding_18)
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.entry_materi_spacing_14)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.entry_materi_doc_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = stringResource(R.string.entry_materi_doc_formats_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (state.dokumen == null) {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(
                                                    dimensionResource(R.dimen.entry_materi_radius_14)
                                                ),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(
                                                    dimensionResource(R.dimen.entry_materi_border_thin),
                                                    MaterialTheme.colorScheme.outlineVariant
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(
                                                        dimensionResource(R.dimen.entry_materi_padding_20)
                                                    ),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(
                                                        dimensionResource(R.dimen.entry_materi_spacing_10)
                                                    )
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.entry_materi_doc_badges),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )

                                                    Text(
                                                        text = stringResource(R.string.entry_materi_doc_pick_hint),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )

                                                    OutlinedButton(
                                                        onClick = {
                                                            pemilihDokumen.launch(
                                                                FileUploadHelper.documentMimeTypes
                                                            )
                                                        },
                                                        enabled = !state.mengunggah,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .semantics {
                                                                contentDescription = labelPickDoc
                                                            },
                                                        shape = RoundedCornerShape(
                                                            dimensionResource(R.dimen.entry_materi_radius_12)
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.UploadFile,
                                                            contentDescription = labelPickDoc
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            val dok = state.dokumen!!

                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(
                                                    dimensionResource(R.dimen.entry_materi_radius_14)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            dimensionResource(R.dimen.entry_materi_padding_14)
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            dimensionResource(R.dimen.entry_materi_spacing_4)
                                                        )
                                                    ) {
                                                        Text(
                                                            text = dok.fileName,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                        Text(
                                                            text = formatUkuranBerkas(dok.sizeBytes),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }

                                                    IconButton(
                                                        onClick = viewModel::hapusDokumen,
                                                        enabled = !state.mengunggah
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = stringResource(
                                                                R.string.entry_materi_doc_delete
                                                            ),
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        state.galat["file"]?.let { pesan ->
                                            Text(
                                                text = pesan,
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }

                            ModeUnggahMateri.GAMBAR -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.entry_materi_radius_18)
                                    ),
                                    border = BorderStroke(
                                        dimensionResource(R.dimen.entry_materi_border_thin),
                                        if (state.galat["gambar"] != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            dimensionResource(R.dimen.entry_materi_padding_18)
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.entry_materi_spacing_14)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.entry_materi_image_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = stringResource(R.string.entry_materi_image_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        OutlinedButton(
                                            onClick = {
                                                pemilihGambar.launch(
                                                    FileUploadHelper.imageMimeTypes
                                                )
                                            },
                                            enabled = !state.mengunggah,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .semantics {
                                                    contentDescription = labelAddImage
                                                },
                                            shape = RoundedCornerShape(
                                                dimensionResource(R.dimen.entry_materi_radius_12)
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = labelAddImage
                                            )
                                        }

                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(
                                                dimensionResource(R.dimen.entry_materi_radius_10)
                                            )
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.entry_materi_image_count,
                                                    state.gambar.size
                                                ),
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.entry_materi_padding_12),
                                                    vertical = dimensionResource(R.dimen.entry_materi_padding_8)
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }

                                        state.gambar.forEach { item ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(
                                                    dimensionResource(R.dimen.entry_materi_radius_12)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            dimensionResource(R.dimen.entry_materi_padding_12)
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            dimensionResource(R.dimen.entry_materi_spacing_4)
                                                        )
                                                    ) {
                                                        Text(
                                                            text = item.fileName,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = formatUkuranBerkas(item.sizeBytes),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    IconButton(
                                                        onClick = {
                                                            viewModel.hapusGambar(item)
                                                        },
                                                        enabled = !state.mengunggah
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = stringResource(
                                                                R.string.entry_materi_image_delete
                                                            ),
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        state.galat["gambar"]?.let { pesan ->
                                            Text(
                                                text = pesan,
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }

                            ModeUnggahMateri.TEKS -> {
                                OutlinedTextField(
                                    value = state.teks,
                                    onValueChange = viewModel::ubahTeks,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(stringResource(R.string.entry_materi_text_label)) },
                                    placeholder = {
                                        Text(stringResource(R.string.entry_materi_text_placeholder))
                                    },
                                    isError = state.galat["teks"] != null,
                                    supportingText = {
                                        state.galat["teks"]?.let {
                                            Text(text = it)
                                        }
                                    },
                                    minLines = 7,
                                    maxLines = 12,
                                    enabled = !state.mengunggah,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.entry_materi_radius_14)
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        }
                    }

                    // Pesan Galat Umum
                    state.pesanGalat?.let { pesan ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.entry_materi_radius_14)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = pesan,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.entry_materi_padding_16)
                                )
                            )
                        }
                    }

                    // Tombol Unggah (icon-only)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.entry_materi_spacing_10)
                        )
                    ) {
                        Button(
                            onClick = viewModel::unggah,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.entry_materi_button_height))
                                .semantics { contentDescription = labelUpload },
                            enabled = !state.mengunggah && !state.memuatTopik,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.entry_materi_radius_14)
                            )
                        ) {
                            if (state.mengunggah) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(
                                        dimensionResource(R.dimen.entry_materi_loading_size)
                                    ),
                                    strokeWidth = dimensionResource(R.dimen.entry_materi_loading_stroke),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.UploadFile,
                                    contentDescription = labelUpload
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.entry_materi_footer_note),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(
                            dimensionResource(R.dimen.entry_materi_padding_8)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun LabelBagianEntry(
    nomor: String,
    judul: String,
    deskripsi: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.entry_materi_spacing_12)
        )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.entry_materi_radius_11)
            )
        ) {
            Text(
                text = nomor,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.entry_materi_padding_11),
                    vertical = dimensionResource(R.dimen.entry_materi_padding_8)
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.entry_materi_spacing_4)
            )
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = deskripsi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatUkuranBerkas(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"

    val kb = bytes / 1024.0

    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f KB", kb)
    }
}