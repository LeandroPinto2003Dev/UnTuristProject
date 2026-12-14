package com.example.unturist.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unturist.R
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.PlusJakartaFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme

@Composable
fun AuthSelectionScreen(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = UnTouristPrimitives.Sand50,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.lg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            BrandHeader()

            Image(
                painter = painterResource(id = R.drawable.logo_color),
                contentDescription = "Logótipo UnTourist",
                modifier = Modifier.size(190.dp)
            )

            AuthActionsSection(
                onRegisterClick = onRegisterClick,
                onLoginClick = onLoginClick,
                onGoogleSignInClick = onGoogleSignInClick,
                modifier = Modifier.padding(bottom = Spacing.lg)
            )
        }
    }
}

@Composable
private fun BrandHeader(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "UnTourist",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontSize = 66.sp,
                fontWeight = FontWeight.Normal
            ),
            color = UnTouristPrimitives.Stone900,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Fora Do Roteiro",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal
            ),
            color = UnTouristPrimitives.Stone900,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AuthActionsSection(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRegisterClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = UnTouristPrimitives.Teal800,
                contentColor = UnTouristPrimitives.Sand50
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text(
                text = "Registar",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        OrDivider()

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onLoginClick,
            shape = CircleShape,
            border = BorderStroke(1.dp, UnTouristPrimitives.Teal800),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = UnTouristPrimitives.Stone900
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text(
                text = "Entrar",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onGoogleSignInClick,
            shape = CircleShape,
            border = BorderStroke(1.dp, UnTouristPrimitives.Stone900),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = UnTouristPrimitives.Stone900
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.devicon_google),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Continuar com Google",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun OrDivider(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = UnTouristPrimitives.Stone600.copy(alpha = 0.5f)
        )

        Text(
            text = "Ou",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = UnTouristPrimitives.Stone900,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = UnTouristPrimitives.Stone600.copy(alpha = 0.5f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthSelectionPreview() {
    UnTuristTheme {
        AuthSelectionScreen(
            onRegisterClick = {},
            onLoginClick = {},
            onGoogleSignInClick = {}
        )
    }
}
