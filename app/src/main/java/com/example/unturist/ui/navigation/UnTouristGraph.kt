package com.example.unturist.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

object AppRoutes {
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
}

@Composable
fun UnTuristNavGraph(
    repository: PlaceRepository,
    onboardingPreferences: OnboardingPreferences
) {
    val navController = rememberNavController()
    val hazeState = remember { HazeState() }
    val startDestination = remember {
        if (onboardingPreferences.isOnboardingCompleted()) AppRoutes.AUTH else AppRoutes.ONBOARDING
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
                val goToExplore: () -> Unit = {
                    navController.navigate(BottomTab.EXPLORE.route) {
                        popUpTo(AppRoutes.AUTH) { inclusive = true }
                    }
                }
                AuthSelectionScreen(
                    onRegisterClick = goToExplore,
                    onLoginClick = goToExplore,
                    onGoogleSignInClick = goToExplore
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
                PlaceholderTabScreen(
                    label = "Perfil (em breve)",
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