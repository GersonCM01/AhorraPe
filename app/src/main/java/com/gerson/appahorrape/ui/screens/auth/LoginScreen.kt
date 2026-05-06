package com.gerson.appahorrape.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gerson.appahorrape.BuildConfig
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme
import com.gerson.appahorrape.utils.GoogleSignInManager
import com.gerson.appahorrape.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

private object LoginColors {
    val Background = Color(0xFFF5F5F7)
    val Input = Color(0xFFEDEDED)
    val Title = Color(0xFF2E2E2E)
    val Subtitle = Color(0xFF7A7A7A)
    val Brand = Color(0xFF7900F3)
    val Error = Color(0xFFD32F2F)
    val Placeholder = Color(0xFFAAAAAA)
    val White = Color(0xFFFFFFFF)
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onRegisterClick: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localErrorMessage by rememberSaveable { mutableStateOf("") }
    var googleLoading by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authViewModel: AuthViewModel = viewModel()

    val loading by authViewModel.loading.collectAsState()
    val authError by authViewModel.error.collectAsState()
    val loginSuccess by authViewModel.loginSuccess.collectAsState()

    val googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID

    val googleSignInManager = remember(context, googleWebClientId) {
        GoogleSignInManager(
            context = context,
            webClientId = googleWebClientId
        )
    }

    val finalErrorMessage = localErrorMessage.ifEmpty {
        authError ?: ""
    }

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            authViewModel.resetLoginState()
            onLoginSuccess()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = LoginColors.Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(105.dp))

            LoginHeader()

            Spacer(modifier = Modifier.height(32.dp))

            LoginTextField(
                value = email,
                onValueChange = {
                    email = it
                    localErrorMessage = ""
                    authViewModel.clearError()
                },
                placeholder = "Correo electrónico"
            )

            Spacer(modifier = Modifier.height(16.dp))

            LoginTextField(
                value = password,
                onValueChange = {
                    password = it
                    localErrorMessage = ""
                    authViewModel.clearError()
                },
                placeholder = "Contraseña",
                isPassword = true,
                passwordVisible = passwordVisible,
                onPasswordVisibilityChange = {
                    passwordVisible = !passwordVisible
                }
            )

            if (finalErrorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = finalErrorMessage,
                    color = LoginColors.Error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            PrimaryLoginButton(
                text = if (loading) "Ingresando" else "Ingresar",
                enabled = !loading,
                onClick = {
                    localErrorMessage = ""
                    authViewModel.clearError()

                    when {
                        email.trim().isEmpty() -> {
                            localErrorMessage = "Ingresa tu correo electrónico"
                        }

                        password.isEmpty() -> {
                            localErrorMessage = "Ingresa tu contraseña"
                        }

                        else -> {
                            authViewModel.signInWithEmail(
                                email = email.trim(),
                                password = password
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            GoogleLoginButton(
                loading = loading || googleLoading,
                onClick = {
                    if (googleLoading || loading) return@GoogleLoginButton

                    googleLoading = true
                    localErrorMessage = ""
                    authViewModel.clearError()

                    if (googleWebClientId.isBlank()) {
                        googleLoading = false
                        localErrorMessage = "GOOGLE_WEB_CLIENT_ID está vacío. Revisa local.properties"
                        return@GoogleLoginButton
                    }

                    scope.launch {
                        val result = googleSignInManager.getGoogleIdToken()

                        result.onSuccess { idToken ->
                            authViewModel.signInWithGoogle(idToken)
                        }.onFailure { exception ->
                            val message = exception.message.orEmpty()

                            if (
                                "cancel" !in message.lowercase() &&
                                "cancelled" !in message.lowercase()
                            ) {
                                localErrorMessage = "No se pudo iniciar sesión con Google"
                            }
                        }

                        googleLoading = false
                    }
                }
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "¿Olvidaste tu contraseña?",
                color = LoginColors.Subtitle,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(22.dp))

            RegisterText(
                onRegisterClick = onRegisterClick
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun LoginHeader() {
    Text(
        text = "AhorraPe",
        color = LoginColors.Brand,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1).sp
        )
    )

    Spacer(modifier = Modifier.height(28.dp))

    Text(
        text = "¡Bienvenido a AhorraPe!",
        color = LoginColors.Title,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            lineHeight = 32.sp
        ),
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "La forma más inteligente de ahorrar en tus\ncompras diarias",
        color = LoginColors.Subtitle,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            textAlign = TextAlign.Center
        ),
        modifier = Modifier.widthIn(max = 320.dp)
    )
}

@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibilityChange: () -> Unit = {}
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp)),
        placeholder = {
            Text(
                text = placeholder,
                color = LoginColors.Placeholder
            )
        },
        singleLine = true,
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = {
            if (isPassword) {
                IconButton(
                    onClick = onPasswordVisibilityChange
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.Visibility
                        } else {
                            Icons.Outlined.VisibilityOff
                        },
                        contentDescription = if (passwordVisible) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        },
                        tint = LoginColors.Subtitle,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = LoginColors.Input,
            unfocusedContainerColor = LoginColors.Input,
            disabledContainerColor = LoginColors.Input,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = LoginColors.Title,
            unfocusedTextColor = LoginColors.Title,
            cursorColor = LoginColors.Brand
        )
    )
}

@Composable
private fun PrimaryLoginButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .alpha(if (enabled) 1f else 0.65f)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = LoginColors.Brand.copy(alpha = 0.25f),
                spotColor = LoginColors.Brand.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = LoginColors.Brand,
            contentColor = LoginColors.White,
            disabledContainerColor = LoginColors.Brand,
            disabledContentColor = LoginColors.White
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GoogleLoginButton(
    loading: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .alpha(if (loading) 0.65f else 1f)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clickable(enabled = !loading) {
                onClick()
            },
        shape = RoundedCornerShape(12.dp),
        color = LoginColors.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    color = Color(0xFF4285F4),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = if (loading) "Conectando" else "Continuar con Google",
                color = LoginColors.Title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RegisterText(
    onRegisterClick: () -> Unit
) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(color = LoginColors.Subtitle)) {
                append("¿No tienes una cuenta? ")
            }
            withStyle(
                style = SpanStyle(
                    color = LoginColors.Brand,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("Regístrate")
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.clickable { onRegisterClick() }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginScreenPreview() {
    AppAhorraPeTheme {
        LoginScreen()
    }
}