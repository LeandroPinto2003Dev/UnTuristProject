package com.example.unturist.feature.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onRegisterClick(onNavigateToRegister: () -> Unit) {
        onNavigateToRegister()
    }

    fun onLoginClick(onNavigateToLogin: () -> Unit) {
        onNavigateToLogin()
    }

    fun onGoogleSignInClick(onNavigateToMain: () -> Unit) {
        // Simula login via Google
        _uiState.value = AuthUiState.Success
        onNavigateToMain()
    }
}
