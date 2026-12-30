package com.example.studypilot.ui.fitur.auth.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.auth.viewmodel.LoginViewModel
import com.example.studypilot.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    val loginButtonLabel = stringResource(R.string.login_button)
    val registerLinkLabel = stringResource(R.string.login_register_link)

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            viewModel.tandaiBerhasilDipakai()
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.login_screen_horizontal),
                vertical = dimensionResource(R.dimen.login_screen_vertical)
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_top_spacing)
            )
        )

        // Brand StudyPilot
        Surface(
            color = SurfaceLightBlue,
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.login_brand_radius)
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.login_brand_horizontal),
                    vertical = dimensionResource(R.dimen.login_brand_vertical)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.login_brand_spacing)
                )
            ) {
                Text(
                    text = "🦉",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_header_spacing)
            )
        )

        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_subtitle_spacing)
            )
        )

        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryGray,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_card_spacing)
            )
        )

        // Form Login
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                dimensionResource(R.dimen.login_card_radius)
            ),
            colors = CardDefaults.cardColors(
                containerColor = PureWhite
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = dimensionResource(R.dimen.login_card_elevation)
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.login_card_padding)
                ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.login_field_spacing)
                )
            ) {
                // Email
                Text(
                    text = stringResource(R.string.login_email),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDarkNavy
                )

                OutlinedTextField(
                    value = state.email,
                    onValueChange = viewModel::ubahEmail,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(stringResource(R.string.login_email_hint))
                    },
                    leadingIcon = {
                        Text(
                            text = "✉",
                            color = TextSecondaryGray
                        )
                    },
                    isError = state.galatEmail != null,
                    supportingText = {
                        state.galatEmail?.let {
                            Text(text = it)
                        }
                    },
                    singleLine = true,
                    enabled = !state.memuat,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.login_input_radius)
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MediumBlueSecondary,
                        unfocusedBorderColor = BorderLightBlue,
                        focusedContainerColor = SurfaceLightBlue,
                        unfocusedContainerColor = SurfaceLightBlue
                    )
                )

                // Password
                Text(
                    text = stringResource(R.string.login_password),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDarkNavy
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = viewModel::ubahPassword,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(stringResource(R.string.login_password_hint))
                    },
                    leadingIcon = {
                        Text(
                            text = "●",
                            color = TextSecondaryGray
                        )
                    },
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
                    isError = state.galatPassword != null,
                    supportingText = {
                        state.galatPassword?.let {
                            Text(text = it)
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
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.login_input_radius)
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MediumBlueSecondary,
                        unfocusedBorderColor = BorderLightBlue,
                        focusedContainerColor = SurfaceLightBlue,
                        unfocusedContainerColor = SurfaceLightBlue
                    )
                )

                // Pesan kesalahan
                state.pesanGalat?.let { pesan ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ErrorSurface,
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.login_error_radius)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.login_error_padding)
                            )
                        ) {
                            Text(
                                text = pesan,
                                color = ErrorRed,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (state.galatJaringan) {
                                Spacer(
                                    modifier = Modifier.height(
                                        dimensionResource(R.dimen.login_error_spacing)
                                    )
                                )

                                Text(
                                    text = stringResource(R.string.login_network_hint),
                                    color = ErrorRed,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.login_button_spacing)
                    )
                )

                // Tombol masuk (icon-only)
                Button(
                    onClick = viewModel::masuk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            dimensionResource(R.dimen.login_button_height)
                        )
                        .semantics { contentDescription = loginButtonLabel },
                    enabled = !state.memuat,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.login_button_radius)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimaryContainer
                    )
                ) {
                    if (state.memuat) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.login_loading_size)
                            ),
                            strokeWidth = dimensionResource(
                                R.dimen.login_loading_stroke
                            ),
                            color = PureWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Login,
                            contentDescription = loginButtonLabel,
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_footer_spacing)
            )
        )

        // Navigasi pendaftaran (icon-only button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.login_no_account),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )

            Spacer(
                modifier = Modifier.width(
                    dimensionResource(R.dimen.auth_footer_link_spacing)
                )
            )

            FilledTonalIconButton(
                onClick = onNavigateToRegister,
                enabled = !state.memuat
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = registerLinkLabel,
                    tint = MediumBlueSecondary
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.login_bottom_spacing)
            )
        )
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