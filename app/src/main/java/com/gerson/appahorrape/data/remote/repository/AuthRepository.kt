package com.gerson.appahorrape.data.remote.repository

import com.gerson.appahorrape.di.AppModule
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

data class AuthUserProfile(
    val fullName: String,
    val email: String,
    val phone: String
)

class AuthRepository {

    private companion object {
        const val LOGIN_TIMEOUT_MS = 15_000L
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
            val cause = e.message?.takeIf { it.isNotBlank() }
                ?: e::class.java.simpleName

            Result.failure(Exception("Supabase no aceptó el inicio con Google: $cause", e))
        }
    }

    suspend fun getCurrentUserProfile(): AuthUserProfile {
        return try {
            val user = AppModule.supabase.auth.retrieveUserForCurrentSession(
                updateSession = true
            )

            val metadata = user.userMetadata

            val fullName =
                metadata?.getString("display_name")
                    ?: metadata?.getString("full_name")
                    ?: metadata?.getString("name")
                    ?: metadata?.getString("username")
                    ?: user.email?.substringBefore("@")
                    ?: "Usuario"

            val email =
                user.email
                    ?: metadata?.getString("email")
                    ?: "No se encuentra correo"

            val phone =
                user.phone
                    ?: metadata?.getString("phone")
                    ?: metadata?.getString("telefono")
                    ?: metadata?.getString("celular")
                    ?: "No se encuentra celular"

            AuthUserProfile(
                fullName = fullName,
                email = email,
                phone = phone
            )
        } catch (e: Exception) {
            AuthUserProfile(
                fullName = "Usuario",
                email = "No se encuentra correo",
                phone = "No se encuentra celular"
            )
        }
    }

    suspend fun updateCurrentUserFullName(fullName: String): Result<Unit> {
        return try {
            val cleanName = fullName.trim()

            AppModule.supabase.auth.updateUser {
                data {
                    put("full_name", JsonPrimitive(cleanName))
                    put("name", JsonPrimitive(cleanName))
                    put("display_name", JsonPrimitive(cleanName))
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserDisplayName(): String {
        return getCurrentUserProfile().fullName
    }

    suspend fun isCurrentUserEmailPassword(): Boolean {
        return try {
            val user = AppModule.supabase.auth.retrieveUserForCurrentSession(
                updateSession = true
            )

            val appMetadata = user.appMetadata

            val provider = appMetadata
                ?.get("provider")
                ?.jsonPrimitive
                ?.contentOrNull
                ?.lowercase()

            val providers = appMetadata
                ?.get("providers")
                ?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull?.lowercase() }
                ?: emptyList()

            provider == "email" || providers.contains("email")
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateCurrentUserPassword(
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            val user = AppModule.supabase.auth.retrieveUserForCurrentSession(
                updateSession = true
            )

            val currentEmail = user.email
                ?: return Result.failure(Exception("No se encontró el correo de la cuenta"))

            withTimeout(LOGIN_TIMEOUT_MS) {
                AppModule.supabase.auth.signInWith(Email) {
                    email = currentEmail
                    password = currentPassword
                }
            }

            AppModule.supabase.auth.updateUser {
                password = newPassword
            }

            AppModule.supabase.auth.signOut()

            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("No se pudo validar la contraseña actual"))
        } catch (e: Exception) {
            Result.failure(Exception(mapPasswordUpdateError(e)))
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

    private fun mapPasswordUpdateError(error: Exception): String {
        val message = error.message.orEmpty().lowercase()

        return when {
            "invalid login credentials" in message -> {
                "La contraseña actual es incorrecta"
            }

            "invalid credentials" in message -> {
                "La contraseña actual es incorrecta"
            }

            "password" in message && "short" in message -> {
                "La nueva contraseña no cumple los requisitos"
            }

            "timeout" in message -> {
                "No se pudo validar la contraseña actual"
            }

            else -> {
                "Los datos no se pudieron actualizar"
            }
        }
    }
}

private fun Map<String, JsonElement>.getString(key: String): String? {
    return this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
}
