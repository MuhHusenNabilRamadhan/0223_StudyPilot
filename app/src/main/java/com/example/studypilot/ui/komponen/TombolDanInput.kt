package com.example.studypilot.ui.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import com.example.studypilot.R
import com.example.studypilot.ui.theme.BorderLightBlue
import com.example.studypilot.ui.theme.ErrorRed
import com.example.studypilot.ui.theme.MediumBlueSecondary
import com.example.studypilot.ui.theme.NavyPrimary
import com.example.studypilot.ui.theme.PureWhite
import com.example.studypilot.ui.theme.SurfaceLightBlue
import com.example.studypilot.ui.theme.TextDarkNavy
import com.example.studypilot.ui.theme.TextMutedGray
import com.example.studypilot.ui.theme.TextSecondaryGray

fun resolveActionIcon(label: String): ImageVector {
    val lower = label.lowercase()
    val words = lower
        .split(Regex("[^a-z0-9]+"))
        .filter { it.isNotBlank() }
        .toSet()

    return when {
        "keluar" in words || "logout" in words -> Icons.AutoMirrored.Filled.Logout
        "hapus" in words || "delete" in words -> Icons.Default.Delete
        "ubah" in words || "edit" in words -> Icons.Default.Edit
        "simpan" in words || "save" in words -> Icons.Default.Save
        "tambah" in words || "buat" in words || "add" in words || "create" in words -> Icons.Default.Add
        "masuk" in words || "login" in words -> Icons.AutoMirrored.Filled.Login
        "daftar" in words || "register" in words -> Icons.Default.PersonAdd
        "kembali" in words || "back" in words -> Icons.AutoMirrored.Filled.ArrowBack
        "ulang" in words || "refresh" in words || "retry" in words ||
                "ulangi" in words || lower.contains("coba lagi") -> Icons.Default.Refresh
        "kirim" in words || "send" in words || "submit" in words -> Icons.AutoMirrored.Filled.Send
        "unggah" in words || "upload" in words || "pilih" in words -> Icons.Default.UploadFile
        "cari" in words || "search" in words -> Icons.Default.Search
        "tanya" in words || "ai" in words || "chat" in words -> Icons.Default.AutoAwesome
        "batal" in words || "tutup" in words || "cancel" in words || "close" in words -> Icons.Default.Close
        "proses" in words || "process" in words -> Icons.Default.PlayArrow
        "mulai" in words || "lanjut" in words || "buka" in words ||
                "start" in words || "next" in words -> Icons.AutoMirrored.Filled.ArrowForward
        "ya" in words || "selesai" in words || "ok" in words ||
                "konfirmasi" in words || "done" in words -> Icons.Default.Check
        else -> Icons.Default.Check
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val resolvedIcon = leadingIcon ?: resolveActionIcon(text)

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.button_primary_height))
            .semantics { contentDescription = text },
        shape = RoundedCornerShape(dimensionResource(R.dimen.button_radius_14)),
        colors = ButtonDefaults.buttonColors(
            containerColor = NavyPrimary,
            contentColor = PureWhite,
            disabledContainerColor = BorderLightBlue,
            disabledContentColor = TextSecondaryGray
        ),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.button_padding_horizontal_12),
            vertical = dimensionResource(R.dimen.button_padding_vertical_12)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.button_loading_size_20)),
                color = PureWhite,
                strokeWidth = dimensionResource(R.dimen.button_loading_stroke_2)
            )
        } else {
            Icon(
                imageVector = resolvedIcon,
                contentDescription = text,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_22))
            )
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val resolvedIcon = leadingIcon ?: resolveActionIcon(text)

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.button_secondary_height))
            .semantics { contentDescription = text },
        shape = RoundedCornerShape(dimensionResource(R.dimen.button_radius_14)),
        border = BorderStroke(
            dimensionResource(R.dimen.button_border_thin),
            if (enabled) MediumBlueSecondary else BorderLightBlue
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = NavyPrimary,
            disabledContentColor = TextMutedGray
        ),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.button_padding_horizontal_12),
            vertical = dimensionResource(R.dimen.button_padding_vertical_10)
        )
    ) {
        Icon(
            imageVector = resolvedIcon,
            contentDescription = text,
            modifier = Modifier.size(dimensionResource(R.dimen.button_icon_20))
        )
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 5,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, color = TextMutedGray) }
        } else null,
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (isError) ErrorRed else MediumBlueSecondary
                )
            }
        },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) {
                            stringResource(R.string.field_hide_password)
                        } else {
                            stringResource(R.string.field_show_password)
                        },
                        tint = TextSecondaryGray
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        isError = isError,
        supportingText = if (!errorMessage.isNullOrBlank()) {
            { Text(text = errorMessage, color = ErrorRed) }
        } else null,
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onSearch = { onImeAction?.invoke() },
            onSend = { onImeAction?.invoke() }
        ),
        shape = RoundedCornerShape(dimensionResource(R.dimen.field_radius_14)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NavyPrimary,
            unfocusedBorderColor = BorderLightBlue,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedLabelColor = NavyPrimary,
            unfocusedLabelColor = TextSecondaryGray,
            cursorColor = NavyPrimary
        )
    )
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = TextMutedGray) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.search_label),
                tint = MediumBlueSecondary
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.search_clear),
                        tint = TextSecondaryGray
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
        shape = RoundedCornerShape(dimensionResource(R.dimen.search_bar_radius_16)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MediumBlueSecondary,
            unfocusedBorderColor = BorderLightBlue,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = SurfaceLightBlue
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPilotTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextDarkNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = NavyPrimary
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PureWhite,
            titleContentColor = TextDarkNavy
        )
    )
}