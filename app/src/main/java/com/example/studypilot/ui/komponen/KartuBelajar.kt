package com.example.studypilot.ui.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studypilot.data.modeldata.ChatMessageDto
import com.example.studypilot.data.modeldata.CourseDto
import com.example.studypilot.data.modeldata.MaterialDto
import com.example.studypilot.data.modeldata.RecommendationDto
import com.example.studypilot.data.modeldata.TopicDto
import com.example.studypilot.ui.theme.BorderLightBlue
import com.example.studypilot.ui.theme.ErrorRed
import com.example.studypilot.ui.theme.MediumBlueSecondary
import com.example.studypilot.ui.theme.NavyPrimary
import com.example.studypilot.ui.theme.PureWhite
import com.example.studypilot.ui.theme.SurfaceLightBlue
import com.example.studypilot.ui.theme.SurfaceTintBlue
import com.example.studypilot.ui.theme.TextDarkNavy
import com.example.studypilot.ui.theme.TextMutedGray
import com.example.studypilot.ui.theme.TextSecondaryGray

@Composable
fun CourseCard(
    course: CourseDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    progressPercentage: Float? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderLightBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = NavyPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (!course.kodeMk.isNullOrBlank()) {
                        Text(
                            text = course.kodeMk,
                            style = MaterialTheme.typography.labelMedium,
                            color = MediumBlueSecondary
                        )
                    }
                    Text(
                        text = course.namaMk,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDarkNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed)
                }
            }

            if (!course.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = course.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${course.jumlahTopik} Topik",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryGray
                )
                if (progressPercentage != null) {
                    Text(
                        text = "${progressPercentage.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (progressPercentage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (progressPercentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MediumBlueSecondary,
                    trackColor = SurfaceLightBlue,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun TopicCard(
    topic: TopicDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    masteryCategory: String? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderLightBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NavyPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${topic.pertemuanKe ?: "-"}",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val subjudul = when {
                        topic.pertemuanKe != null -> "Pertemuan ${topic.pertemuanKe}"
                        !topic.mataKuliahNama.isNullOrBlank() -> topic.mataKuliahNama
                        else -> "Topik Pembelajaran"
                    }
                    Text(
                        text = subjudul,
                        style = MaterialTheme.typography.labelMedium,
                        color = MediumBlueSecondary
                    )
                    Text(
                        text = topic.namaTopik,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDarkNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed)
                }
            }

            if (!topic.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = topic.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${topic.jumlahMateri} Materi",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryGray
                )
                if (!masteryCategory.isNullOrBlank()) {
                    MasteryBadge(category = masteryCategory)
                }
            }
        }
    }
}

@Composable
fun MaterialCard(
    material: MaterialDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jenis = material.jenisFile.orEmpty().lowercase()
    val icon = when {
        jenis.contains("pdf") -> Icons.Default.PictureAsPdf
        jenis.contains("ppt") -> Icons.Default.Slideshow
        jenis.contains("image") || jenis.contains("jpg") || jenis.contains("jpeg") || jenis.contains("png") -> Icons.Default.Image
        else -> Icons.Default.Description
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderLightBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = NavyPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = material.judulMateri,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDarkNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val namaFile = material.lokasiFile
                        ?.substringAfterLast('/')
                        ?.takeIf { it.isNotBlank() }
                        ?: "Input Teks Langsung"
                    val subtitle = buildString {
                        append(namaFile)
                        if (!material.jenisFile.isNullOrBlank()) {
                            append(" • ${material.jenisFile.uppercase()}")
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProcessingStatusBadge(status = material.statusPemrosesan.name)
                if (!material.catatanPemrosesan.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = material.catatanPemrosesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressCard(
    title: String,
    subtitle: String,
    progressPercentage: Float,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderLightBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDarkNavy
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray
                    )
                }
                if (!badgeText.isNullOrBlank()) {
                    MasteryBadge(category = badgeText)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Progres Penguasaan",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondaryGray
                )
                Text(
                    text = "${progressPercentage.toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (progressPercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = NavyPrimary,
                trackColor = SurfaceLightBlue,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun RecommendationCard(
    recommendation: RecommendationDto,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onActionClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLightBlue),
        border = BorderStroke(1.dp, BorderLightBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfaceTintBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recommendation.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextDarkNavy
                    )

                    recommendation.suggestedDifficulty
                        ?.takeIf { it.isNotBlank() }
                        ?.let { difficulty ->
                            Text(
                                text = "Tingkat disarankan: ${
                                    difficulty.replaceFirstChar { it.uppercase() }
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = MediumBlueSecondary
                            )
                        }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recommendation.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )

            // Simpan hasil getter ke variabel lokal agar smart cast aman.
            val reason = recommendation.reason

            if (!reason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedGray
                )
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessageDto,
    modifier: Modifier = Modifier
) {
    val isUser = message.isUser
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) NavyPrimary else PureWhite,
            border = if (isUser) null else BorderStroke(1.dp, BorderLightBlue),
            tonalElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MediumBlueSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "StudyPilot AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MediumBlueSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) PureWhite else TextDarkNavy
                )
                if (!isUser && message.foundInMaterial == false) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Catatan: Informasi tidak ditemukan secara eksplisit pada materi terpilih.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedGray
                    )
                }
            }
        }
    }
}