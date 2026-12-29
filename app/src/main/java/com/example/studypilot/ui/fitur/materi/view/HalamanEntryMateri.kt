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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
            judul = "Tambah Materi",
            subjudul = "Tambahkan bahan pembelajaranmu",
            onBack = onBack,
            backEnabled = !state.mengunggah,
            backContentDescription = "Kembali"
        )

        when {
            state.memuatTopik -> {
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
                            text = "Memuat daftar topik...",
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
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Topik Belum Tersedia",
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
                                    contentDescription = "Coba Lagi"
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Coba Lagi"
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
                            text = "Siapkan Materi Belajarmu",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = "Pilih topik tujuan, kemudian tambahkan materi menggunakan format yang tersedia.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // 01 - Lokasi Materi
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabelBagianEntry(
                            nomor = "01",
                            judul = "Lokasi Materi",
                            deskripsi = "Tentukan mata kuliah dan topik tujuan."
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
                                label = { Text("Topik / Pertemuan") },
                                placeholder = {
                                    Text("Pilih topik tujuan materi")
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
                                shape = RoundedCornerShape(14.dp),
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabelBagianEntry(
                            nomor = "02",
                            judul = "Informasi Materi",
                            deskripsi = "Berikan judul yang mudah dikenali."
                        )

                        OutlinedTextField(
                            value = state.judul,
                            onValueChange = viewModel::ubahJudul,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Judul Materi") },
                            placeholder = {
                                Text("Contoh: Modul 1 - Pengenalan Kotlin")
                            },
                            isError = state.galat["judul_materi"] != null,
                            supportingText = {
                                state.galat["judul_materi"]?.let {
                                    Text(text = it)
                                }
                            },
                            singleLine = true,
                            enabled = !state.mengunggah,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    // 03 - Jenis Konten
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabelBagianEntry(
                            nomor = "03",
                            judul = "Jenis Konten Materi",
                            deskripsi = "Pilih format materi yang akan ditambahkan."
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 04 - Konten Materi
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabelBagianEntry(
                            nomor = "04",
                            judul = "Konten Materi",
                            deskripsi = "Tambahkan dokumen, gambar, atau teks."
                        )

                        when (state.mode) {
                            ModeUnggahMateri.DOKUMEN -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.galat["file"] != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = "Dokumen Pembelajaran",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = "Format yang didukung: PDF, DOC, DOCX, PPT, PPTX, dan TXT.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (state.dokumen == null) {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(20.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Text(
                                                        text = "PDF · DOCX · PPTX · TXT",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )

                                                    Text(
                                                        text = "Pilih dokumen dari perangkatmu",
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
                                                                contentDescription = "Pilih Dokumen"
                                                            },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.UploadFile,
                                                            contentDescription = "Pilih Dokumen"
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            val dok = state.dokumen!!

                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                                            contentDescription = "Hapus dokumen",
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
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.galat["gambar"] != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = "Gambar Materi",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = "Pilih gambar materi atau catatan pembelajaran dari perangkatmu.",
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
                                                    contentDescription = "Tambah Gambar"
                                                },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Tambah Gambar"
                                            )
                                        }

                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "${state.gambar.size} gambar dipilih",
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 8.dp
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }

                                        state.gambar.forEach { item ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                                            contentDescription = "Hapus gambar",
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
                                    label = { Text("Isi Teks Materi") },
                                    placeholder = {
                                        Text("Tulis atau tempel catatan materi di sini...")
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
                                    shape = RoundedCornerShape(14.dp),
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = pesan,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    // Tombol Unggah (icon-only)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = viewModel::unggah,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .semantics { contentDescription = "Unggah Materi" },
                            enabled = !state.mengunggah && !state.memuatTopik,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (state.mengunggah) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(21.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.UploadFile,
                                    contentDescription = "Unggah Materi"
                                )
                            }
                        }

                        Text(
                            text = "Pastikan topik dan konten materi sudah benar sebelum mengunggah.",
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

private fun formatUkuranBerkas(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"

    val kb = bytes / 1024.0

    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f KB", kb)
    }
}