package com.example.studypilot.ui.fitur.auth.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.auth.viewmodel.OnboardingViewModel
import com.example.studypilot.ui.theme.*

private data class FiturOnboarding(
    val nomor: String,
    val ikon: String,
    val judul: String,
    val deskripsi: String
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onSelesai: () -> Unit = {}
) {
    val daftarFitur = listOf(
        FiturOnboarding(
            nomor = "01",
            ikon = "▦",
            judul = stringResource(R.string.onboarding_feature_1_title),
            deskripsi = stringResource(R.string.onboarding_feature_1_desc)
        ),
        FiturOnboarding(
            nomor = "02",
            ikon = "✦",
            judul = stringResource(R.string.onboarding_feature_2_title),
            deskripsi = stringResource(R.string.onboarding_feature_2_desc)
        ),
        FiturOnboarding(
            nomor = "03",
            ikon = "✓",
            judul = stringResource(R.string.onboarding_feature_3_title),
            deskripsi = stringResource(R.string.onboarding_feature_3_desc)
        )
    )
    val ctaLabel = stringResource(R.string.onboarding_cta)
    val loginLabel = stringResource(R.string.onboarding_login)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.onboarding_screen_horizontal),
                vertical = dimensionResource(R.dimen.onboarding_screen_vertical)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_top_spacing)))

        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.onboarding_logo_size))
                .background(color = PureWhite, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🦉",
                fontSize = dimensionResource(R.dimen.onboarding_logo_emoji_size).value.sp
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_20)))

        Surface(
            color = SurfaceLightBlue,
            shape = RoundedCornerShape(dimensionResource(R.dimen.onboarding_badge_radius))
        ) {
            Text(
                text = stringResource(R.string.onboarding_badge),
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.onboarding_badge_horizontal),
                    vertical = dimensionResource(R.dimen.onboarding_badge_vertical)
                ),
                color = MediumBlueSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_12)))

        Text(
            text = stringResource(R.string.app_name),
            color = NavyPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_10)))

        Text(
            text = stringResource(R.string.onboarding_subtitle),
            color = TextSecondaryGray,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_28)))

        daftarFitur.forEach { fitur ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.onboarding_spacing_12)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.onboarding_card_radius)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = dimensionResource(R.dimen.onboarding_card_elevation)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.onboarding_card_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.onboarding_icon_box_size))
                            .background(
                                color = SurfaceLightBlue,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.onboarding_icon_box_radius))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = fitur.ikon,
                            color = MediumBlueSecondary,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.onboarding_spacing_14)))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fitur.judul,
                            color = NavyPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_4)))

                        Text(
                            text = fitur.deskripsi,
                            color = TextSecondaryGray,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.onboarding_spacing_8)))

                    Text(
                        text = "✓",
                        color = SuccessGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_8)))

        Button(
            onClick = { viewModel.selesaikanOnboarding(onSelesai) },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.onboarding_button_height))
                .semantics { contentDescription = ctaLabel },
            shape = RoundedCornerShape(dimensionResource(R.dimen.onboarding_button_radius)),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = ctaLabel,
                tint = PureWhite
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_14)))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.onboarding_spacing_8))
        ) {
            Text(
                text = stringResource(R.string.onboarding_have_account),
                color = TextSecondaryGray,
                fontSize = 13.sp
            )

            FilledTonalIconButton(
                onClick = { viewModel.selesaikanOnboarding(onSelesai) }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = loginLabel,
                    tint = MediumBlueSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.onboarding_spacing_12)))
    }
}