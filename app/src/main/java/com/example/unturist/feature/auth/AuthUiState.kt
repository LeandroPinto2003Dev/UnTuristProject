package com.example.unturist.feature.auth

import com.example.unturist.data.local.UserEntity

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: UserEntity? = null,
    val isAuthenticated: Boolean = false
)

