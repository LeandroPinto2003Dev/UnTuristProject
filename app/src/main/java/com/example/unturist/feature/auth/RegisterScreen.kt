package com.example.unturist.feature.auth

import android.util.Patterns
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.unturist.R
import com.example.unturist.ui.components.UnTouristTextField
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives

@Composable
fun RegisterScreen(
    name: String,
    email: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit,
    onGoToLoginClick: () -> Unit = {},
    currentStep: Int = 2,
    totalSteps: Int = 3,
    @RawRes lottieRes: Int = R.raw.simple_line_character,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmPasswordError by rememberSaveable { mutableStateOf<String?>(null) }

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))

    val resolvedNameError = nameError ?: errorMessage?.takeIf {
        it.contains("nome", ignoreCase = true)
    }
    val resolvedEmailError = emailError ?: errorMessage?.takeIf {
        it.contains("email", ignoreCase = true)
    }
    val resolvedPasswordError = passwordError ?: errorMessage?.takeIf {
        it.contains("palavra-passe", ignoreCase = true) ||
                it.contains("password", ignoreCase = true) ||
                it.contains("senha", ignoreCase = true)
    }
    val generalError = errorMessage?.takeIf {
        it != resolvedNameError && it != resolvedEmailError && it != resolvedPasswordError
    }

    val submitRegistration = {
        focusManager.clearFocus()

        nameError = if (name.isBlank()) "Introduz o teu nome" else null
        emailError = when {
            email.isBlank() -> "Introduz o teu email"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Email inválido"
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Introduz uma palavra-passe"
            password.length < 6 -> "Mínimo de 6 caracteres"
            else -> null
        }
        confirmPasswordError = when {
            confirmPassword.isBlank() -> "Confirma a palavra-passe"
            confirmPassword != password -> "As palavras-passe não coincidem"
            else -> null
        }

        val hasLocalError = listOf(
            nameError,
            emailError,
            passwordError,
            confirmPasswordError
        ).any { it != null }

        if (!hasLocalError) {
            onRegisterClick()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = UnTouristPrimitives.Sand50
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Topo: seta de voltar + indicador de passos com os teus drawables
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.backarrow_icon),
                        contentDescription = "Voltar",
                        tint = Color.Unspecified
                    )
                }

                StepProgressIndicator(
                    currentStep = currentStep,
                    totalSteps = totalSteps
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(Spacing.md))

                Text(
                    text = "Criar Conta",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(Spacing.xl))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LottieAnimation(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        modifier = Modifier.size(145.dp)
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.md))

                UnTouristTextField(
                    value = name,
                    onValueChange = {
                        nameError = null
                        onNameChange(it)
                    },
                    placeholder = "Nome",
                    errorMessage = resolvedNameError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                UnTouristTextField(
                    value = email,
                    onValueChange = {
                        emailError = null
                        onEmailChange(it)
                    },
                    placeholder = "Email",
                    errorMessage = resolvedEmailError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                UnTouristTextField(
                    value = password,
                    onValueChange = {
                        passwordError = null
                        confirmPasswordError = null
                        onPasswordChange(it)
                    },
                    placeholder = "Palavra-Passe",
                    isPassword = true,
                    errorMessage = resolvedPasswordError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                UnTouristTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        confirmPasswordError = null
                    },
                    placeholder = "Confirmar Palavra-Passe",
                    isPassword = true,
                    errorMessage = confirmPasswordError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!isLoading) submitRegistration() }
                    )
                )

                if (!generalError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Spacing.sm))
                    Text(
                        text = generalError,
                        style = MaterialTheme.typography.bodySmall,
                        color = UnTouristPrimitives.Error700
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.lg))
            }

            Button(
                onClick = submitRegistration,
                enabled = !isLoading,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UnTouristPrimitives.Teal800,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Spacing.sm)
                    .heightIn(min = 54.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = "Seguinte",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StepProgressIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (step in 1..totalSteps) {
            val isActive = step == currentStep
            Image(
                painter = painterResource(
                    id = if (isActive) {
                        R.drawable.progressbarcomplete
                    } else {
                        R.drawable.progressbaruncomplete
                    }
                ),
                contentDescription = null
            )
        }
    }
}
