package com.example.unturist.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme

@Composable
fun UnTouristTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isOptional: Boolean = false,
    isPassword: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(10.dp)
    val hasError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            isError = hasError,
            shape = fieldShape,
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = {
                Text(
                    text = buildAnnotatedString {
                        append(placeholder)
                        if (isOptional) {
                            withStyle(
                                SpanStyle(
                                    color = if (hasError) {
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                    } else {
                                        UnTouristPrimitives.Teal600
                                    }
                                )
                            ) {
                                append(" - opcional")
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Ocultar palavra-passe"
                            } else {
                                "Mostrar palavra-passe"
                            }
                        )
                    }
                }
            } else null,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = UnTouristPrimitives.Teal950,
                unfocusedTextColor = UnTouristPrimitives.Teal950,
                errorTextColor = MaterialTheme.colorScheme.error,

                focusedPlaceholderColor = UnTouristPrimitives.Teal600,
                unfocusedPlaceholderColor = UnTouristPrimitives.Teal950,
                errorPlaceholderColor = MaterialTheme.colorScheme.error,

                focusedBorderColor = UnTouristPrimitives.Teal800,
                unfocusedBorderColor = UnTouristPrimitives.Teal600,
                errorBorderColor = MaterialTheme.colorScheme.error,

                focusedTrailingIconColor = UnTouristPrimitives.Teal800,
                unfocusedTrailingIconColor = UnTouristPrimitives.Teal600,
                errorTrailingIconColor = MaterialTheme.colorScheme.error,

                focusedContainerColor = UnTouristPrimitives.Sand50,
                unfocusedContainerColor = UnTouristPrimitives.Sand50,
                errorContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.06f),

                cursorColor = UnTouristPrimitives.Teal800,
                errorCursorColor = MaterialTheme.colorScheme.error
            )
        )

        AnimatedVisibility(visible = hasError) {
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = UnTouristPrimitives.Error700,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun UnTouristTextFieldPreview() {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    UnTuristTheme {
        Column(
            modifier = Modifier.padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            UnTouristTextField(
                value = "",
                onValueChange = {},
                placeholder = "Nome"
            )
            UnTouristTextField(
                value = "",
                onValueChange = {},
                placeholder = "Nº Telefone",
                isOptional = true
            )
            UnTouristTextField(
                value = "Leandro Pinto",
                onValueChange = {},
                placeholder = "Nome",
                modifier = Modifier.focusRequester(focusRequester)
            )
            UnTouristTextField(
                value = "segredo123",
                onValueChange = {},
                placeholder = "Palavra-Passe",
                isPassword = true
            )
            UnTouristTextField(
                value = "email",
                onValueChange = {},
                placeholder = "Email",
                errorMessage = "Email inválido"
            )
        }
    }
}