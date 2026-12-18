package com.example.unturist.feature.auth

import android.util.Patterns
import android.widget.Toast
import androidx.annotation.RawRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.unturist.R
import com.example.unturist.ui.components.UnTouristTextField
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme

@Composable
fun LoginScreen(
    email: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit,
    onGoToRegisterClick: () -> Unit,
    onResetPassword: ((email: String, newPassword: String, onResult: (Result<Unit>) -> Unit) -> Unit)? = null,
    @RawRes lottieRes: Int = R.raw.minimal_funny_character_portrait,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val isInspection = LocalInspectionMode.current

    var localEmailError by rememberSaveable { mutableStateOf<String?>(null) }
    var localPasswordError by rememberSaveable { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by rememberSaveable { mutableStateOf(false) }

    val asyncComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))
    val composition = if (isInspection) {
        remember(lottieRes) { LottieCompositionFactory.fromRawResSync(context, lottieRes).value }
    } else {
        asyncComposition
    }

    val resolvedEmailError = localEmailError ?: errorMessage?.takeIf {
        it.contains("email", ignoreCase = true) || it.contains("e-mail", ignoreCase = true)
    }
    val resolvedPasswordError = localPasswordError ?: errorMessage?.takeIf {
        it != resolvedEmailError
    }

    val submitLogin = {
        focusManager.clearFocus()

        localEmailError = when {
            email.isBlank() -> "Introduz o teu email."
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "O endereço de e-mail não é válido."
            else -> null
        }
        localPasswordError = if (password.isBlank()) {
            "Introduz a tua palavra-passe."
        } else {
            null
        }

        if (localEmailError == null && localPasswordError == null) {
            onLoginClick()
        }
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showForgotPasswordDialog = false },
            onConfirmReset = { targetEmail, newPass, onError ->
                if (onResetPassword != null) {
                    onResetPassword(targetEmail, newPass) { result ->
                        result.fold(
                            onSuccess = {
                                showForgotPasswordDialog = false
                                onEmailChange(targetEmail)
                                Toast.makeText(
                                    context,
                                    "Palavra-passe atualizada com sucesso!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onFailure = { err ->
                                onError(err.message ?: "Não foi possível redefinir a palavra-passe.")
                            }
                        )
                    }
                } else {
                    showForgotPasswordDialog = false
                    Toast.makeText(
                        context,
                        "Recuperação de palavra-passe em breve.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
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
                .padding(horizontal = Spacing.md, vertical = Spacing.sm)
        ) {
            // Cabeçalho: Seta de voltar + Título "Login" na mesma linha (Figma 237:1200)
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

                Text(
                    text = "Login",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 36.sp,
                        lineHeight = 44.sp
                    ),
                    color = UnTouristPrimitives.Stone900,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                Box(
                    modifier = Modifier.size(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isInspection) {
                        LottieAnimation(
                            composition = composition,
                            progress = { 0.5f },
                            modifier = Modifier.size(150.dp)
                        )
                    } else {
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier.size(150.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))

                UnTouristTextField(
                    value = email,
                    onValueChange = {
                        localEmailError = null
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

                Spacer(modifier = Modifier.height(Spacing.xl))

                UnTouristTextField(
                    value = password,
                    onValueChange = {
                        localPasswordError = null
                        onPasswordChange(it)
                    },
                    placeholder = "Palavra-Passe",
                    isPassword = true,
                    errorMessage = resolvedPasswordError,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!isLoading) submitLogin() }
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.lg))

                Text(
                    text = "Esqueceste-te da Palavra-passe?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnTouristPrimitives.Stone900,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(enabled = !isLoading) {
                            focusManager.clearFocus()
                            showForgotPasswordDialog = true
                        }
                        .padding(vertical = Spacing.xxs, horizontal = Spacing.xs)
                )

                Spacer(modifier = Modifier.height(Spacing.lg))
            }

            Button(
                onClick = submitLogin,
                enabled = !isLoading,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UnTouristPrimitives.Teal800,
                    contentColor = UnTouristPrimitives.Sand50,
                    disabledContainerColor = UnTouristPrimitives.Sand300,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = UnTouristPrimitives.Sand50
                    )
                } else {
                    Text(
                        text = "Entrar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            Text(
                text = buildAnnotatedString {
                    append("Não tens conta? ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Regista-te")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = UnTouristPrimitives.Stone900,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isLoading, onClick = onGoToRegisterClick)
                    .padding(vertical = Spacing.xs)
            )
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onConfirmReset: (email: String, newPassword: String, onError: (String) -> Unit) -> Unit
) {
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = UnTouristPrimitives.Sand50,
        title = {
            Text(
                text = "Recuperar Palavra-passe",
                style = MaterialTheme.typography.headlineMedium,
                color = UnTouristPrimitives.Stone900
            )
        },
        text = {
            Column {
                Text(
                    text = "Indica o email da tua conta e define uma nova palavra-passe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnTouristPrimitives.Stone600
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                UnTouristTextField(
                    value = resetEmail,
                    onValueChange = {
                        resetEmail = it
                        emailError = null
                    },
                    placeholder = "Email",
                    errorMessage = emailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                UnTouristTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        passwordError = null
                    },
                    placeholder = "Nova Palavra-Passe",
                    isPassword = true,
                    errorMessage = passwordError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    emailError = when {
                        resetEmail.isBlank() -> "Introduz o teu email."
                        !Patterns.EMAIL_ADDRESS.matcher(resetEmail.trim()).matches() ->
                            "O endereço de e-mail não é válido."
                        else -> null
                    }
                    passwordError = when {
                        newPassword.isBlank() -> "Introduz uma nova palavra-passe."
                        newPassword.length < 6 -> "Mínimo de 6 caracteres."
                        else -> null
                    }
                    if (emailError == null && passwordError == null) {
                        onConfirmReset(resetEmail.trim(), newPassword) { errMsg ->
                            emailError = errMsg
                        }
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UnTouristPrimitives.Teal800,
                    contentColor = UnTouristPrimitives.Sand50
                )
            ) {
                Text("Atualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = UnTouristPrimitives.Stone600
                )
            }
        }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun LoginScreenPreview() {
    UnTuristTheme {
        LoginScreen(
            email = "",
            password = "",
            isLoading = false,
            errorMessage = null,
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onBackClick = {},
            onGoToRegisterClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun LoginScreenErrorPreview() {
    UnTuristTheme {
        LoginScreen(
            email = "viajante@untourist.pt",
            password = "123",
            isLoading = false,
            errorMessage = "Credenciais inválidas.",
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onBackClick = {},
            onGoToRegisterClick = {}
        )
    }
}