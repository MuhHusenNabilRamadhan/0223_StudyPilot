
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
        // Ornamen latar belakang
        Box(
            modifier = Modifier
                .size(230.dp)
                .offset(x = 110.dp, y = (-75).dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(BlueSecondaryContainer.copy(alpha = 0.22f))
        )

        Box(
            modifier = Modifier
                .size(190.dp)
                .offset(x = (-100).dp, y = 70.dp)
                .align(Alignment.BottomStart)
                .clip(CircleShape)
                .background(AccentYellow.copy(alpha = 0.10f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Logo StudyPilot
            Box(
                modifier = Modifier
                    .size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            BlueSecondaryContainer.copy(alpha = 0.35f)
                        )
                )

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(26.dp)
                        )
                        .clip(RoundedCornerShape(26.dp))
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
                        .size(30.dp)
                        .align(Alignment.BottomEnd)
                        .shadow(4.dp, CircleShape)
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

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "StudyPilot",
                color = NavyPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Label aplikasi
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(BlueSecondaryContainer.copy(alpha = 0.55f))
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "Asisten Belajar Cerdas Mahasiswa",
                    color = NavyPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Temukan cara belajar yang lebih terarah\nbersama StudyPilot.",
                color = TextSecondaryGray,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isLoading) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotation),
                        color = MediumBlueSecondary,
                        trackColor = BlueSecondaryContainer,
                        strokeWidth = 4.dp
                    )

                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(AccentYellow)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Menyiapkan ruang belajarmu...",
                    color = TextSecondaryGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Informasi versi
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(PureWhite.copy(alpha = 0.85f))
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "v0.3.0  •  Edisi Mahasiswa",
                    color = TextMutedGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
