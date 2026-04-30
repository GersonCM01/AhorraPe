package com.gerson.appahorrape.data.remote.repository

import com.gerson.appahorrape.di.AppModule
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken

class AuthRepository {

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        return try {
            AppModule.supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            AppModule.supabase.auth.signInWith(IDToken) {
                this.idToken = idToken
                provider = Google
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}