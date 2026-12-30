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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.studypilot.R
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
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius_16)),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(dimensionResource(R.dimen.card_border_thin), BorderLightBlue),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation_2)
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_16))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.card_icon_box_44))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.card_radius_12)))
                        .background(SurfaceLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = NavyPrimary
                    )
                }
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_12)))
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
                    Icon(Icons.Default.Edit, contentDescription = labelEdit, tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = labelDelete, tint = ErrorRed)
                }
            }

            if (!course.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_8)))
                Text(
                    text = course.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_12)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.card_course_topic_count, course.jumlahTopik),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryGray
                )
                if (progressPercentage != null) {
                    Text(
                        text = stringResource(
                            R.string.card_percent_format,
                            progressPercentage.toInt()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (progressPercentage != null) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_6)))
                LinearProgressIndicator(
                    progress = { (progressPercentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.card_progress_height_6))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.card_radius_4))),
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
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius_16)),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(dimensionResource(R.dimen.card_border_thin), BorderLightBlue),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation_2)
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_16))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.card_icon_box_40))
                        .clip(CircleShape)
                        .background(NavyPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = topic.pertemuanKe?.toString()
                            ?: stringResource(R.string.card_topic_meeting_placeholder),
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_12)))
                Column(modifier = Modifier.weight(1f)) {
                    val subjudul = when {
                        topic.pertemuanKe != null -> stringResource(
                            R.string.card_topic_meeting_number,
                            topic.pertemuanKe
                        )
                        !topic.mataKuliahNama.isNullOrBlank() -> topic.mataKuliahNama
                        else -> stringResource(R.string.card_topic_default_subtitle)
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
                    Icon(Icons.Default.Edit, contentDescription = labelEdit, tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = labelDelete, tint = ErrorRed)
                }
            }

            if (!topic.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_8)))
                Text(
                    text = topic.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_10)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.card_topic_material_count, topic.jumlahMateri),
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
    val labelEdit = stringResource(R.string.button_edit)
    val labelDelete = stringResource(R.string.button_delete)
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
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius_16)),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(dimensionResource(R.dimen.card_border_thin), BorderLightBlue),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation_2)
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_16))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.card_icon_box_44))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.card_radius_12)))
                        .background(SurfaceLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = NavyPrimary)
                }
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_12)))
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
                        ?: stringResource(R.string.card_material_direct_text)
                    val subtitle = if (!material.jenisFile.isNullOrBlank()) {
                        stringResource(
                            R.string.card_material_subtitle_format,
                            namaFile,
                            material.jenisFile.uppercase()
                        )
                    } else {
                        namaFile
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
                    Icon(Icons.Default.Edit, contentDescription = labelEdit, tint = MediumBlueSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = labelDelete, tint = ErrorRed)
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_10)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProcessingStatusBadge(status = material.statusPemrosesan.name)
                if (!material.catatanPemrosesan.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_8)))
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
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius_16)),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(dimensionResource(R.dimen.card_border_thin), BorderLightBlue),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation_2)
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_16))) {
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
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_12)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.card_progress_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondaryGray
                )
                Text(
                    text = stringResource(
                        R.string.card_percent_format,
                        progressPercentage.toInt()
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_6)))
            LinearProgressIndicator(
                progress = { (progressPercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.card_progress_height_8))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.card_radius_6))),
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
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_radius_16)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLightBlue),
        border = BorderStroke(dimensionResource(R.dimen.card_border_thin), BorderLightBlue),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation_1)
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_16))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.card_icon_box_36))
                        .clip(CircleShape)
                        .background(SurfaceTintBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(dimensionResource(R.dimen.card_icon_20))
                    )
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_10)))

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
                                text = stringResource(
                                    R.string.card_recommendation_difficulty,
                                    difficulty.replaceFirstChar { it.uppercase() }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MediumBlueSecondary
                            )
                        }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_8)))

            Text(
                text = recommendation.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )

            // Simpan hasil getter ke variabel lokal agar smart cast aman.
            val reason = recommendation.reason

            if (!reason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_6)))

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
    val radius16 = dimensionResource(R.dimen.card_radius_16)
    val radius4 = dimensionResource(R.dimen.card_radius_4)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.card_padding_4)),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(
                max = dimensionResource(R.dimen.card_chat_max_width)
            ),
            shape = RoundedCornerShape(
                topStart = radius16,
                topEnd = radius16,
                bottomStart = if (isUser) radius16 else radius4,
                bottomEnd = if (isUser) radius4 else radius16
            ),
            color = if (isUser) NavyPrimary else PureWhite,
            border = if (isUser) null else BorderStroke(
                dimensionResource(R.dimen.card_border_thin),
                BorderLightBlue
            ),
            tonalElevation = dimensionResource(R.dimen.card_elevation_1)
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_12))) {
                if (!isUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MediumBlueSecondary,
                            modifier = Modifier.size(dimensionResource(R.dimen.card_icon_14))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_spacing_4)))
                        Text(
                            text = stringResource(R.string.card_chat_ai_name),
                            style = MaterialTheme.typography.labelSmall,
                            color = MediumBlueSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_4)))
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) PureWhite else TextDarkNavy
                )
                if (!isUser && message.foundInMaterial == false) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.card_spacing_6)))
                    Text(
                        text = stringResource(R.string.card_chat_not_found_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedGray
                    )
                }
            }
        }
    }
}