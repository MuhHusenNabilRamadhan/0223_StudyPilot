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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
                    text = "Hapus Materi?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val namaMateri = state.judul.trim().ifBlank { "materi ini" }
                Text(
                    text = "Apakah kamu yakin ingin menghapus \"$namaMateri\"? Berkas dan data terkait akan dihapus permanen."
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
                        viewModel.hapusMateri()
                    },
                    enabled = !state.sedangMenghapus,
                    modifier = Modifier.semantics { contentDescription = "Hapus Materi" },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Materi"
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
            judul = "Edit Materi",
            subjudul = "Perbarui informasi materi pembelajaran",
            onBack = onBack,
            backEnabled = !sedangSibuk,
            backContentDescription = "Kembali"
        )

        if (state.sedangMemuat) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Memuat data materi...",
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
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Pengantar
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "MANAJEMEN MATERI",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Text(
                        text = "Perbarui Materi",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "Ubah judul materi agar informasi pembelajaranmu tetap terorganisasi dengan baik.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Informasi berkas
                if (state.namaFile.isNotBlank()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabelBagianEdit(
                            nomor = "01",
                            judul = "Berkas Materi",
                            deskripsi = "Berkas yang saat ini terhubung dengan materi."
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "FILE",
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 14.dp
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Berkas Terlampir",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LabelBagianEdit(
                        nomor = if (state.namaFile.isNotBlank()) "02" else "01",
                        judul = "Informasi Materi",
                        deskripsi = "Perbarui judul materi pembelajaran."
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Judul Materi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            OutlinedTextField(
                                value = state.judul,
                                onValueChange = viewModel::ubahJudul,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Masukkan judul materi")
                                },
                                singleLine = true,
                                enabled = !sedangSibuk,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            Text(
                                text = "Gunakan judul yang singkat dan mudah dikenali.",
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 10.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    contentDescription = "Tutup",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Tombol simpan & hapus (icon-only)
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = viewModel::simpanPerubahan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .semantics { contentDescription = "Simpan Perubahan" },
                        enabled = !sedangSibuk,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (state.sedangMenyimpan) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Simpan Perubahan"
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { tampilkanDialogHapus = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .semantics { contentDescription = "Hapus Materi" },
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
                                modifier = Modifier.size(21.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Materi"
                            )
                        }
                    }

                    Text(
                        text = "Pastikan judul materi sudah sesuai sebelum menyimpan. Gunakan tombol hapus jika materi ini tidak lagi diperlukan.",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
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
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(11.dp)
        ) {
            Text(
                text = nomor,
                modifier = Modifier.padding(
                    horizontal = 11.dp,
                    vertical = 8.dp
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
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