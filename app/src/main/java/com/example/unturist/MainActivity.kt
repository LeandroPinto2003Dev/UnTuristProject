package com.example.unturist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.unturist.ui.theme.UnTuristTheme
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {

    private val repository: PlaceRepository by lazy {
        val database = UnTouristDatabase.getDatabase(applicationContext)
        PlaceRepository(
            dao = database.placeDao(),
            api = RetrofitInstance.api
        )
    }

    private val onboardingPreferences: OnboardingPreferences by lazy {
        OnboardingPreferences(applicationContext)
    }

    private val exploreViewModel: ExploreViewModel by viewModels {
        ExploreViewModel.Factory(repository)
    }

    private val onboardingViewModel: OnboardingViewModel by viewModels {
        OnboardingViewModel.Factory(onboardingPreferences)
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
                                        if (!response.isSuccessful) {
                                            val cleanError = response.peekBody(4096).string()
                                                .replace(Regex("<style>[\\s\\S]*?</style>"), "")
                                                .replace(Regex("<[^>]+>"), " ")
                                                .replace(Regex("\\s+"), " ")
                                                .trim()
                                            android.util.Log.e("UnTuristCoil", "HTTP ${response.code} -> $cleanError")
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
                val onboardingUiState by onboardingViewModel.uiState.collectAsStateWithLifecycle()
                var isAuthenticated by remember { mutableStateOf(false) }

                when {
                    !onboardingUiState.isCompleted -> {
                        OnboardingScreen(
                            viewModel = onboardingViewModel,
                            onOnboardingFinished = {
                                onboardingViewModel.completeOnboarding()
                            }
                        )
                    }
                    !isAuthenticated -> {
                        AuthSelectionScreen(
                            onRegisterClick = { isAuthenticated = true },
                            onLoginClick = { isAuthenticated = true },
                            onGoogleSignInClick = { isAuthenticated = true }
                        )
                    }
                    else -> {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {}
                        ) { innerPadding ->
                            ExploreScreen(
                                viewModel = exploreViewModel,
                                repository = repository,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
