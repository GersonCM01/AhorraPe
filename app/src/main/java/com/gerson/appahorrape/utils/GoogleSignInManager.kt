package com.gerson.appahorrape.utils

import android.content.Context
import android.util.Log
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class GoogleSignInManager(
    private val context: Context,
    private val webClientId: String
) {
    suspend fun getGoogleIdToken(): Result<String> {
        val credentialManager = CredentialManager.create(context)

        val buttonResult = requestGoogleToken(
            credentialManager = credentialManager,
            request = buildSignInWithGoogleRequest()
        )

        buttonResult.onSuccess { idToken ->
            return Result.success(idToken)
        }

        buttonResult.exceptionOrNull()?.let { error ->
            Log.w(TAG, "Sign in with Google button flow failed; trying bottom sheet", error)
        }

        val bottomSheetResult = requestGoogleToken(
            credentialManager = credentialManager,
            request = buildGoogleIdBottomSheetRequest()
        )

        bottomSheetResult.onSuccess { idToken ->
            return Result.success(idToken)
        }

        return bottomSheetResult
    }

    private fun buildSignInWithGoogleRequest(): GetCredentialRequest {
        val googleOption = GetSignInWithGoogleOption.Builder(
            serverClientId = webClientId
        ).build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
    }

    private fun buildGoogleIdBottomSheetRequest(): GetCredentialRequest {
        val googleOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(webClientId)
            .build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
    }

    private suspend fun requestGoogleToken(
        credentialManager: CredentialManager,
        request: GetCredentialRequest
    ): Result<String> {
        return try {
            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            extractGoogleIdToken(result.credential)
        } catch (e: GetCredentialException) {
            Result.failure(Exception(mapCredentialError(e), e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractGoogleIdToken(credential: Credential): Result<String> {
        return if (
            credential is CustomCredential &&
            credential.type in supportedGoogleCredentialTypes
        ) {
            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleCredential.idToken

            if (idToken.isBlank()) {
                Result.failure(Exception("Google no devolvi\u00f3 un token v\u00e1lido"))
            } else {
                Result.success(idToken)
            }
        } else {
            Result.failure(
                Exception("Google devolvi\u00f3 una credencial no compatible: ${credential.type}")
            )
        }
    }

    private companion object {
        const val TAG = "AhorraPeGoogleSignIn"

        val supportedGoogleCredentialTypes = setOf(
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL
        )

        fun mapCredentialError(error: GetCredentialException): String {
            val rawMessage = error.message.orEmpty()
            val normalizedMessage = rawMessage.lowercase()
            val className = error::class.java.simpleName

            return when {
                "28444" in normalizedMessage ||
                    "developer console" in normalizedMessage ||
                    "not set up" in normalizedMessage ||
                    "not registered" in normalizedMessage ||
                    "oauth" in normalizedMessage -> {
                    "Google Cloud no reconoce esta app. Registra el cliente OAuth Android con el paquete y SHA-1 correctos."
                }

                className.contains("NoCredential", ignoreCase = true) -> {
                    "No hay una cuenta de Google disponible en el dispositivo"
                }

                className.contains("Cancellation", ignoreCase = true) ||
                    rawMessage.contains("cancel", ignoreCase = true) -> {
                    "Inicio con Google cancelado"
                }

                rawMessage.contains("server client", ignoreCase = true) ||
                    rawMessage.contains("client id", ignoreCase = true) ||
                    rawMessage.contains("developer", ignoreCase = true) -> {
                    "El GOOGLE_WEB_CLIENT_ID no coincide con la configuraci\u00f3n OAuth de Google Cloud"
                }

                rawMessage.isNotBlank() -> {
                    "Google Sign-In fall\u00f3: $rawMessage"
                }

                else -> {
                    "Google Sign-In fall\u00f3: $className"
                }
            }
        }
    }
}
