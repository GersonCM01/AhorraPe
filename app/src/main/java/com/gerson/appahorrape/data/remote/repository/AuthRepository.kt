package com.gerson.appahorrape.data.remote.repository

import com.gerson.appahorrape.di.AppModule
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class AuthRepository {

    private companion object {
        const val LOGIN_TIMEOUT_MS = 5_000L
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        return try {
            withTimeout(LOGIN_TIMEOUT_MS) {
                AppModule.supabase.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
            }

            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Correo o contraseña incorrectas"))
        } catch (e: Exception) {
            Result.failure(Exception("Correo o contraseña incorrectas"))
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            withTimeout(LOGIN_TIMEOUT_MS) {
                AppModule.supabase.auth.signInWith(IDToken) {
                    this.idToken = idToken
                    provider = Google
                }
            }

            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("No se pudo conectar con Google. Inténtalo nuevamente."))
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo iniciar sesión con Google."))
        }
    }

    suspend fun getCurrentUserDisplayName(): String {
        return try {
            val user = AppModule.supabase.auth.retrieveUserForCurrentSession(
                updateSession = true
            )

            val metadata = user.userMetadata

            val nameFromMetadata =
                metadata?.getString("display_name")
                    ?: metadata?.getString("full_name")
                    ?: metadata?.getString("name")
                    ?: metadata?.getString("username")

            nameFromMetadata
                ?: user.email?.substringBefore("@")
                ?: "Usuario"
        } catch (e: Exception) {
            val sessionUser = AppModule.supabase.auth.currentSessionOrNull()?.user
            val metadata = sessionUser?.userMetadata

            metadata?.getString("display_name")
                ?: metadata?.getString("full_name")
                ?: metadata?.getString("name")
                ?: metadata?.getString("username")
                ?: sessionUser?.email?.substringBefore("@")
                ?: "Usuario"
        }
    }

    suspend fun signOut(): Result<Unit> {
        return try {
            AppModule.supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private fun Map<String, JsonElement>.getString(key: String): String? {
    return this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
}