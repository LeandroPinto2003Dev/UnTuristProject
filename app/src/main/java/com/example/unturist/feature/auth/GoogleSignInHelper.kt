@file:Suppress("DEPRECATION")

package com.example.unturist.feature.auth

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.unturist.R
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Composable
fun rememberGoogleSignInTrigger(
    onIdTokenReceived: (String) -> Unit,
    onError: (String) -> Unit
): (showFallbackOnFailure: Boolean) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val webClientId = stringResource(R.string.default_web_client_id)
    val oneTapClient = remember(context) { Identity.getSignInClient(context) }

    val googleSignInClient = remember(context, webClientId) {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val fallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            val idToken = account.idToken
            if (!idToken.isNullOrBlank()) {
                onIdTokenReceived(idToken)
            } else {
                onError("Não foi possível obter o token Google.")
            }
        } catch (e: ApiException) {
            Log.e("UnTuristAuth", "Erro GoogleSignIn fallback: code=${e.statusCode}", e)
            onError("Falha ao entrar com Google (código ${e.statusCode}).")
        }
    }

    val oneTapLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        try {
            val credential = oneTapClient.getSignInCredentialFromIntent(result.data)
            val idToken = credential.googleIdToken
            if (!idToken.isNullOrBlank()) {
                onIdTokenReceived(idToken)
            } else {
                onError("Não foi possível obter o token Google.")
            }
        } catch (e: ApiException) {
            Log.e("UnTuristAuth", "Erro OneTap result: code=${e.statusCode}", e)
            onError("Não foi possível concluir o login Google.")
        }
    }

    return { showFallbackOnFailure ->
        scope.launch {
            try {
                val request = BeginSignInRequest.builder()
                    .setGoogleIdTokenRequestOptions(
                        BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                            .setSupported(true)
                            .setServerClientId(webClientId)
                            .setFilterByAuthorizedAccounts(false)
                            .build()
                    )
                    .setAutoSelectEnabled(false)
                    .build()

                val beginResult = withTimeout(4_000L) {
                    oneTapClient.beginSignIn(request).await()
                }

                oneTapLauncher.launch(
                    IntentSenderRequest.Builder(beginResult.pendingIntent.intentSender).build()
                )
            } catch (e: Exception) {
                if (e is CancellationException && e !is TimeoutCancellationException) {
                    throw e
                }
                Log.w("UnTuristAuth", "OneTap indisponível, a usar seletor Google", e)
                if (showFallbackOnFailure) {
                    googleSignInClient.signOut().addOnCompleteListener {
                        fallbackLauncher.launch(googleSignInClient.signInIntent)
                    }
                }
            }
        }
    }
}