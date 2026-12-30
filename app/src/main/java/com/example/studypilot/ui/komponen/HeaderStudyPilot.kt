package com.example.studypilot.ui.komponen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.studypilot.R

@Composable
fun HeaderStudyPilot(
    judul: String,
    modifier: Modifier = Modifier,
    subjudul: String? = null,
    eyebrow: String = stringResource(R.string.detail_materi_eyebrow),
    onBack: (() -> Unit)? = null,
    backEnabled: Boolean = true,
    backContentDescription: String = stringResource(R.string.action_back),
    leading: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = dimensionResource(R.dimen.header_elevation_2)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.header_padding_horizontal),
                        vertical = dimensionResource(R.dimen.header_padding_vertical)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    onBack != null -> {
                        FilledTonalIconButton(
                            onClick = onBack,
                            enabled = backEnabled,
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.header_back_size)
                            ),
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.header_back_radius)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = backContentDescription,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(
                            modifier = Modifier.width(
                                dimensionResource(R.dimen.header_spacing_12)
                            )
                        )
                    }

                    leading != null -> {
                        leading()
                        Spacer(
                            modifier = Modifier.width(
                                dimensionResource(R.dimen.header_spacing_12)
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = dimensionResource(R.dimen.header_padding_end_6)),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.header_spacing_1)
                    )
                ) {
                    if (eyebrow.isNotBlank()) {
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = dimensionResource(
                                R.dimen.header_eyebrow_letter_spacing
                            ).value.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = judul,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!subjudul.isNullOrBlank()) {
                        Text(
                            text = subjudul,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.header_spacing_4)
                    ),
                    content = actions
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        }
    }
}