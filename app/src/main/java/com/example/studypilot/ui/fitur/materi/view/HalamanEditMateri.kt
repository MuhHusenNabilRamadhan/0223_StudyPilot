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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.materi.viewmodel.EditMateriViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun EditMateriScreen(
    viewModel: EditMateriViewModel,
    onBack: () -> Unit = {},
    onSelesai: () -> Unit = onBack,
    onHapusSelesai: () -> Unit = onSelesai
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tampilkanDialogHapus by remember { mutableStateOf(false) }
    val sedangSibuk = state.sedangMenyimpan || state.sedangMenghapus

    val labelCancel = stringResource(R.string.course_list_cancel)
    val labelDelete = stringResource(R.string.detail_materi_delete_button)
    val labelSave = stringResource(R.string.profil_save_changes)
    val labelClose = stringResource(R.string.course_list_close)

    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses != null) {
            viewModel.hapusPesan()
            onSelesai()
        }
    }

    LaunchedEffect(state.terhapus) {
        if (state.terhapus) {
            viewModel.hapusPesan()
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
                    text = stringResource(R.string.detail_materi_delete_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val namaMateri = state.judul.trim().ifBlank {
                    stringResource(R.string.edit_materi_fallback_name)
                }
                Text(
                    text = stringResource(
                        R.string.edit_materi_delete_message,
                        namaMateri
                    )
                )
            },
            dismissButton = {
                OutlinedIconButton(
                    onClick = { tampilkanDialogHapus = false },
                    enabled = !state.sedangMenghapus,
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
                        tampilkanDialogHapus = false
                        viewModel.hapusMateri()
                    },
                    enabled = !state.sedangMenghapus,
                    modifier = Modifier.semantics { contentDescription = labelDelete },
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
            judul = stringResource(R.string.edit_materi_title),
            subjudul = stringResource(R.string.edit_materi_subtitle),
            onBack = onBack,
            backEnabled = !sedangSibuk,
            backContentDescription = stringResource(R.string.action_back)
        )

        if (state.sedangMemuat) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.edit_materi_spacing_14)
                    )
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = stringResource(R.string.edit_materi_loading),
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
                        horizontal = dimensionResource(R.dimen.edit_materi_screen_horizontal),
                        vertical = dimensionResource(R.dimen.edit_materi_screen_vertical)
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.edit_materi_section_spacing)
                )
            ) {
                // Pengantar
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.edit_materi_spacing_8)
                    )
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.edit_materi_radius_50)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.edit_materi_eyebrow),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.edit_materi_padding_12),
                                vertical = dimensionResource(R.dimen.edit_materi_padding_6)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Text(
                        text = stringResource(R.string.edit_materi_heading),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = stringResource(R.string.edit_materi_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Informasi berkas
                if (state.namaFile.isNotBlank()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.edit_materi_spacing_12)
                        )
                    ) {
                        LabelBagianEdit(
                            nomor = stringResource(R.string.edit_materi_section_file_number),
                            judul = stringResource(R.string.edit_materi_section_file_title),
                            deskripsi = stringResource(R.string.edit_materi_section_file_desc)
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.edit_materi_radius_18)
                            ),
                            border = BorderStroke(
                                dimensionResource(R.dimen.edit_materi_border_thin),
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.edit_materi_padding_16)
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.edit_materi_spacing_12)
                                )
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.edit_materi_radius_12)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.edit_materi_file_badge),
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.edit_materi_padding_12),
                                            vertical = dimensionResource(R.dimen.edit_materi_padding_14)
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.edit_materi_spacing_4)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.edit_materi_attached_file),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = state.namaFile,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Form judul
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.edit_materi_spacing_12)
                    )
                ) {
                    LabelBagianEdit(
                        nomor = if (state.namaFile.isNotBlank()) {
                            stringResource(R.string.edit_materi_section_info_number_alt)
                        } else {
                            stringResource(R.string.edit_materi_section_file_number)
                        },
                        judul = stringResource(R.string.edit_materi_section_info_title),
                        deskripsi = stringResource(R.string.edit_materi_section_info_desc)
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.edit_materi_radius_18)
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.edit_materi_border_thin),
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.edit_materi_padding_18)
                            ),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.edit_materi_spacing_12)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.edit_materi_title_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            OutlinedTextField(
                                value = state.judul,
                                onValueChange = viewModel::ubahJudul,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(stringResource(R.string.edit_materi_title_placeholder))
                                },
                                singleLine = true,
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.edit_materi_radius_14)
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            Text(
                                text = stringResource(R.string.edit_materi_title_helper),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Pesan error
                state.pesanError?.let { pesan ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.edit_materi_radius_14)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.edit_materi_padding_14),
                                vertical = dimensionResource(R.dimen.edit_materi_padding_10)
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.edit_materi_spacing_8)
                            )
                        ) {
                            Text(
                                text = pesan,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = viewModel::hapusPesan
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

                // Tombol simpan & hapus (icon-only)
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.edit_materi_spacing_10)
                    )
                ) {
                    Button(
                        onClick = viewModel::simpanPerubahan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.edit_materi_button_height))
                            .semantics { contentDescription = labelSave },
                        enabled = !sedangSibuk,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.edit_materi_radius_14)
                        )
                    ) {
                        if (state.sedangMenyimpan) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.edit_materi_loading_size)
                                ),
                                strokeWidth = dimensionResource(R.dimen.edit_materi_loading_stroke),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = labelSave
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { tampilkanDialogHapus = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.edit_materi_button_height))
                            .semantics { contentDescription = labelDelete },
                        enabled = !sedangSibuk,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.edit_materi_radius_14)
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.edit_materi_border_thin),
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
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.edit_materi_loading_size)
                                ),
                                strokeWidth = dimensionResource(R.dimen.edit_materi_loading_stroke),
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = labelDelete
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.edit_materi_footer_note),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.edit_materi_padding_8)
                    )
                )
            }
        }
    }
}

@Composable
private fun LabelBagianEdit(
    nomor: String,
    judul: String,
    deskripsi: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.edit_materi_spacing_12)
        )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.edit_materi_radius_11)
            )
        ) {
            Text(
                text = nomor,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.edit_materi_padding_11),
                    vertical = dimensionResource(R.dimen.edit_materi_padding_8)
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.edit_materi_spacing_4)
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