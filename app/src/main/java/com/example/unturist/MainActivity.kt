package com.example.unturist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.unturist.data.local.UnTouristDatabase
import com.example.unturist.data.remote.RetrofitInstance
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.feature.auth.AuthSelectionScreen
import com.example.unturist.feature.explore.ExploreScreen
import com.example.unturist.feature.explore.ExploreViewModel
import com.example.unturist.feature.onboarding.OnboardingPreferences
import com.example.unturist.feature.onboarding.OnboardingScreen
import com.example.unturist.feature.onboarding.OnboardingViewModel
import com.example.unturist.ui.components.BottomNavBar
import com.example.unturist.ui.components.BottomTab
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {

    private val repository: PlaceRepository by lazy {
        val database = UnTouristDatabase.getDatabase(applicationContext)
        PlaceRepository(
            api = RetrofitInstance.api,
            dao = database.placeDao(),
            crowdReportDao = database.crowdReportDao()
        )
    }

    private val onboardingPreferences: OnboardingPreferences by lazy {
        OnboardingPreferences(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components {
                    add(
                        OkHttpNetworkFetcherFactory(
                            callFactory = {
                                OkHttpClient.Builder()
                                    .addInterceptor { chain ->
                                        val request = chain.request().newBuilder()
                                            .header("User-Agent", "UnTurist/1.0 (Android App)")
                                            .build()
                                        val response = chain.proceed(request)
                                        if (!response.isSuccessful && BuildConfig.DEBUG) {
                                            val cleanError = response.peekBody(4096).string()
                                                .replace(Regex("<style>[\\s\\S]*?</style>"), "")
                                                .replace(Regex("<[^>]+>"), " ")
                                                .replace(Regex("\\s+"), " ")
                                                .trim()
                                            android.util.Log.e(
                                                "UnTuristCoil",
                                                "HTTP ${response.code} -> $cleanError"
                                            )
                                        }
                                        response
                                    }
                                    .build()
                            }
                        )
                    )
                }
                .build()
        }

        setContent {
            UnTuristTheme {
                val navController = rememberNavController()
                val startDestination = remember {
                    if (onboardingPreferences.isOnboardingCompleted()) "auth" else "onboarding"
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val bottomTabRoutes = remember { BottomTab.entries.map { it.route }.toSet() }
                val showBottomBar = currentRoute in bottomTabRoutes
                val hazeState = remember { HazeState() }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = UnTouristPrimitives.Sand50,
                    bottomBar = {
                        if (showBottomBar && currentRoute != null) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                hazeState = hazeState,
                                onTabSelected = { tab ->
                                    if (tab.route != currentRoute) {
                                        navController.navigate(tab.route) {
                                            popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        // Marca o conteúdo como origem do backdrop blur da BottomNavBar
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                    ) {
                        composable("onboarding") {
                            val onboardingViewModel: OnboardingViewModel = viewModel(
                                factory = OnboardingViewModel.Factory(onboardingPreferences)
                            )
                            OnboardingScreen(
                                viewModel = onboardingViewModel,
                                onOnboardingFinished = {
                                    navController.navigate("auth") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("auth") {
                            val navigateToExplore: () -> Unit = {
                                navController.navigate(BottomTab.EXPLORE.route) {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                            AuthSelectionScreen(
                                onRegisterClick = navigateToExplore,
                                onLoginClick = navigateToExplore,
                                onGoogleSignInClick = navigateToExplore
                            )
                        }

                        composable(BottomTab.EXPLORE.route) {
                            val exploreViewModel: ExploreViewModel = viewModel(
                                factory = ExploreViewModel.Factory(repository)
                            )
                            ExploreScreen(
                                viewModel = exploreViewModel,
                                repository = repository,
                                // Passa o padding inferior para o contentPadding da LazyColumn, não para o contentor
                                bottomBarPadding = innerPadding.calculateBottomPadding(),
                                modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
                            )
                        }

                        composable(BottomTab.NAVIGATE.route) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                Text(
                                    text = "Navegar (em breve)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        composable(BottomTab.PROFILE.route) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                Text(
                                    text = "Perfil (em breve)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
