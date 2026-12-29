package com.example.studypilot.ui.navigasi

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studypilot.di.AplikasiStudyPilot
import com.example.studypilot.di.PenyediaViewModel
import com.example.studypilot.ui.fitur.ai.view.ContextualAIScreen
import com.example.studypilot.ui.fitur.ai.view.RuleBasedAIScreen
import com.example.studypilot.ui.fitur.auth.view.LoginScreen
import com.example.studypilot.ui.fitur.auth.view.OnboardingScreen
import com.example.studypilot.ui.fitur.auth.view.RegisterScreen
import com.example.studypilot.ui.fitur.auth.view.SplashScreen
import com.example.studypilot.ui.fitur.dashboard.view.DashboardScreen
import com.example.studypilot.ui.fitur.latihan.view.HasilScreen
import com.example.studypilot.ui.fitur.latihan.view.MulaiScreen
import com.example.studypilot.ui.fitur.latihan.view.PracticeScreen
import com.example.studypilot.ui.fitur.latihan.view.QuizScreen
import com.example.studypilot.ui.fitur.materi.view.DetailMateriScreen
import com.example.studypilot.ui.fitur.materi.view.EditMateriScreen
import com.example.studypilot.ui.fitur.materi.view.EntryMateriScreen
import com.example.studypilot.ui.fitur.materi.view.FormMataKuliahScreen
import com.example.studypilot.ui.fitur.materi.view.FormTopikScreen
import com.example.studypilot.ui.fitur.materi.view.MateriScreen
import com.example.studypilot.ui.fitur.profil.view.ProfilScreen
import com.example.studypilot.ui.fitur.riwayat.view.RiwayatScreen
import com.example.studypilot.ui.navigasi.route.DestinasiContextualAI
import com.example.studypilot.ui.navigasi.route.DestinasiDashboard
import com.example.studypilot.ui.navigasi.route.DestinasiDetailMateri
import com.example.studypilot.ui.navigasi.route.DestinasiEditMateri
import com.example.studypilot.ui.navigasi.route.DestinasiEntryMateri
import com.example.studypilot.ui.navigasi.route.DestinasiFormMataKuliah
import com.example.studypilot.ui.navigasi.route.DestinasiFormTopik
import com.example.studypilot.ui.navigasi.route.DestinasiHasilLatihan
import com.example.studypilot.ui.navigasi.route.DestinasiLogin
import com.example.studypilot.ui.navigasi.route.DestinasiMateri
import com.example.studypilot.ui.navigasi.route.DestinasiMulaiLatihan
import com.example.studypilot.ui.navigasi.route.DestinasiOnboarding
import com.example.studypilot.ui.navigasi.route.DestinasiPractice
import com.example.studypilot.ui.navigasi.route.DestinasiProfil
import com.example.studypilot.ui.navigasi.route.DestinasiQuiz
import com.example.studypilot.ui.navigasi.route.DestinasiRegister
import com.example.studypilot.ui.navigasi.route.DestinasiRiwayat
import com.example.studypilot.ui.navigasi.route.DestinasiRuleBasedAI
import com.example.studypilot.ui.navigasi.route.DestinasiSplash
import kotlinx.coroutines.launch

private data class ItemNavbar(
    val label: String,
    val route: String,
    val icon: ImageVector
)

private val itemNavbar = listOf(
    ItemNavbar("Beranda", DestinasiDashboard.route, Icons.Outlined.Home),
    ItemNavbar("Materi", DestinasiMateri.route, Icons.AutoMirrored.Outlined.MenuBook),
    ItemNavbar("AI", DestinasiRuleBasedAI.route.substringBefore("?"), Icons.Outlined.SmartToy),
    ItemNavbar("Riwayat", DestinasiRiwayat.route, Icons.Outlined.History),
    ItemNavbar("Profil", DestinasiProfil.route, Icons.Outlined.Person)
)

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Gunakan instance singleton dari AplikasiStudyPilot agar SharedFlow 401 selalu sama.
    val container = remember(context) {
        (context.applicationContext as AplikasiStudyPilot).container
    }
    val sessionManager = container.sessionManager
    val repositoryAuth = container.repositoryAuth

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val arguments = navBackStackEntry?.arguments

    val routeDasar = currentRoute
        ?.substringBefore("?")
        ?.substringBefore("/")

    val currentRouteDasar by rememberUpdatedState(routeDasar)

    // Otomatis arahkan ke Login saat AuthInterceptor mendeteksi 401 (memutus siklus error).
    LaunchedEffect(sessionManager) {
        sessionManager.sessionExpiredEvents.collect {
            val sudahDiAuth = currentRouteDasar == DestinasiLogin.route ||
                    currentRouteDasar == DestinasiRegister.route ||
                    currentRouteDasar == DestinasiOnboarding.route ||
                    currentRouteDasar == DestinasiSplash.route

            if (!sudahDiAuth) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    // AI dari navbar adalah percakapan baru.
    // Percakapan AI yang dibuka dari Riwayat tampil tanpa navbar.
    val tampilkanNavbar = when (routeDasar) {
        DestinasiDashboard.route,
        DestinasiMateri.route,
        DestinasiRiwayat.route,
        DestinasiProfil.route -> true

        DestinasiRuleBasedAI.route.substringBefore("?") -> {
            (arguments?.getInt(DestinasiRuleBasedAI.ARG_PERCAKAPAN_ID) ?: -1) <= 0
        }

        else -> false
    }

    val navigasiKeTab: (String) -> Unit = { targetRoute ->
        if (routeDasar != targetRoute) {
            if (targetRoute == DestinasiDashboard.route) {
                val berhasilKembali = navController.popBackStack(
                    route = DestinasiDashboard.route,
                    inclusive = false,
                    saveState = true
                )
                if (!berhasilKembali) {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            } else {
                navController.navigate(targetRoute) {
                    launchSingleTop = true
                    restoreState = true
                    popUpTo(DestinasiDashboard.route) {
                        saveState = true
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (tampilkanNavbar) {
                NavigationBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier.height(64.dp)
                ) {
                    itemNavbar.forEach { item ->
                        NavigationBarItem(
                            selected = routeDasar == item.route,
                            onClick = { navigasiKeTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(item.label)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF3985D6),
                                selectedTextColor = Color(0xFF3985D6),
                                indicatorColor = Color(0xFF3985D6).copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = DestinasiSplash.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            // ==================== AUTH ====================

            composable(
                route = DestinasiSplash.route,
                enterTransition = { fadeIn(animationSpec = tween(350)) },
                exitTransition = { fadeOut(animationSpec = tween(350)) }
            ) {
                SplashScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onNavigateToOnboarding = {
                        navController.navigate(DestinasiOnboarding.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    },
                    onNavigateToDashboard = {
                        navController.navigate(DestinasiDashboard.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = DestinasiOnboarding.route,
                enterTransition = { fadeIn(animationSpec = tween(350)) },
                exitTransition = { fadeOut(animationSpec = tween(350)) }
            ) {
                OnboardingScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onSelesai = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiOnboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = DestinasiLogin.route,
                enterTransition = { fadeIn(animationSpec = tween(350)) },
                exitTransition = { fadeOut(animationSpec = tween(350)) }
            ) {
                LoginScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onLoginSuccess = {
                        navController.navigate(DestinasiDashboard.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(DestinasiRegister.route)
                    }
                )
            }

            composable(DestinasiRegister.route) {
                RegisterScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onRegisterSuccess = {
                        if (repositoryAuth.hasActiveSession()) {
                            navController.navigate(DestinasiDashboard.route) {
                                popUpTo(DestinasiLogin.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.popBackStack()
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // ==================== DASHBOARD ====================

            composable(DestinasiDashboard.route) {
                DashboardScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onKeMataKuliah = {
                        navigasiKeTab(DestinasiMateri.route)
                    },
                    onKeAI = {
                        navigasiKeTab(DestinasiRuleBasedAI.route.substringBefore("?"))
                    },
                    onTambahMateri = {
                        navController.navigate(DestinasiEntryMateri.buatRute(-1))
                    },
                    onKeRiwayat = {
                        navigasiKeTab(DestinasiRiwayat.route)
                    },
                    onKeProfil = {
                        navigasiKeTab(DestinasiProfil.route)
                    },
                    onLogoutSuccess = {
                        coroutineScope.launch {
                            repositoryAuth.logout()
                            navController.navigate(DestinasiLogin.route) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBukaMateri = { materiId ->
                        navController.navigate(
                            DestinasiDetailMateri.buatRute(materiId.toInt())
                        )
                    },
                    onBukaHasilEvaluasi = { evaluationId ->
                        navController.navigate(
                            DestinasiHasilLatihan.buatRute(
                                evaluationId = evaluationId.toInt()
                            )
                        )
                    },
                    onKlikRekomendasi = {
                        navigasiKeTab(DestinasiMateri.route)
                    }
                )
            }

            // ==================== MATERI ====================

            composable(DestinasiMateri.route) {
                MateriScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onTambahMataKuliah = {
                        navController.navigate(DestinasiFormMataKuliah.buatRute())
                    },
                    onEditMataKuliah = { mataKuliahId ->
                        navController.navigate(
                            DestinasiFormMataKuliah.buatRute(mataKuliahId)
                        )
                    },
                    onTambahTopik = { mataKuliahId ->
                        navController.navigate(
                            DestinasiFormTopik.buatRute(mataKuliahId = mataKuliahId)
                        )
                    },
                    onEditTopik = { topikId, mataKuliahId ->
                        navController.navigate(
                            DestinasiFormTopik.buatRute(
                                topikId = topikId,
                                mataKuliahId = mataKuliahId
                            )
                        )
                    },
                    onTambahMateri = { topikId ->
                        navController.navigate(DestinasiEntryMateri.buatRute(topikId))
                    },
                    onBukaDetailMateri = { materiId ->
                        navController.navigate(
                            DestinasiDetailMateri.buatRute(materiId)
                        )
                    },
                    onEditMateri = { materiId ->
                        navController.navigate(
                            DestinasiEditMateri.buatRute(materiId)
                        )
                    }
                )
            }

            composable(
                route = DestinasiFormMataKuliah.route,
                arguments = listOf(
                    navArgument(DestinasiFormMataKuliah.ARG_MATA_KULIAH_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                FormMataKuliahScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onSelesai = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiFormTopik.route,
                arguments = listOf(
                    navArgument(DestinasiFormTopik.ARG_TOPIK_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(DestinasiFormTopik.ARG_MATA_KULIAH_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                FormTopikScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onSelesai = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiDetailMateri.route,
                arguments = listOf(
                    navArgument(DestinasiDetailMateri.ARG_ID) {
                        type = NavType.IntType
                    }
                )
            ) {
                DetailMateriScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onEditMateri = { materiId ->
                        navController.navigate(
                            DestinasiEditMateri.buatRute(materiId)
                        )
                    },
                    onTanyaAI = { materiId ->
                        navController.navigate(
                            DestinasiContextualAI.buatRute(materiId)
                        )
                    },
                    onMulaiLatihan = { materiId ->
                        navController.navigate(
                            DestinasiMulaiLatihan.buatRute(materialId = materiId)
                        )
                    }
                )
            }

            composable(
                route = DestinasiEntryMateri.route,
                arguments = listOf(
                    navArgument(DestinasiEntryMateri.ARG_TOPIK_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                EntryMateriScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onSelesai = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiEditMateri.route,
                arguments = listOf(
                    navArgument(DestinasiEditMateri.ARG_MATERI_ID) {
                        type = NavType.IntType
                    }
                )
            ) {
                EditMateriScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onSelesai = { navController.popBackStack() }
                )
            }

            // ==================== AI ====================

            composable(
                route = DestinasiRuleBasedAI.route,
                arguments = listOf(
                    navArgument(DestinasiRuleBasedAI.ARG_PERCAKAPAN_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val percakapanId = backStackEntry.arguments
                    ?.getInt(DestinasiRuleBasedAI.ARG_PERCAKAPAN_ID)
                    ?.takeIf { it > 0 }

                RuleBasedAIScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.ruleBasedAIFactory(percakapanId)
                    ),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiContextualAI.route,
                arguments = listOf(
                    navArgument(DestinasiContextualAI.ARG_MATERI_ID) {
                        type = NavType.IntType
                    },
                    navArgument(DestinasiContextualAI.ARG_JUDUL_MATERI) {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val materiId = backStackEntry.arguments
                    ?.getInt(DestinasiContextualAI.ARG_MATERI_ID) ?: 0

                val judulMateri = backStackEntry.arguments
                    ?.getString(DestinasiContextualAI.ARG_JUDUL_MATERI)
                    .orEmpty()

                ContextualAIScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.contextualAIFactory(
                            materiId = materiId,
                            judulMateri = judulMateri
                        )
                    ),
                    onBack = { navController.popBackStack() }
                )
            }

            // ==================== LATIHAN ====================

            composable(
                route = DestinasiMulaiLatihan.route,
                arguments = listOf(
                    navArgument(DestinasiMulaiLatihan.ARG_MATERIAL_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(DestinasiMulaiLatihan.ARG_TOPIC_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val materialId = backStackEntry.arguments
                    ?.getInt(DestinasiMulaiLatihan.ARG_MATERIAL_ID)
                    ?.takeIf { it > 0 }

                val topicId = backStackEntry.arguments
                    ?.getInt(DestinasiMulaiLatihan.ARG_TOPIC_ID)
                    ?.takeIf { it > 0 }

                MulaiScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.mulaiFactory(
                            materialId = materialId,
                            topicId = topicId
                        )
                    ),
                    onBack = { navController.popBackStack() },
                    onMulaiPractice = { matId, topId ->
                        navController.navigate(
                            DestinasiPractice.buatRute(
                                materialId = matId,
                                topicId = topId
                            )
                        )
                    },
                    onMulaiQuiz = { matId, topId ->
                        navController.navigate(
                            DestinasiQuiz.buatRute(
                                materialId = matId,
                                topicId = topId
                            )
                        )
                    }
                )
            }

            composable(
                route = DestinasiPractice.route,
                arguments = listOf(
                    navArgument(DestinasiPractice.ARG_MATERIAL_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(DestinasiPractice.ARG_TOPIC_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val materialId = backStackEntry.arguments
                    ?.getInt(DestinasiPractice.ARG_MATERIAL_ID)
                    ?.takeIf { it > 0 }

                val topicId = backStackEntry.arguments
                    ?.getInt(DestinasiPractice.ARG_TOPIC_ID)
                    ?.takeIf { it > 0 }

                PracticeScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.practiceFactory(
                            materialId = materialId,
                            topicId = topicId
                        )
                    ),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiQuiz.route,
                arguments = listOf(
                    navArgument(DestinasiQuiz.ARG_MATERIAL_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(DestinasiQuiz.ARG_TOPIC_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val materialId = backStackEntry.arguments
                    ?.getInt(DestinasiQuiz.ARG_MATERIAL_ID)
                    ?.takeIf { it > 0 }

                val topicId = backStackEntry.arguments
                    ?.getInt(DestinasiQuiz.ARG_TOPIC_ID)
                    ?.takeIf { it > 0 }

                QuizScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.quizFactory(
                            materialId = materialId,
                            topicId = topicId
                        )
                    ),
                    onBack = { navController.popBackStack() },
                    onQuizCompleted = { evaluasi ->
                        navController.navigate(
                            DestinasiHasilLatihan.buatRute(
                                quizId = evaluasi.quizId.toInt(),
                                evaluationId = evaluasi.id.toInt()
                            )
                        ) {
                            popUpTo(DestinasiQuiz.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = DestinasiHasilLatihan.route,
                arguments = listOf(
                    navArgument(DestinasiHasilLatihan.ARG_QUIZ_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(DestinasiHasilLatihan.ARG_EVALUATION_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val quizId = backStackEntry.arguments
                    ?.getInt(DestinasiHasilLatihan.ARG_QUIZ_ID)
                    ?.takeIf { it > 0 }

                val evaluationId = backStackEntry.arguments
                    ?.getInt(DestinasiHasilLatihan.ARG_EVALUATION_ID)
                    ?.takeIf { it > 0 }

                HasilScreen(
                    viewModel = viewModel(
                        factory = PenyediaViewModel.hasilFactory(
                            quizId = quizId,
                            evaluationId = evaluationId
                        )
                    ),
                    quizId = quizId,
                    evaluationId = evaluationId,
                    onBack = { navController.popBackStack() },
                    onKlikRekomendasi = {
                        navController.navigate(DestinasiMulaiLatihan.buatRute())
                    },
                    onKembaliKeDashboard = {
                        navController.navigate(DestinasiDashboard.route) {
                            popUpTo(DestinasiDashboard.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ==================== RIWAYAT & PROFIL ====================

            composable(DestinasiRiwayat.route) {
                RiwayatScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onBukaMateri = { materiId ->
                        navController.navigate(
                            DestinasiDetailMateri.buatRute(materiId.toInt())
                        )
                    },
                    onBukaHasilEvaluasi = { evaluationId ->
                        navController.navigate(
                            DestinasiHasilLatihan.buatRute(
                                evaluationId = evaluationId.toInt()
                            )
                        )
                    },
                    onBukaPercakapanAI = { percakapan ->
                        navController.navigate(
                            DestinasiRuleBasedAI.buatRute(
                                percakapanId = percakapan.id.toInt()
                            )
                        )
                    }
                )
            }

            composable(DestinasiProfil.route) {
                ProfilScreen(
                    viewModel = viewModel(factory = PenyediaViewModel.Factory),
                    onBack = { navController.popBackStack() },
                    onLogoutSuccess = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}