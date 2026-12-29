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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            judul = "Materi Terstruktur",
            deskripsi = "Mata kuliah dan topik tersusun rapi dalam satu ruang belajar."
        ),
        FiturOnboarding(
            nomor = "02",
            ikon = "✦",
            judul = "AI Kontekstual & Aturan",
            deskripsi = "Dapatkan bantuan belajar melalui AI sesuai konteks materi."
        ),
        FiturOnboarding(
            nomor = "03",
            ikon = "✓",
            judul = "Latihan & Kuis Adaptif",
            deskripsi = "Uji pemahaman dan temukan topik yang perlu dipelajari kembali."
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Identitas StudyPilot
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(
                    color = PureWhite,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🦉",
                fontSize = 49.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            color = SurfaceLightBlue,
            shape = RoundedCornerShape(50.dp)
        ) {
            Text(
                text = "EDUKASI TINGGI DIGITAL",
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                ),
                color = MediumBlueSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "StudyPilot",
            color = NavyPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Pendamping belajar cerdas dengan pendekatan pembelajaran adaptif dan bantuan AI kontekstual untuk mahasiswa.",
            color = TextSecondaryGray,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Kartu manfaat StudyPilot
        daftarFitur.forEach { fitur ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PureWhite
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = SurfaceLightBlue,
                                shape = RoundedCornerShape(13.dp)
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

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = fitur.judul,
                            color = NavyPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = fitur.deskripsi,
                            color = TextSecondaryGray,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "✓",
                        color = SuccessGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tombol mulai belajar (icon-only)
        Button(
            onClick = {
                viewModel.selesaikanOnboarding(onSelesai)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .semantics { contentDescription = "Mulai Belajar" },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavyPrimary
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Mulai Belajar",
                tint = PureWhite
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Akses untuk pengguna yang sudah memiliki akun (icon-only button)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Sudah punya akun?",
                color = TextSecondaryGray,
                fontSize = 13.sp
            )

            FilledTonalIconButton(
                onClick = {
                    viewModel.selesaikanOnboarding(onSelesai)
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = "Masuk",
                    tint = MediumBlueSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}