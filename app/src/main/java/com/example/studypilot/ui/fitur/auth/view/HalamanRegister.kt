package com.example.studypilot.ui.fitur.auth.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.auth.viewmodel.RegisterViewModel
import com.example.studypilot.ui.theme.*

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var passwordVisible by remember { mutableStateOf(false) }
    var konfirmasiVisible by remember { mutableStateOf(false) }

    val registerButtonLabel = stringResource(R.string.register_button)
    val loginLinkLabel = stringResource(R.string.register_login_link)
    val backLabel = stringResource(R.string.action_back)

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            viewModel.tandaiBerhasilDipakai()
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.register_screen_horizontal),
                vertical = dimensionResource(R.dimen.register_screen_vertical)
            )
    ) {
        // Navigasi atas (icon-only)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = onBack,
                enabled = !state.memuat,
                modifier = Modifier.size(
                    dimensionResource(R.dimen.register_back_size)
                ),
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.register_back_radius)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backLabel,
                    tint = NavyPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(
                    dimensionResource(R.dimen.register_badge_radius)
                ),
                color = BlueSecondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.register_badge_horizontal),
                        vertical = dimensionResource(R.dimen.register_badge_vertical)
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.register_badge_spacing)
                    )
                ) {
                    Text(
                        text = "✓",
                        color = MediumBlueSecondary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.register_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.register_header_spacing)
            )
        )

        // Header
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineMedium,
            color = NavyPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.register_subtitle_spacing)
            )
        )

        Text(
            text = stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryGray
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.register_info_spacing)
            )
        )

        // Kartu informasi
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.register_info_radius)
            ),
            color = SurfaceLightBlue
        ) {
            Row(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.register_info_padding)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.register_info_spacing)
                )
            ) {
                Surface(
                    modifier = Modifier.size(
                        dimensionResource(R.dimen.register_info_icon_size)
                    ),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_info_icon_radius)
                    ),
                    color = BlueSecondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🎓",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.register_info_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.height(
                            dimensionResource(R.dimen.register_info_text_spacing)
                        )
                    )

                    Text(
                        text = stringResource(R.string.register_info_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryGray
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.register_form_spacing)
            )
        )

        // Form registrasi
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.register_card_radius)
            ),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = dimensionResource(R.dimen.register_card_elevation)
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.register_card_padding)
                ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.register_field_spacing)
                )
            ) {
                Text(
                    text = stringResource(R.string.register_form_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.register_form_title_spacing)
                    )
                )

                // Nama lengkap
                OutlinedTextField(
                    value = state.nama,
                    onValueChange = viewModel::ubahNama,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.register_name))
                    },
                    placeholder = {
                        Text(stringResource(R.string.register_name_hint))
                    },
                    isError = state.galatNama != null,
                    supportingText = {
                        state.galatNama?.let {
                            Text(it)
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_input_radius)
                    )
                )

                // Program studi
                OutlinedTextField(
                    value = state.programStudi,
                    onValueChange = viewModel::ubahProgramStudi,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.register_program))
                    },
                    placeholder = {
                        Text(stringResource(R.string.register_program_hint))
                    },
                    isError = state.galatProgramStudi != null,
                    supportingText = {
                        state.galatProgramStudi?.let {
                            Text(it)
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_input_radius)
                    )
                )

                // Email
                OutlinedTextField(
                    value = state.email,
                    onValueChange = viewModel::ubahEmail,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.register_email))
                    },
                    placeholder = {
                        Text(stringResource(R.string.register_email_hint))
                    },
                    isError = state.galatEmail != null,
                    supportingText = {
                        if (state.galatEmail != null) {
                            Text(state.galatEmail!!)
                        } else {
                            Text(stringResource(R.string.register_email_helper))
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_input_radius)
                    )
                )

                // Kata sandi
                OutlinedTextField(
                    value = state.password,
                    onValueChange = viewModel::ubahPassword,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.register_password))
                    },
                    placeholder = {
                        Text(stringResource(R.string.register_password_hint))
                    },
                    isError = state.galatPassword != null,
                    supportingText = {
                        state.galatPassword?.let {
                            Text(it)
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            },
                            enabled = !state.memuat
                        ) {
                            IkonMataPassword(
                                terlihat = passwordVisible
                            )
                        }
                    },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_input_radius)
                    )
                )

                // Konfirmasi kata sandi
                OutlinedTextField(
                    value = state.konfirmasiPassword,
                    onValueChange = viewModel::ubahKonfirmasiPassword,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.register_confirm_password))
                    },
                    placeholder = {
                        Text(stringResource(R.string.register_confirm_password_hint))
                    },
                    isError = state.galatKonfirmasiPassword != null,
                    supportingText = {
                        state.galatKonfirmasiPassword?.let {
                            Text(it)
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    visualTransformation = if (konfirmasiVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                konfirmasiVisible = !konfirmasiVisible
                            },
                            enabled = !state.memuat
                        ) {
                            IkonMataPassword(
                                terlihat = konfirmasiVisible
                            )
                        }
                    },
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_input_radius)
                    )
                )

                // Pesan dari ViewModel / API
                state.pesanGalat?.let { pesan ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ErrorSurface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.register_message_radius)
                        )
                    ) {
                        Text(
                            text = pesan,
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.register_message_padding)
                            ),
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                state.pesanBerhasil?.let { pesan ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SuccessSurface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.register_message_radius)
                        )
                    ) {
                        Text(
                            text = pesan,
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.register_message_padding)
                            ),
                            color = SuccessGreen,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.register_button_spacing)
                    )
                )

                // Tombol daftar (icon-only)
                Button(
                    onClick = viewModel::daftar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            dimensionResource(R.dimen.register_button_height)
                        )
                        .semantics { contentDescription = registerButtonLabel },
                    enabled = !state.memuat,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.register_button_radius)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = PureWhite
                    )
                ) {
                    if (state.memuat) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.register_loading_size)
                            ),
                            strokeWidth = dimensionResource(
                                R.dimen.register_loading_stroke
                            ),
                            color = PureWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = registerButtonLabel,
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.register_footer_spacing)
            )
        )

        // Navigasi ke login (icon-only button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = dimensionResource(R.dimen.register_bottom_spacing)
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.register_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )

            Spacer(
                modifier = Modifier.width(
                    dimensionResource(R.dimen.auth_footer_link_spacing)
                )
            )

            FilledTonalIconButton(
                onClick = onNavigateToLogin,
                enabled = !state.memuat
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = loginLinkLabel,
                    tint = MediumBlueSecondary
                )
            }
        }
    }
}

/**
 * Ikon mata untuk menampilkan atau menyembunyikan password.
 * Tidak membutuhkan dependency material-icons-extended.
 */
@Composable
private fun IkonMataPassword(
    terlihat: Boolean
) {
    val warna = LocalContentColor.current

    Canvas(
        modifier = Modifier.size(
            dimensionResource(R.dimen.auth_eye_icon_size)
        )
    ) {
        val lebar = size.width
        val tinggi = size.height

        val mata = Path().apply {
            moveTo(lebar * 0.08f, tinggi * 0.5f)
            quadraticTo(
                lebar * 0.5f,
                tinggi * 0.05f,
                lebar * 0.92f,
                tinggi * 0.5f
            )
            quadraticTo(
                lebar * 0.5f,
                tinggi * 0.95f,
                lebar * 0.08f,
                tinggi * 0.5f
            )
            close()
        }

        drawPath(
            path = mata,
            color = warna,
            style = Stroke(width = 1.8.dp.toPx())
        )

        drawCircle(
            color = warna,
            radius = 2.8.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(
                lebar / 2,
                tinggi / 2
            )
        )

        if (!terlihat) {
            drawLine(
                color = warna,
                start = androidx.compose.ui.geometry.Offset(
                    lebar * 0.15f,
                    tinggi * 0.85f
                ),
                end = androidx.compose.ui.geometry.Offset(
                    lebar * 0.85f,
                    tinggi * 0.15f
                ),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}