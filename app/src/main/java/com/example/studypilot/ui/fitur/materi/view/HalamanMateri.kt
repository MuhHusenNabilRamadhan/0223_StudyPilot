package com.example.studypilot.ui.fitur.materi.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.studypilot.ui.fitur.materi.viewmodel.BarisMataKuliahMateri
import com.example.studypilot.ui.fitur.materi.viewmodel.BarisMateri
import com.example.studypilot.ui.fitur.materi.viewmodel.BarisTopikMateri
import com.example.studypilot.ui.fitur.materi.viewmodel.MateriViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun MateriScreen(
    viewModel: MateriViewModel,
    onBack: () -> Unit = {},
    onTambahMataKuliah: () -> Unit = {},
    onEditMataKuliah: (Int) -> Unit = {},
    onTambahTopik: (mataKuliahId: Int) -> Unit = {},
    onEditTopik: (topikId: Int, mataKuliahId: Int) -> Unit = { _, _ -> },
    onTambahMateri: (topikId: Int) -> Unit = {},
    onBukaDetailMateri: (materiId: Int) -> Unit = {},
    onEditMateri: (materiId: Int) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val labelBack = stringResource(R.string.button_back)
    val labelReset = stringResource(R.string.button_reset)
    val labelDelete = stringResource(R.string.button_delete)
    val labelCancel = stringResource(R.string.button_cancel)
    val labelAddCourseShort = stringResource(R.string.course_add_short)
    val labelShowAll = stringResource(R.string.button_show_all)
    val labelAddCourse = stringResource(R.string.course_add)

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

    var materiAkanDihapus by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var mataKuliahAkanDihapus by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var topikAkanDihapus by remember { mutableStateOf<Pair<Int, String>?>(null) }

    val warnaUtama = MaterialTheme.colorScheme.primary
    val warnaSekunder = MaterialTheme.colorScheme.secondary
    val warnaTeks = MaterialTheme.colorScheme.onSurface
    val warnaTeksSekunder = MaterialTheme.colorScheme.onSurfaceVariant
    val warnaBorder = MaterialTheme.colorScheme.outlineVariant

    // Dialog hapus materi
    materiAkanDihapus?.let { (idMateri, judulMateri) ->
        AlertDialog(
            onDismissRequest = {
                if (state.sedangMenghapusMateri == null) materiAkanDihapus = null
            },
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.material_radius_22)
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.material_delete_title),
                    fontWeight = FontWeight.Bold,
                    color = warnaTeks
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.material_delete_message, judulMateri),
                    color = warnaTeksSekunder
                )
            },
            confirmButton = {
                IconButton(
                    enabled = state.sedangMenghapusMateri == null,
                    onClick = {
                        viewModel.hapusMateri(idMateri)
                        materiAkanDihapus = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = labelDelete,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                IconButton(
                    enabled = state.sedangMenghapusMateri == null,
                    onClick = { materiAkanDihapus = null }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = labelCancel,
                        tint = warnaTeksSekunder
                    )
                }
            }
        )
    }

    // Dialog hapus mata kuliah
    mataKuliahAkanDihapus?.let { (idMk, namaMk) ->
        AlertDialog(
            onDismissRequest = { mataKuliahAkanDihapus = null },
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.material_radius_22)
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.course_list_delete_title),
                    fontWeight = FontWeight.Bold,
                    color = warnaTeks
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.material_delete_course_message, namaMk),
                    color = warnaTeksSekunder
                )
            },
            confirmButton = {
                IconButton(
                    onClick = {
                        viewModel.hapusMataKuliah(idMk)
                        mataKuliahAkanDihapus = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = labelDelete,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                IconButton(onClick = { mataKuliahAkanDihapus = null }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = labelCancel,
                        tint = warnaTeksSekunder
                    )
                }
            }
        )
    }

    // Dialog hapus topik
    topikAkanDihapus?.let { (idTopik, namaTopik) ->
        AlertDialog(
            onDismissRequest = { topikAkanDihapus = null },
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.material_radius_22)
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.material_delete_topic_title),
                    fontWeight = FontWeight.Bold,
                    color = warnaTeks
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.material_delete_topic_message, namaTopik),
                    color = warnaTeksSekunder
                )
            },
            confirmButton = {
                IconButton(
                    onClick = {
                        viewModel.hapusTopik(idTopik)
                        topikAkanDihapus = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = labelDelete,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                IconButton(onClick = { topikAkanDihapus = null }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = labelCancel,
                        tint = warnaTeksSekunder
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
            eyebrow = stringResource(R.string.material_header_brand),
            judul = stringResource(R.string.material_management_title),
            onBack = onBack,
            backContentDescription = labelBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.material_screen_horizontal))
        ) {
            if (state.sedangRefresh) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.material_padding_8)),
                    color = warnaSekunder,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            OutlinedTextField(
                value = state.kataKunci,
                onValueChange = viewModel::ubahPencarian,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.material_padding_18)),
                placeholder = {
                    Text(
                        text = stringResource(R.string.material_search_all),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = warnaSekunder
                    )
                },
                trailingIcon = {
                    if (state.kataKunci.isNotBlank()) {
                        IconButton(onClick = { viewModel.ubahPencarian("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = labelReset,
                                tint = warnaSekunder
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.material_radius_15)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = warnaBorder,
                    focusedBorderColor = warnaSekunder
                )
            )

            Button(
                onClick = onTambahMataKuliah,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.material_padding_12))
                    .height(dimensionResource(R.dimen.material_button_height)),
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.material_radius_13)
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = warnaUtama,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = labelAddCourseShort,
                    fontWeight = FontWeight.SemiBold
                )
            }

            state.pesanSukses?.let { pesan ->
                PesanMateri(pesan = pesan, sukses = true, onTutup = viewModel::hapusPesan)
            }

            state.pesanError?.let { pesan ->
                PesanMateri(pesan = pesan, sukses = false, onTutup = viewModel::hapusPesan)
            }

            when {
                state.sedangMemuat -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.material_spacing_14)
                            )
                        ) {
                            CircularProgressIndicator(
                                color = warnaSekunder,
                                strokeWidth = dimensionResource(R.dimen.material_loading_stroke_3)
                            )
                            Text(
                                text = stringResource(R.string.material_loading_list),
                                color = warnaTeksSekunder,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                state.daftarMataKuliah.isEmpty() -> {
                    val sedangMencariKosong = state.kataKunci.isNotBlank()
                    val labelAksiKosong = if (sedangMencariKosong) labelShowAll else labelAddCourse

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = dimensionResource(R.dimen.material_padding_20)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.material_spacing_14)
                            )
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(
                                    dimensionResource(R.dimen.material_empty_icon_size)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(R.string.material_course_icon),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = warnaSekunder
                                    )
                                }
                            }

                            Text(
                                text = if (sedangMencariKosong) {
                                    stringResource(R.string.material_search_not_found, state.kataKunci)
                                } else {
                                    stringResource(R.string.material_course_empty)
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = warnaTeksSekunder
                            )

                            Button(
                                onClick = {
                                    if (sedangMencariKosong) viewModel.ubahPencarian("") else onTambahMataKuliah()
                                },
                                modifier = Modifier.semantics { contentDescription = labelAksiKosong },
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.material_radius_12)
                                )
                            ) {
                                Text(labelAksiKosong)
                            }
                        }
                    }
                }

                else -> {
                    val sedangMencari = state.kataKunci.isNotBlank()

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(top = dimensionResource(R.dimen.material_padding_18)),
                        contentPadding = PaddingValues(
                            bottom = dimensionResource(R.dimen.material_padding_24)
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.material_spacing_13)
                        )
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = dimensionResource(R.dimen.material_padding_2),
                                        vertical = dimensionResource(R.dimen.material_padding_4)
                                    ),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.material_course_section),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = warnaTeksSekunder,
                                    fontWeight = FontWeight.Bold
                                )

                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(
                                        dimensionResource(R.dimen.material_radius_50)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.material_course_count,
                                            state.daftarMataKuliah.size
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = warnaSekunder,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.material_padding_11),
                                            vertical = dimensionResource(R.dimen.material_padding_6)
                                        )
                                    )
                                }
                            }
                        }

                        items(
                            items = state.daftarMataKuliah,
                            key = { "mk_${it.mataKuliah.id}" }
                        ) { barisMk ->
                            KartuMataKuliahExpandable(
                                barisMk = barisMk,
                                paksaTerbuka = sedangMencari,
                                sedangMenghapusMateri = state.sedangMenghapusMateri,
                                onToggleMk = { viewModel.toggleMataKuliah(barisMk.mataKuliah.id) },
                                onEditMk = { onEditMataKuliah(barisMk.mataKuliah.id) },
                                onHapusMk = {
                                    mataKuliahAkanDihapus = barisMk.mataKuliah.id to barisMk.mataKuliah.namaMk
                                },
                                onTambahTopik = { onTambahTopik(barisMk.mataKuliah.id) },
                                onToggleTopik = viewModel::toggleTopik,
                                onEditTopik = { topikId -> onEditTopik(topikId, barisMk.mataKuliah.id) },
                                onHapusTopik = { topikId, namaTopik ->
                                    topikAkanDihapus = topikId to namaTopik
                                },
                                onTambahMateri = onTambahMateri,
                                onBukaDetailMateri = onBukaDetailMateri,
                                onEditMateri = onEditMateri,
                                onKonfirmasiHapusMateri = { id, judul ->
                                    materiAkanDihapus = id to judul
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
private fun PesanMateri(
    pesan: String,
    sukses: Boolean,
    onTutup: () -> Unit
) {
    val labelClose = stringResource(R.string.button_close)
    val warnaLatar = if (sukses) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    val warnaTeks = if (sukses) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer

    Surface(
        color = warnaLatar,
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.material_radius_12)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.material_padding_8))
    ) {
        Row(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.material_padding_12),
                end = dimensionResource(R.dimen.material_padding_4),
                top = dimensionResource(R.dimen.material_padding_6),
                bottom = dimensionResource(R.dimen.material_padding_6)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pesan,
                color = warnaTeks,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onTutup) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = labelClose,
                    tint = warnaTeks
                )
            }
        }
    }
}

@Composable
private fun KartuMataKuliahExpandable(
    barisMk: BarisMataKuliahMateri,
    paksaTerbuka: Boolean,
    sedangMenghapusMateri: Int?,
    onToggleMk: () -> Unit,
    onEditMk: () -> Unit,
    onHapusMk: () -> Unit,
    onTambahTopik: () -> Unit,
    onToggleTopik: (Int) -> Unit,
    onEditTopik: (Int) -> Unit,
    onHapusTopik: (Int, String) -> Unit,
    onTambahMateri: (Int) -> Unit,
    onBukaDetailMateri: (Int) -> Unit,
    onEditMateri: (Int) -> Unit,
    onKonfirmasiHapusMateri: (Int, String) -> Unit
) {
    val mk = barisMk.mataKuliah
    val terbuka = barisMk.terbuka || paksaTerbuka
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)
    val labelAddTopic = stringResource(R.string.topic_add_short)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            dimensionResource(R.dimen.material_border_thin),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.material_radius_18)
        ),
        shadowElevation = dimensionResource(R.dimen.material_elevation_2),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.material_padding_15))) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleMk),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.material_radius_13)
                    ),
                    modifier = Modifier.size(
                        dimensionResource(R.dimen.material_course_icon_size)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.material_course_icon),
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Spacer(Modifier.width(dimensionResource(R.dimen.material_padding_12)))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.material_spacing_3)
                    )
                ) {
                    mk.kodeMk?.takeIf { it.isNotBlank() }?.let { kode ->
                        Text(
                            text = kode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = mk.namaMk,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    mk.deskripsi?.takeIf { it.isNotBlank() }?.let { deskripsi ->
                        Text(
                            text = deskripsi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = stringResource(R.string.material_topic_count, barisMk.daftarTopik.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(Modifier.width(dimensionResource(R.dimen.material_padding_6)))

                Icon(
                    imageVector = if (terbuka) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            if (terbuka) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        vertical = dimensionResource(R.dimen.material_padding_13)
                    ),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEditMk) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = labelEdit,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onHapusMk) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = labelDelete,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    IconButton(onClick = onTambahTopik) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = labelAddTopic,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (barisMk.daftarTopik.isEmpty()) {
                    Text(
                        text = stringResource(R.string.material_topic_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            vertical = dimensionResource(R.dimen.material_padding_10)
                        )
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.material_spacing_10)
                        )
                    ) {
                        barisMk.daftarTopik.forEach { barisTopik ->
                            KartuTopikExpandable(
                                barisTopik = barisTopik,
                                paksaTerbuka = paksaTerbuka,
                                sedangMenghapusMateri = sedangMenghapusMateri,
                                onToggleTopik = { onToggleTopik(barisTopik.topik.id) },
                                onEditTopik = { onEditTopik(barisTopik.topik.id) },
                                onHapusTopik = {
                                    onHapusTopik(barisTopik.topik.id, barisTopik.topik.namaTopik)
                                },
                                onTambahMateri = { onTambahMateri(barisTopik.topik.id) },
                                onBukaDetailMateri = onBukaDetailMateri,
                                onEditMateri = onEditMateri,
                                onKonfirmasiHapusMateri = onKonfirmasiHapusMateri
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuTopikExpandable(
    barisTopik: BarisTopikMateri,
    paksaTerbuka: Boolean,
    sedangMenghapusMateri: Int?,
    onToggleTopik: () -> Unit,
    onEditTopik: () -> Unit,
    onHapusTopik: () -> Unit,
    onTambahMateri: () -> Unit,
    onBukaDetailMateri: (Int) -> Unit,
    onEditMateri: (Int) -> Unit,
    onKonfirmasiHapusMateri: (Int, String) -> Unit
) {
    val topik = barisTopik.topik
    val terbuka = barisTopik.terbuka || paksaTerbuka
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)
    val labelAddMaterial = stringResource(R.string.material_add_short)

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(
            dimensionResource(R.dimen.material_border_thin),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.material_radius_15)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.material_padding_13))) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleTopik),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = CircleShape,
                    modifier = Modifier.size(
                        dimensionResource(R.dimen.material_topic_dot_size)
                    )
                ) {}

                Spacer(Modifier.width(dimensionResource(R.dimen.material_padding_11)))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.material_spacing_3)
                    )
                ) {
                    topik.pertemuanKe?.let { pertemuan ->
                        Text(
                            text = stringResource(R.string.material_meeting_number, pertemuan),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = topik.namaTopik,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    topik.deskripsi?.takeIf { it.isNotBlank() }?.let { deskripsi ->
                        Text(
                            text = deskripsi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(dimensionResource(R.dimen.material_padding_6)))

                Icon(
                    imageVector = if (terbuka) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            if (terbuka) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.material_padding_7)),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEditTopik) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = labelEdit,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onHapusTopik) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = labelDelete,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }

                    IconButton(onClick = onTambahMateri) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = labelAddMaterial,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (barisTopik.daftarMateri.isEmpty()) {
                    Text(
                        text = stringResource(R.string.material_empty_in_topic),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            vertical = dimensionResource(R.dimen.material_padding_8)
                        )
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.material_spacing_8)
                        )
                    ) {
                        barisTopik.daftarMateri.forEach { barisMateri ->
                            ItemMateriRow(
                                barisMateri = barisMateri,
                                sedangMenghapusMateri = sedangMenghapusMateri,
                                onBukaDetail = { onBukaDetailMateri(barisMateri.materi.id) },
                                onEdit = { onEditMateri(barisMateri.materi.id) },
                                onHapus = {
                                    onKonfirmasiHapusMateri(
                                        barisMateri.materi.id,
                                        barisMateri.materi.judulMateri
                                    )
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
private fun ItemMateriRow(
    barisMateri: BarisMateri,
    sedangMenghapusMateri: Int?,
    onBukaDetail: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val materi = barisMateri.materi
    val sedangMenghapus = sedangMenghapusMateri == materi.id
    val adaPenghapusan = sedangMenghapusMateri != null
    val labelDetail = stringResource(R.string.button_detail)
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            dimensionResource(R.dimen.material_border_thin),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.material_radius_13)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !sedangMenghapus, onClick = onBukaDetail)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.material_padding_11)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.material_spacing_6)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.material_radius_10)
                    ),
                    modifier = Modifier.size(
                        dimensionResource(R.dimen.material_item_icon_size)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.course_list_card_icon),
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(Modifier.width(dimensionResource(R.dimen.material_padding_10)))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.material_spacing_3)
                    )
                ) {
                    Text(
                        text = materi.judulMateri,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    materi.jenisFile?.takeIf { it.isNotBlank() }?.let { jenis ->
                        Text(
                            text = jenis.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            materi.deskripsi?.takeIf { it.isNotBlank() }?.let { deskripsi ->
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.material_spacing_3)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.material_processing_status),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.material_radius_50)
                        )
                    ) {
                        Text(
                            text = materi.statusPemrosesan.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.material_padding_9),
                                vertical = dimensionResource(R.dimen.material_padding_5)
                            )
                        )
                    }
                }

                IconButton(onClick = onBukaDetail, enabled = !adaPenghapusan) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = labelDetail,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onEdit, enabled = !adaPenghapusan) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = labelEdit,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onHapus, enabled = !adaPenghapusan) {
                    if (sedangMenghapus) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.material_loading_size_17)
                            ),
                            strokeWidth = dimensionResource(R.dimen.material_loading_stroke_2),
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
    }
}