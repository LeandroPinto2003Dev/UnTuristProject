package com.example.unturist.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.feature.auth.AuthSelectionScreen
import com.example.unturist.feature.auth.AuthViewModel
import com.example.unturist.feature.auth.LoginScreen
import com.example.unturist.feature.auth.RegisterScreen
import com.example.unturist.feature.auth.rememberGoogleSignInTrigger
import com.example.unturist.feature.explore.ExploreScreen
import com.example.unturist.feature.explore.ExploreViewModel
import com.example.unturist.feature.onboarding.OnboardingPreferences
import com.example.unturist.feature.onboarding.OnboardingScreen
import com.example.unturist.feature.onboarding.OnboardingViewModel
import com.example.unturist.feature.profile.ProfileScreen
import com.example.unturist.feature.profile.ProfileViewModel
import com.example.unturist.ui.components.BottomNavBar
import com.example.unturist.ui.components.BottomTab
import com.example.unturist.ui.theme.UnTouristPrimitives
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

object AppRoutes {
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val LOGIN = "login"
    const val REGISTER = "register"
}

@Composable
fun UnTuristNavGraph(
    repository: PlaceRepository,
    onboardingPreferences: OnboardingPreferences,
    authViewModel: AuthViewModel,
    isLoggedIn: Boolean
) {
    val navController = rememberNavController()
    var autoPromptShown by rememberSaveable { mutableStateOf(false) }
    val hazeState = remember { HazeState() }
    val startDestination = remember {
        when {
            !onboardingPreferences.isOnboardingCompleted() -> AppRoutes.ONBOARDING
            isLoggedIn -> BottomTab.EXPLORE.route
            else -> AppRoutes.AUTH
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val bottomTabRoutes = remember { BottomTab.entries.map { it.route }.toSet() }
    val showBottomBar = currentRoute in bottomTabRoutes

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
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        ) {
            composable(AppRoutes.ONBOARDING) {
                val onboardingViewModel: OnboardingViewModel = viewModel(
                    factory = OnboardingViewModel.Factory(onboardingPreferences)
                )
                OnboardingScreen(
                    viewModel = onboardingViewModel,
                    onOnboardingFinished = {
                        navController.navigate(AppRoutes.AUTH) {
                            popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.AUTH) {
                val authUiState by authViewModel.uiState.collectAsState()
                val context = LocalContext.current

                val triggerGoogleSignIn = rememberGoogleSignInTrigger(
                    onIdTokenReceived = authViewModel::loginWithGoogle,
                    onError = { message ->
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                )

                LaunchedEffect(Unit) {
                    if (!autoPromptShown && !authUiState.isAuthenticated) {
                        autoPromptShown = true
                        triggerGoogleSignIn(false)
                    }
                }

                LaunchedEffect(authUiState.isAuthenticated) {
                    if (authUiState.isAuthenticated) {
                        navController.navigate(BottomTab.EXPLORE.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                LaunchedEffect(authUiState.errorMessage) {
                    authUiState.errorMessage?.let { message ->
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        authViewModel.clearError()
                    }
                }

                AuthSelectionScreen(
                    onRegisterClick = {
                        authViewModel.resetForm()
                        navController.navigate(AppRoutes.REGISTER)
                    },
                    onLoginClick = {
                        authViewModel.resetForm()
                        navController.navigate(AppRoutes.LOGIN)
                    },
                    onGoogleSignInClick = {
                        if (!authUiState.isLoading) {
                            triggerGoogleSignIn(true)
                        }
                    }
                )
            }

            composable(AppRoutes.REGISTER) {
                val authUiState by authViewModel.uiState.collectAsState()

                LaunchedEffect(authUiState.isAuthenticated) {
                    if (authUiState.isAuthenticated) {
                        navController.navigate(BottomTab.EXPLORE.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                RegisterScreen(
                    name = authUiState.name,
                    email = authUiState.email,
                    password = authUiState.password,
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onNameChange = authViewModel::onNameChange,
                    onEmailChange = authViewModel::onEmailChange,
                    onPasswordChange = authViewModel::onPasswordChange,
                    onRegisterClick = authViewModel::register,
                    onBackClick = {
                        authViewModel.resetForm()
                        navController.popBackStack()
                    },
                    onGoToLoginClick = {
                        authViewModel.resetForm()
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.REGISTER) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.LOGIN) {
                val authUiState by authViewModel.uiState.collectAsState()

                LaunchedEffect(authUiState.isAuthenticated) {
                    if (authUiState.isAuthenticated) {
                        navController.navigate(BottomTab.EXPLORE.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                LoginScreen(
                    email = authUiState.email,
                    password = authUiState.password,
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onEmailChange = authViewModel::onEmailChange,
                    onPasswordChange = authViewModel::onPasswordChange,
                    onLoginClick = authViewModel::login,
                    onBackClick = {
                        authViewModel.resetForm()
                        navController.popBackStack()
                    },
                    onGoToRegisterClick = {
                        authViewModel.resetForm()
                        navController.navigate(AppRoutes.REGISTER) {
                            popUpTo(AppRoutes.LOGIN) { inclusive = true }
                        }
                    },
                    onResetPassword = authViewModel::resetPassword
                )
            }

            composable(BottomTab.EXPLORE.route) {
                val exploreViewModel: ExploreViewModel = viewModel(
                    factory = ExploreViewModel.Factory(repository)
                )
                ExploreScreen(
                    viewModel = exploreViewModel,
                    repository = repository,
                    bottomBarPadding = innerPadding.calculateBottomPadding(),
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
                )
            }

            composable(BottomTab.NAVIGATE.route) {
                PlaceholderTabScreen(
                    label = "Navegar (em breve)",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            composable(BottomTab.PROFILE.route) {
                val authUiState by authViewModel.uiState.collectAsState()
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(repository)
                )

                ProfileScreen(
                    viewModel = profileViewModel,
                    repository = repository,
                    userName = authUiState.loggedInUser?.name?.takeIf { it.isNotBlank() }
                        ?: "Viajante UnTourist",
                    userEmail = authUiState.loggedInUser?.email.orEmpty(),
                    onDiscoverClick = {
                        navController.navigate(BottomTab.EXPLORE.route) {
                            popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onLogoutClick = {
                        authViewModel.logout()
                        navController.navigate(AppRoutes.AUTH) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun PlaceholderTabScreen(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium
        )
    }
}