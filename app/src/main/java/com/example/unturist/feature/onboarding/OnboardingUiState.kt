package com.example.unturist.feature.onboarding

data class OnboardingUiState(
    val pages: List<OnboardingPage> = defaultOnboardingPages,
    val currentPage: Int = 0,
    val isCompleted: Boolean = false
)
