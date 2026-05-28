package com.gerson.appahorrape.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gerson.appahorrape.data.remote.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private companion object {
        const val TAG = "AhorraPeAuthViewModel"
    }

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess.asStateFlow()

    private val _passwordChangedSuccess = MutableStateFlow(false)
    val passwordChangedSuccess: StateFlow<Boolean> = _passwordChangedSuccess.asStateFlow()

    private val _displayName = MutableStateFlow("Usuario")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _email = MutableStateFlow("No se encuentra correo")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _phone = MutableStateFlow("No se encuentra celular")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _isPasswordUser = MutableStateFlow(false)
    val isPasswordUser: StateFlow<Boolean> = _isPasswordUser.asStateFlow()

    private val _securityLoaded = MutableStateFlow(false)
    val securityLoaded: StateFlow<Boolean> = _securityLoaded.asStateFlow()

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _successMessage.value = null
            _loginSuccess.value = false

            val result = repository.signInWithEmail(
                email = email,
                password = password
            )

            _loading.value = false

            result.onSuccess {
                Log.d(TAG, "Sign-in accepted by repository")
                loadCurrentUserProfile()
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
            _successMessage.value = null
            _loginSuccess.value = false

            val result = repository.signInWithGoogle(idToken)

            _loading.value = false

            result.onSuccess {
                Log.d(TAG, "Google sign-in accepted by repository")
                loadCurrentUserProfile()
                _loginSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Error al iniciar sesión con Google"
            }
        }
    }

    fun loadCurrentUserProfile() {
        viewModelScope.launch {
            val profile = repository.getCurrentUserProfile()

            _displayName.value = profile.fullName
            _email.value = profile.email
            _phone.value = profile.phone
        }
    }

    fun loadCurrentUserDisplayName() {
        loadCurrentUserProfile()
    }

    fun loadSecurityAvailability() {
        viewModelScope.launch {
            _securityLoaded.value = false
            _isPasswordUser.value = repository.isCurrentUserEmailPassword()
            _securityLoaded.value = true
        }
    }

    fun updateFullName(fullName: String) {
        viewModelScope.launch {
            if (fullName.trim().isEmpty()) {
                _error.value = "El nombre completo no puede estar vacío"
                return@launch
            }

            _loading.value = true
            _error.value = null
            _successMessage.value = null

            val result = repository.updateCurrentUserFullName(fullName)

            _loading.value = false

            result.onSuccess {
                _displayName.value = fullName.trim()
                _successMessage.value = "Nombre actualizado correctamente"
            }.onFailure { exception ->
                _error.value = exception.message ?: "No se pudo actualizar el nombre"
            }
        }
    }

    fun updatePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _error.value = null
            _successMessage.value = null
            _passwordChangedSuccess.value = false

            when {
                currentPassword.isBlank() -> {
                    _error.value = "Ingresa tu contraseña actual"
                    return@launch
                }

                newPassword.isBlank() -> {
                    _error.value = "Ingresa tu nueva contraseña"
                    return@launch
                }

                newPassword.length < 6 -> {
                    _error.value = "La contraseña debe tener mínimo 6 caracteres"
                    return@launch
                }

                newPassword.length > 16 -> {
                    _error.value = "La contraseña debe tener máximo 16 caracteres"
                    return@launch
                }

                confirmPassword.isBlank() -> {
                    _error.value = "Confirma tu nueva contraseña"
                    return@launch
                }

                newPassword != confirmPassword -> {
                    _error.value = "Las contraseñas no coinciden"
                    return@launch
                }
            }

            _loading.value = true

            val result = repository.updateCurrentUserPassword(
                currentPassword = currentPassword,
                newPassword = newPassword
            )

            _loading.value = false

            result.onSuccess {
                _successMessage.value = "Contraseña actualizada correctamente"
                _passwordChangedSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Los datos no se pudieron actualizar"
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _successMessage.value = null
            _logoutSuccess.value = false

            val result = repository.signOut()

            _loading.value = false

            result.onSuccess {
                _displayName.value = "Usuario"
                _email.value = "No se encuentra correo"
                _phone.value = "No se encuentra celular"
                _logoutSuccess.value = true
            }.onFailure { exception ->
                _error.value = exception.message ?: "Error al cerrar sesión"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    fun resetLoginState() {
        _loginSuccess.value = false
    }

    fun resetLogoutState() {
        _logoutSuccess.value = false
    }

    fun resetPasswordChangeState() {
        _passwordChangedSuccess.value = false
    }
}
