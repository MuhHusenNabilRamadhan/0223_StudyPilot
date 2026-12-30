package com.example.studypilot.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.studypilot.R
import com.example.studypilot.ui.theme.ErrorRed
import com.example.studypilot.ui.theme.ErrorSurface
import com.example.studypilot.ui.theme.MediumBlueSecondary
import com.example.studypilot.ui.theme.NavyPrimary
import com.example.studypilot.ui.theme.PureWhite
import com.example.studypilot.ui.theme.SuccessGreen
import com.example.studypilot.ui.theme.SuccessSurface
import com.example.studypilot.ui.theme.SurfaceLightBlue
import com.example.studypilot.ui.theme.TextDarkNavy
import com.example.studypilot.ui.theme.TextSecondaryGray
import com.example.studypilot.ui.theme.WarningOrange
import com.example.studypilot.ui.theme.WarningSurface

@Composable
fun LoadingIndicator(
    message: String = stringResource(R.string.status_loading_default),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.status_padding_24)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = NavyPrimary,
                strokeWidth = dimensionResource(R.dimen.status_loading_stroke_3)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_14)))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.status_padding_28)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.status_icon_box_64))
                .clip(CircleShape)
                .background(SurfaceLightBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MediumBlueSecondary,
                modifier = Modifier.size(dimensionResource(R.dimen.status_icon_32))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_14)))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkNavy,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_6)))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryGray,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_18)))
            PrimaryButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.width(dimensionResource(R.dimen.status_button_width_72))
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    retryLabel: String = stringResource(R.string.button_retry)
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.status_padding_28)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.status_icon_box_64))
                .clip(CircleShape)
                .background(ErrorSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(dimensionResource(R.dimen.status_icon_32))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_14)))
        Text(
            text = stringResource(R.string.status_error_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkNavy,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_6)))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryGray,
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.status_spacing_18)))
            PrimaryButton(
                text = retryLabel,
                onClick = onRetry,
                leadingIcon = Icons.Default.Refresh,
                modifier = Modifier.width(dimensionResource(R.dimen.status_button_width_72))
            )
        }
    }
}

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.button_delete),
    dismissText: String = stringResource(R.string.button_cancel),
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(dimensionResource(R.dimen.status_radius_18)),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextDarkNavy
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )
        },
        confirmButton = {
            IconButton(onClick = onConfirm) {
                Icon(
                    imageVector = resolveActionIcon(confirmText),
                    contentDescription = confirmText,
                    tint = if (isDestructive) ErrorRed else NavyPrimary
                )
            }
        },
        dismissButton = {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = dismissText,
                    tint = TextSecondaryGray
                )
            }
        }
    )
}

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.status_radius_8)),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.status_padding_8),
                vertical = dimensionResource(R.dimen.status_padding_4)
            )
        )
    }
}

@Composable
fun ProcessingStatusBadge(status: String) {
    val (label, bg, fg) = when (status.lowercase()) {
        "selesai" -> Triple(
            stringResource(R.string.status_processing_done),
            SuccessSurface,
            SuccessGreen
        )
        "diproses" -> Triple(
            stringResource(R.string.status_processing_in_progress),
            WarningSurface,
            WarningOrange
        )
        "gagal" -> Triple(
            stringResource(R.string.status_processing_failed),
            ErrorSurface,
            ErrorRed
        )
        else -> Triple(
            stringResource(R.string.status_processing_pending),
            SurfaceLightBlue,
            MediumBlueSecondary
        )
    }
    StatusBadge(text = label, containerColor = bg, contentColor = fg)
}

@Composable
fun MasteryBadge(category: String) {
    val (bg, fg) = when {
        category.equals("Menguasai", ignoreCase = true) -> SuccessSurface to SuccessGreen
        category.equals("Cukup Memahami", ignoreCase = true) -> WarningSurface to WarningOrange
        else -> ErrorSurface to ErrorRed
    }
    StatusBadge(text = category, containerColor = bg, contentColor = fg)
}