package com.example.studypilot.ui.fitur.dashboard.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.data.modeldata.LastStudiedMaterialDto
import com.example.studypilot.data.modeldata.LatestEvaluationSummaryDto
import com.example.studypilot.data.modeldata.RecommendationDto
import com.example.studypilot.data.modeldata.TopicMasterySummaryDto
import com.example.studypilot.ui.fitur.dashboard.viewmodel.DashboardUiState
import com.example.studypilot.ui.fitur.dashboard.viewmodel.DashboardViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot
import com.example.studypilot.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onKeMataKuliah: () -> Unit = {},
    onKeAI: () -> Unit = {},
    onKeLatihan: () -> Unit = {},
    onKeRiwayat: () -> Unit = {},
    onKeProfil: () -> Unit = {},
    onLogoutSuccess: () -> Unit = {},
    onBukaMateri: (Long) -> Unit = {},
    onBukaHasilEvaluasi: (Long) -> Unit = {},
    onKlikRekomendasi: (RecommendationDto) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var tampilkanDialogLogout by remember { mutableStateOf(false) }

    // Refresh otomatis saat kembali ke Dashboard (misalnya setelah membuka Detail Materi).
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.muat()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (tampilkanDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogLogout = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = "Konfirmasi Logout",
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari akun StudyPilot?",
                    color = TextSecondaryGray
                )
            },
            dismissButton = {
                OutlinedIconButton(
                    onClick = { tampilkanDialogLogout = false }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Batal",
                        tint = TextSecondaryGray
                    )
                }
            },
            confirmButton = {
                FilledIconButton(
                    onClick = {
                        tampilkanDialogLogout = false
                        onLogoutSuccess()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Keluar"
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
            eyebrow = "",
            judul = stringResource(R.string.app_name),
            subjudul = null,
            leading = {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = NavyPrimary,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        color = PureWhite,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            actions = {
                IconButton(onClick = { tampilkanDialogLogout = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Keluar akun",
                        tint = NavyPrimary
                    )
                }
            }
        )

        when (val currentState = state) {
            is DashboardUiState.Memuat -> {
                DashboardLoading()
            }

            is DashboardUiState.Gagal -> {
                DashboardError(
                    pesan = currentState.pesan,
                    onCobaLagi = viewModel::muat
                )
            }

            is DashboardUiState.Berhasil -> {
                val data = currentState.data

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = dimensionResource(
                            R.dimen.dashboard_screen_horizontal
                        ),
                        vertical = dimensionResource(
                            R.dimen.dashboard_screen_vertical
                        )
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(
                            R.dimen.dashboard_section_spacing
                        )
                    )
                ) {
                    if (currentState.sedangRefresh) {
                        item {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = MediumBlueSecondary
                            )
                        }
                    }

                    currentState.pesanErrorRefresh?.let { pesan ->
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = pesan,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    // Ringkasan Evaluasi & Rekomendasi (progres sebagai informasi pendukung).
                    item {
                        KartuRingkasanBelajar(
                            progres = data.overallProgressPercentage,
                            totalMataKuliah = data.totalCourses,
                            totalMateri = data.totalMaterials,
                            evaluasiTerakhir = data.latestEvaluation,
                            rekomendasiUtama = data.recommendations.firstOrNull(),
                            onBukaHasilEvaluasi = onBukaHasilEvaluasi,
                            onKlikRekomendasi = onKlikRekomendasi
                        )
                    }

                    item {
                        BagianAksesCepat(
                            onKeMataKuliah = onKeMataKuliah,
                            onKeLatihan = onKeLatihan
                        )
                    }

                    // Bagian Recent Materi selalu ditampilkan.
                    item {
                        JudulBagian(
                            judul = stringResource(R.string.dashboard_recent_material)
                        )
                    }

                    if (data.recentMaterials.isNotEmpty()) {
                        items(
                            items = data.recentMaterials,
                            key = { "recent_${it.id}_${it.title}" }
                        ) { materi ->
                            KartuTerakhirDipelajari(
                                materi = materi,
                                onBukaMateri = {
                                    if (materi.id > 0L) {
                                        onBukaMateri(materi.id)
                                    } else {
                                        onKeMataKuliah()
                                    }
                                }
                            )
                        }
                    } else {
                        item {
                            KartuRecentMateriKosong(
                                onKeMataKuliah = onKeMataKuliah
                            )
                        }
                    }

                    if (data.recommendations.isNotEmpty()) {
                        item {
                            JudulBagian(
                                judul = stringResource(
                                    R.string.dashboard_recommendation
                                ),
                                keterangan = stringResource(
                                    R.string.dashboard_ui_recommendation_description
                                )
                            )
                        }

                        items(data.recommendations) { rekomendasi ->
                            ItemRekomendasi(
                                rekomendasi = rekomendasi,
                                onKlik = {
                                    onKlikRekomendasi(rekomendasi)
                                }
                            )
                        }
                    }

                    if (data.topicMasterySummary.isNotEmpty()) {
                        item {
                            JudulBagian(
                                judul = stringResource(
                                    R.string.dashboard_mastery
                                ),
                                keterangan = stringResource(
                                    R.string.dashboard_ui_mastery_description
                                )
                            )
                        }

                        items(data.topicMasterySummary) { topik ->
                            ItemPenguasaanTopik(topik)
                        }
                    }

                    item {
                        Spacer(
                            modifier = Modifier.height(
                                dimensionResource(
                                    R.dimen.dashboard_bottom_spacing
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasanBelajar(
    progres: Number,
    totalMataKuliah: Int,
    totalMateri: Int,
    evaluasiTerakhir: LatestEvaluationSummaryDto?,
    rekomendasiUtama: RecommendationDto?,
    onBukaHasilEvaluasi: (Long) -> Unit,
    onKlikRekomendasi: (RecommendationDto) -> Unit
) {
    val persentase = progres.toFloat().coerceIn(0f, 100f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.dashboard_progress_radius)
        ),
        colors = CardDefaults.cardColors(
            containerColor = NavyPrimary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.dashboard_progress_padding)
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.dashboard_card_content_spacing)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Evaluasi & Rekomendasi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )

                    Text(
                        text = "Ringkasan hasil belajar terbaru kamu",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.75f)
                    )
                }

                Surface(
                    color = PureWhite.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "${persentase.toInt()}% progres",
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentYellow
                    )
                }
            }

            // Blok Evaluasi Terakhir
            val evaluasiModifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PureWhite.copy(alpha = 0.10f))
                .then(
                    if (evaluasiTerakhir != null) {
                        Modifier.clickable {
                            onBukaHasilEvaluasi(evaluasiTerakhir.id)
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(14.dp)

            Row(
                modifier = evaluasiModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = PureWhite.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = AccentYellow
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_ui_latest_evaluation),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.75f)
                    )

                    if (evaluasiTerakhir != null) {
                        Text(
                            text = evaluasiTerakhir.topicTitle?.takeIf { it.isNotBlank() }
                                ?: evaluasiTerakhir.masteryCategory,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "${evaluasiTerakhir.masteryCategory} •${evaluasiTerakhir.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = "Belum ada evaluasi",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )

                        Text(
                            text = "Kerjakan latihan atau quiz untuk melihat skor.",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.75f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (evaluasiTerakhir != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${evaluasiTerakhir.score}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AccentYellow
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = stringResource(
                                R.string.dashboard_ui_view_result
                            ),
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Blok Rekomendasi Utama
            val rekomendasiModifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PureWhite.copy(alpha = 0.10f))
                .then(
                    if (rekomendasiUtama != null) {
                        Modifier.clickable {
                            onKlikRekomendasi(rekomendasiUtama)
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(14.dp)

            Row(
                modifier = rekomendasiModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = PureWhite.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = AccentYellow
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_recommendation),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.75f)
                    )

                    if (rekomendasiUtama != null) {
                        Text(
                            text = rekomendasiUtama.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        val infoRekomendasi = rekomendasiUtama.suggestedDifficulty
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "${stringResource(R.string.dashboard_ui_suggested_level)}:$it" }
                            ?: rekomendasiUtama.reason?.takeIf { it.isNotBlank() }

                        if (!infoRekomendasi.isNullOrBlank()) {
                            Text(
                                text = infoRekomendasi,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = "Belum ada rekomendasi",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )

                        Text(
                            text = "Rekomendasi muncul setelah ada hasil evaluasi.",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.75f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (rekomendasiUtama != null) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = stringResource(
                            R.string.dashboard_ui_start_recommendation
                        ),
                        tint = AccentYellow
                    )
                }
            }

            HorizontalDivider(color = PureWhite.copy(alpha = 0.2f))

            // Statistik pendukung ringkas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.dashboard_stat_spacing)
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemStatistik(
                    modifier = Modifier.weight(1f),
                    angka = totalMataKuliah.toString(),
                    label = stringResource(R.string.dashboard_total_courses)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(
                            dimensionResource(
                                R.dimen.dashboard_stat_divider_height
                            )
                        )
                        .background(PureWhite.copy(alpha = 0.3f))
                )

                ItemStatistik(
                    modifier = Modifier.weight(1f),
                    angka = totalMateri.toString(),
                    label = stringResource(R.string.dashboard_total_materials)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(
                            dimensionResource(
                                R.dimen.dashboard_stat_divider_height
                            )
                        )
                        .background(PureWhite.copy(alpha = 0.3f))
                )

                ItemStatistik(
                    modifier = Modifier.weight(1f),
                    angka = "${persentase.toInt()}%",
                    label = "Progres"
                )
            }
        }
    }
}

@Composable
private fun ItemStatistik(
    modifier: Modifier = Modifier,
    angka: String,
    label: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = angka,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PureWhite,
            maxLines = 1
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite.copy(alpha = 0.75f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BagianAksesCepat(
    onKeMataKuliah: () -> Unit,
    onKeLatihan: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.dashboard_title_spacing)
        )
    ) {
        JudulBagian(
            judul = stringResource(R.string.dashboard_quick_access),
            keterangan = stringResource(
                R.string.dashboard_ui_quick_description
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(
                    R.dimen.dashboard_quick_card_spacing
                )
            )
        ) {
            KartuAksesCepat(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                judul = stringResource(R.string.nav_courses),
                warna = MediumBlueSecondary,
                onClick = onKeMataKuliah
            )

            KartuAksesCepat(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.CheckCircle,
                judul = stringResource(R.string.dashboard_ui_practice),
                warna = SuccessGreen,
                onClick = onKeLatihan
            )
        }
    }
}

@Composable
private fun KartuAksesCepat(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    judul: String,
    warna: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(
                dimensionResource(R.dimen.dashboard_quick_card_height)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.dashboard_quick_card_radius)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    dimensionResource(
                        R.dimen.dashboard_quick_card_padding
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(
                        dimensionResource(
                            R.dimen.dashboard_quick_icon_size
                        )
                    )
                    .background(
                        color = warna.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(
                            dimensionResource(
                                R.dimen.dashboard_quick_icon_radius
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = judul,
                    tint = warna
                )
            }

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(
                        R.dimen.dashboard_quick_text_spacing
                    )
                )
            )

            Text(
                text = judul,
                style = MaterialTheme.typography.labelMedium,
                color = TextDarkNavy,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JudulBagian(
    judul: String,
    keterangan: String? = null
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.dashboard_title_spacing)
        )
    ) {
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        if (!keterangan.isNullOrBlank()) {
            Text(
                text = keterangan,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryGray
            )
        }
    }
}

@Composable
private fun KartuTerakhirDipelajari(
    materi: LastStudiedMaterialDto,
    onBukaMateri: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBukaMateri),
        shape = RoundedCornerShape(
            dimensionResource(
                R.dimen.dashboard_content_card_radius
            )
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(
                        R.dimen.dashboard_content_card_padding
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(
                    R.dimen.dashboard_card_content_spacing
                )
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            dimensionResource(
                                R.dimen.dashboard_content_icon_size
                            )
                        )
                        .background(
                            SurfaceLightBlue,
                            RoundedCornerShape(
                                dimensionResource(
                                    R.dimen.dashboard_content_icon_radius
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = MediumBlueSecondary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = materi.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val subjudul = listOfNotNull(
                        materi.courseName,
                        materi.topicTitle
                    ).joinToString(" • ")

                    if (subjudul.isNotBlank()) {
                        Text(
                            text = subjudul,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryGray
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderLightBlue)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = materi.processingStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryGray
                )

                FilledTonalIconButton(
                    onClick = onBukaMateri,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = SurfaceLightBlue,
                        contentColor = MediumBlueSecondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = stringResource(
                            R.string.dashboard_continue_learning
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuRecentMateriKosong(
    onKeMataKuliah: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKeMataKuliah),
        shape = RoundedCornerShape(
            dimensionResource(
                R.dimen.dashboard_content_card_radius
            )
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(
                        R.dimen.dashboard_content_card_padding
                    )
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(
                        dimensionResource(
                            R.dimen.dashboard_content_icon_size
                        )
                    )
                    .background(
                        SurfaceLightBlue,
                        RoundedCornerShape(
                            dimensionResource(
                                R.dimen.dashboard_content_icon_radius
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MediumBlueSecondary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Belum ada materi terbaru",
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Buka halaman Materi untuk mulai belajar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryGray
                )
            }

            FilledTonalIconButton(
                onClick = onKeMataKuliah,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = SurfaceLightBlue,
                    contentColor = MediumBlueSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = stringResource(R.string.nav_courses)
                )
            }
        }
    }
}

@Composable
private fun ItemPenguasaanTopik(
    topik: TopicMasterySummaryDto
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            dimensionResource(
                R.dimen.dashboard_content_card_radius
            )
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.dashboard_topic_padding)
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(
                    R.dimen.dashboard_card_content_spacing
                )
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = topik.topicTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    topik.courseName?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryGray
                        )
                    }
                }

                Text(
                    text = "${topik.masteryPercentage.toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MediumBlueSecondary
                )
            }

            LinearProgressIndicator(
                progress = {
                    (topik.masteryPercentage.toFloat() / 100f)
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        dimensionResource(
                            R.dimen.dashboard_topic_progress_height
                        )
                    ),
                color = MediumBlueSecondary,
                trackColor = SurfaceLightBlue
            )

            Text(
                text = topik.masteryCategory,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryGray
            )
        }
    }
}

@Composable
private fun ItemRekomendasi(
    rekomendasi: RecommendationDto,
    onKlik: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik),
        shape = RoundedCornerShape(
            dimensionResource(
                R.dimen.dashboard_content_card_radius
            )
        ),
        colors = CardDefaults.cardColors(
            containerColor = SuccessSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.dashboard_card_elevation
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(
                        R.dimen.dashboard_content_card_padding
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(
                    R.dimen.dashboard_card_content_spacing
                )
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            dimensionResource(
                                R.dimen.dashboard_content_icon_size
                            )
                        )
                        .background(
                            PureWhite.copy(alpha = 0.8f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = SuccessGreen
                    )
                }

                Text(
                    text = rekomendasi.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            }

            if (rekomendasi.description.isNotBlank()) {
                Text(
                    text = rekomendasi.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDarkNavy
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    rekomendasi.reason?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = "${stringResource(R.string.recommendation_reason)}:$it",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen
                        )
                    }

                    rekomendasi.suggestedDifficulty?.let {
                        Text(
                            text = "${stringResource(R.string.dashboard_ui_suggested_level)}:$it",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryGray
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onKlik,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = PureWhite.copy(alpha = 0.85f),
                        contentColor = SuccessGreen
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = stringResource(
                            R.string.dashboard_ui_start_recommendation
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.dashboard_loading_spacing)
            )
        ) {
            CircularProgressIndicator(color = MediumBlueSecondary)

            Text(
                text = stringResource(R.string.dashboard_ui_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )
        }
    }
}

@Composable
private fun DashboardError(
    pesan: String,
    onCobaLagi: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                dimensionResource(R.dimen.dashboard_error_padding)
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(
                dimensionResource(
                    R.dimen.dashboard_content_card_radius
                )
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        dimensionResource(
                            R.dimen.dashboard_content_card_padding
                        )
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(
                        R.dimen.dashboard_loading_spacing
                    )
                )
            ) {
                Text(
                    text = stringResource(
                        R.string.dashboard_ui_error_title
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )

                Text(
                    text = pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray
                )

                FilledIconButton(
                    onClick = onCobaLagi,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = NavyPrimary,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.button_retry)
                    )
                }
            }
        }
    }
}