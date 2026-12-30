package com.example.studypilot.ui.fitur.profil.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.profil.viewmodel.ProfilViewModel
import com.example.studypilot.ui.komponen.HeaderStudyPilot

@Composable
fun ProfilScreen(
    viewModel: ProfilViewModel,
    onBack: () -> Unit = {},
    onLogoutSuccess: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sedangProses = state.menyimpan || state.logout
    val saveLabel = stringResource(R.string.profil_save_changes)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderStudyPilot(
            judul = stringResource(R.string.profil_title),
            subjudul = stringResource(R.string.profil_subtitle),
            onBack = onBack,
            backEnabled = !sedangProses
        )

        if (state.memuat) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.profil_spacing_14)
                    )
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.profil_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.profil_screen_horizontal),
                        vertical = dimensionResource(R.dimen.profil_screen_vertical)
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.profil_section_spacing)
                )
            ) {
                // Kartu identitas pengguna
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.profil_radius_24)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            dimensionResource(R.dimen.profil_card_padding_20)
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.profil_spacing_16)
                        )
                    ) {
                        val inisial = state.nama
                            .trim()
                            .takeIf { it.isNotEmpty() }
                            ?.first()
                            ?.uppercase()
                            ?: stringResource(R.string.dashboard_logo_initial)

                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.profil_avatar_size))
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = inisial,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.profil_spacing_5)
                            )
                        ) {
                            Text(
                                text = state.nama.ifBlank {
                                    stringResource(R.string.profil_name_fallback)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )

                            if (state.programStudi.isNotBlank()) {
                                Text(
                                    text = state.programStudi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }

                            if (state.email.isNotBlank()) {
                                Text(
                                    text = state.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                // Informasi dan formulir profil
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.profil_spacing_7)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.profil_settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = stringResource(R.string.profil_settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.profil_radius_22)
                    ),
                    border = BorderStroke(
                        dimensionResource(R.dimen.profil_border_thin),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(
                            dimensionResource(R.dimen.profil_card_padding_18)
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.profil_spacing_16)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.profil_personal_data_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = state.nama,
                            onValueChange = viewModel::ubahNama,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.profil_name_label)) },
                            placeholder = { Text(stringResource(R.string.profil_name_placeholder)) },
                            singleLine = true,
                            enabled = !sedangProses,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.profil_radius_14)
                            )
                        )

                        OutlinedTextField(
                            value = state.programStudi,
                            onValueChange = viewModel::ubahProgramStudi,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.profil_study_program_label)) },
                            placeholder = {
                                Text(stringResource(R.string.profil_study_program_placeholder))
                            },
                            singleLine = true,
                            enabled = !sedangProses,
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.profil_radius_14)
                            )
                        )

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = viewModel::ubahEmail,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.profil_email_label)) },
                            placeholder = { Text(stringResource(R.string.profil_email_placeholder)) },
                            singleLine = true,
                            enabled = !sedangProses,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email
                            ),
                            shape = RoundedCornerShape(
                                dimensionResource(R.dimen.profil_radius_14)
                            )
                        )
                    }
                }

                // Pesan dari ViewModel
                state.pesan?.let { pesan ->
                    val adalahSukses = pesan.contains(
                        "berhasil",
                        ignoreCase = true
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (adalahSukses) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(
                            dimensionResource(R.dimen.profil_radius_14)
                        )
                    ) {
                        Text(
                            text = pesan,
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.profil_card_padding_14)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (adalahSukses) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                    }
                }

                // Tombol simpan / perbarui profil (icon-only)
                Button(
                    onClick = viewModel::simpanProfil,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.profil_button_height))
                        .semantics { contentDescription = saveLabel },
                    enabled = !sedangProses,
                    shape = RoundedCornerShape(
                        dimensionResource(R.dimen.profil_radius_16)
                    )
                ) {
                    if (state.menyimpan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(
                                dimensionResource(R.dimen.profil_loading_size)
                            ),
                            strokeWidth = dimensionResource(R.dimen.profil_loading_stroke),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = saveLabel
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.profil_spacing_8)
                    )
                )
            }
        }
    }
}