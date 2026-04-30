package com.gerson.appahorrape.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerson.appahorrape.data.remote.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _loginSuccess.value = false

            val result = repository.signInWithEmail(
                email = email,
                password = password
            )

            _loading.value = false

            result.onSuccess {
                _loginSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Correo o contraseña incorrectos"
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _loginSuccess.value = false

            val result = repository.signInWithGoogle(idToken)

            _loading.value = false

            result.onSuccess {
                _loginSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Error al iniciar sesión con Google"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetLoginState() {
        _loginSuccess.value = false
    }
}