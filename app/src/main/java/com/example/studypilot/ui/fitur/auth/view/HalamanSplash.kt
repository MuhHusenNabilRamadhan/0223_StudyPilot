package com.example.studypilot.ui.fitur.auth.view

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studypilot.R
import com.example.studypilot.ui.fitur.auth.viewmodel.SplashDestination
import com.example.studypilot.ui.fitur.auth.viewmodel.SplashViewModel
import com.example.studypilot.ui.theme.*

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToOnboarding: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {}
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val isLoading = destination is SplashDestination.Loading

    LaunchedEffect(destination) {
        when (destination) {
            SplashDestination.Loading -> Unit
            SplashDestination.Onboarding -> onNavigateToOnboarding()
            SplashDestination.Login -> onNavigateToLogin()
            SplashDestination.Dashboard -> onNavigateToDashboard()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "loadingRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AppBackground,
                        SurfaceLightBlue,
                        AppBackground
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.splash_ornament_top))
                .offset(
                    x = dimensionResource(R.dimen.splash_ornament_top_x),
                    y = dimensionResource(R.dimen.splash_ornament_top_y)
                )
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(BlueSecondaryContainer.copy(alpha = 0.22f))
        )

        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.splash_ornament_bottom))
                .offset(
                    x = dimensionResource(R.dimen.splash_ornament_bottom_x),
                    y = dimensionResource(R.dimen.splash_ornament_bottom_y)
                )
                .align(Alignment.BottomStart)
                .clip(CircleShape)
                .background(AccentYellow.copy(alpha = 0.10f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = dimensionResource(R.dimen.splash_screen_horizontal),
                    vertical = dimensionResource(R.dimen.splash_screen_vertical)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.size(dimensionResource(R.dimen.splash_logo_outer)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.splash_logo_outer))
                        .clip(CircleShape)
                        .background(BlueSecondaryContainer.copy(alpha = 0.35f))
                )

                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.splash_logo_inner))
                        .shadow(
                            elevation = dimensionResource(R.dimen.splash_logo_elevation),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.splash_logo_radius))
                        )
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.splash_logo_radius)))
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🦉",
                        fontSize = 46.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.splash_sparkle_size))
                        .align(Alignment.BottomEnd)
                        .shadow(dimensionResource(R.dimen.splash_sparkle_elevation), CircleShape)
                        .clip(CircleShape)
                        .background(AccentYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✦",
                        color = NavyPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.splash_spacing_28)))

            Text(
                text = stringResource(R.string.app_name),
                color = NavyPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.splash_spacing_12)))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.splash_pill_radius)))
                    .background(BlueSecondaryContainer.copy(alpha = 0.55f))
                    .padding(
                        horizontal = dimensionResource(R.dimen.splash_pill_horizontal),
                        vertical = dimensionResource(R.dimen.splash_pill_vertical)
                    )
            ) {
                Text(
                    text = stringResource(R.string.splash_badge),
                    color = NavyPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.splash_spacing_18)))

            Text(
                text = stringResource(R.string.splash_tagline),
                color = TextSecondaryGray,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isLoading) {
                Box(
                    modifier = Modifier.size(dimensionResource(R.dimen.splash_loader_size)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotation),
                        color = MediumBlueSecondary,
                        trackColor = BlueSecondaryContainer,
                        strokeWidth = dimensionResource(R.dimen.splash_loader_stroke)
                    )

                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.splash_loader_dot))
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(AccentYellow)
                    )
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.splash_spacing_16)))

                Text(
                    text = stringResource(R.string.splash_loading),
                    color = TextSecondaryGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.splash_spacing_30)))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.splash_pill_radius)))
                    .background(PureWhite.copy(alpha = 0.85f))
                    .padding(
                        horizontal = dimensionResource(R.dimen.splash_pill_horizontal),
                        vertical = dimensionResource(R.dimen.splash_pill_vertical)
                    )
            ) {
                Text(
                    text = stringResource(R.string.splash_version),
                    color = TextMutedGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}