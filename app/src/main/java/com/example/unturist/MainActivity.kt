package com.example.unturist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.unturist.data.local.UnTouristDatabase
import com.example.unturist.data.remote.RetrofitInstance
import com.example.unturist.data.repository.LocalAuthRepository
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.feature.auth.AuthViewModel
import com.example.unturist.feature.onboarding.OnboardingPreferences
import com.example.unturist.ui.navigation.UnTuristNavGraph
import com.example.unturist.ui.theme.UnTuristTheme
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {

    private val database: UnTouristDatabase by lazy {
        UnTouristDatabase.getDatabase(applicationContext)
    }

    private val repository: PlaceRepository by lazy {
        PlaceRepository(
            api = RetrofitInstance.api,
            dao = database.placeDao(),
            crowdReportDao = database.crowdReportDao(),
            currentUserIdProvider = { authRepository.getLoggedUserId() ?: 0L }
        )
    }

    private val authRepository: LocalAuthRepository by lazy {
        LocalAuthRepository(
            userDao = database.userDao(),
            context = applicationContext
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
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.provideFactory(authRepository)
                )
                val isLoggedIn = remember {
                    authRepository.getLoggedUserId() != null
                }

                UnTuristNavGraph(
                    repository = repository,
                    onboardingPreferences = onboardingPreferences,
                    authViewModel = authViewModel,
                    isLoggedIn = isLoggedIn
                )
            }
        }
    }
}
