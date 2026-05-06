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

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess.asStateFlow()

    private val _displayName = MutableStateFlow("Usuario")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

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
                loadCurrentUserDisplayName()
                _loginSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Correo o contraseña incorrectas"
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
                loadCurrentUserDisplayName()
                _loginSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Error al iniciar sesión con Google"
            }
        }
    }

    fun loadCurrentUserDisplayName() {
        viewModelScope.launch {
            _displayName.value = repository.getCurrentUserDisplayName()
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _logoutSuccess.value = false

            val result = repository.signOut()

            _loading.value = false

            result.onSuccess {
                _displayName.value = "Usuario"
                _logoutSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Error al cerrar sesión"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetLoginState() {
        _loginSuccess.value = false
    }

    fun resetLogoutState() {
        _logoutSuccess.value = false
    }
}