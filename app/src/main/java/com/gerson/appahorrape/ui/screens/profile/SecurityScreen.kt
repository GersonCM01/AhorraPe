package com.gerson.appahorrape.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gerson.appahorrape.R
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnPrimary
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import com.gerson.appahorrape.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

private enum class PasswordDialogState {
    NONE,
    LOADING,
    SUCCESS,
    ERROR
}

@Composable
fun SecurityScreen(
    onBackClick: () -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {},
    onPasswordChanged: () -> Unit = {}
) {
    val authViewModel: AuthViewModel = viewModel()

    val isPasswordUser by authViewModel.isPasswordUser.collectAsState()
    val securityLoaded by authViewModel.securityLoaded.collectAsState()
    val loading by authViewModel.loading.collectAsState()
    val error by authViewModel.error.collectAsState()
    val successMessage by authViewModel.successMessage.collectAsState()
    val passwordChangedSuccess by authViewModel.passwordChangedSuccess.collectAsState()

    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var currentVisible by rememberSaveable { mutableStateOf(false) }
    var newVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    var dialogState by rememberSaveable { mutableStateOf(PasswordDialogState.NONE) }

    LaunchedEffect(Unit) {
        authViewModel.loadSecurityAvailability()
    }

    LaunchedEffect(successMessage, error, passwordChangedSuccess) {
        if (dialogState == PasswordDialogState.LOADING) {
            when {
                passwordChangedSuccess || !successMessage.isNullOrBlank() -> {
                    delay(2000)
                    dialogState = PasswordDialogState.SUCCESS
                }

                !error.isNullOrBlank() -> {
                    delay(2000)
                    dialogState = PasswordDialogState.ERROR
                }
            }
        }
    }

    LaunchedEffect(dialogState) {
        when (dialogState) {
            PasswordDialogState.SUCCESS -> {
                delay(1000)
                dialogState = PasswordDialogState.NONE
                authViewModel.clearSuccessMessage()
                authViewModel.resetPasswordChangeState()
                onPasswordChanged()
            }

            PasswordDialogState.ERROR -> {
                delay(1200)
                dialogState = PasswordDialogState.NONE
                authViewModel.clearError()
            }

            else -> Unit
        }
    }

    when (dialogState) {
        PasswordDialogState.LOADING -> {
            PasswordStatusDialog(
                state = PasswordDialogState.LOADING
            )
        }

        PasswordDialogState.SUCCESS -> {
            PasswordStatusDialog(
                state = PasswordDialogState.SUCCESS
            )
        }

        PasswordDialogState.ERROR -> {
            PasswordStatusDialog(
                state = PasswordDialogState.ERROR
            )
        }

        PasswordDialogState.NONE -> Unit
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Profile.route,
                onItemClick = onBottomItemClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            SecurityTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Seguridad",
                color = OnSurface,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Protege tu cuenta y gestiona tus accesos para mantener tus ahorros a salvo.",
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(26.dp))

            when {
                !securityLoaded -> {
                    LoadingSecurityCard()
                }

                isPasswordUser -> {
                    ChangePasswordCard(
                        currentPassword = currentPassword,
                        newPassword = newPassword,
                        confirmPassword = confirmPassword,
                        currentVisible = currentVisible,
                        newVisible = newVisible,
                        confirmVisible = confirmVisible,
                        loading = loading,
                        onCurrentPasswordChange = {
                            currentPassword = it
                            authViewModel.clearError()
                        },
                        onNewPasswordChange = {
                            newPassword = it.take(16)
                            authViewModel.clearError()
                        },
                        onConfirmPasswordChange = {
                            confirmPassword = it.take(16)
                            authViewModel.clearError()
                        },
                        onCurrentVisibleClick = {
                            currentVisible = !currentVisible
                        },
                        onNewVisibleClick = {
                            newVisible = !newVisible
                        },
                        onConfirmVisibleClick = {
                            confirmVisible = !confirmVisible
                        },
                        onUpdateClick = {
                            authViewModel.clearError()
                            authViewModel.clearSuccessMessage()
                            dialogState = PasswordDialogState.LOADING

                            authViewModel.updatePassword(
                                currentPassword = currentPassword,
                                newPassword = newPassword,
                                confirmPassword = confirmPassword
                            )
                        }
                    )
                }

                else -> {
                    GoogleAccountSecurityNotice()
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SecurityTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Volver",
            tint = Primary,
            modifier = Modifier
                .size(22.dp)
                .clickable { onBackClick() }
        )

        Spacer(modifier = Modifier.size(10.dp))

        Text(
            text = "Seguridad",
            color = Primary,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun LoadingSecurityCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = Primary,
                strokeWidth = 4.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Verificando tu tipo de cuenta...",
                color = OnSurfaceVariant,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun ChangePasswordCard(
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    currentVisible: Boolean,
    newVisible: Boolean,
    confirmVisible: Boolean,
    loading: Boolean,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onCurrentVisibleClick: () -> Unit,
    onNewVisibleClick: () -> Unit,
    onConfirmVisibleClick: () -> Unit,
    onUpdateClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 26.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Primary.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_padlock_24),
                        contentDescription = "Cambiar contraseña",
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.size(14.dp))

                Text(
                    text = "Cambiar Contraseña",
                    color = OnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            PasswordLabel("Contraseña actual")
            PasswordTextField(
                value = currentPassword,
                onValueChange = onCurrentPasswordChange,
                visible = currentVisible,
                onVisibilityClick = onCurrentVisibleClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            PasswordLabel("Nueva contraseña")
            PasswordTextField(
                value = newPassword,
                onValueChange = onNewPasswordChange,
                visible = newVisible,
                onVisibilityClick = onNewVisibleClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            PasswordLabel("Confirmar contraseña")
            PasswordTextField(
                value = confirmPassword,
                onValueChange = onConfirmPasswordChange,
                visible = confirmVisible,
                onVisibilityClick = onConfirmVisibleClick
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Mínimo 6 y máximo 16 caracteres",
                color = OnSurfaceVariant,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = onUpdateClick,
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(if (loading) 0.65f else 1f)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = Primary.copy(alpha = 0.24f),
                        spotColor = Primary.copy(alpha = 0.24f)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary,
                    disabledContainerColor = Primary,
                    disabledContentColor = OnPrimary
                )
            ) {
                Text(
                    text = if (loading) "Actualizando..." else "Actualizar Contraseña",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PasswordLabel(text: String) {
    Text(
        text = text,
        color = OnSurface,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onVisibilityClick: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp)),
        singleLine = true,
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(
                onClick = onVisibilityClick
            ) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Outlined.Visibility
                    } else {
                        Icons.Outlined.VisibilityOff
                    },
                    contentDescription = if (visible) {
                        "Ocultar contraseña"
                    } else {
                        "Mostrar contraseña"
                    },
                    tint = OnSurfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SurfaceContainerHigh,
            unfocusedContainerColor = SurfaceContainerHigh,
            disabledContainerColor = SurfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = OnSurface,
            unfocusedTextColor = OnSurface,
            cursorColor = Primary
        )
    )
}

@Composable
private fun GoogleAccountSecurityNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    color = Color(0xFF4285F4),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Cuenta conectada con Google",
                color = OnSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "El cambio de contraseña no está disponible para cuentas que iniciaron sesión con Google.",
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PasswordStatusDialog(
    state: PasswordDialogState
) {
    val isLoading = state == PasswordDialogState.LOADING
    val isSuccess = state == PasswordDialogState.SUCCESS
    val isError = state == PasswordDialogState.ERROR

    val iconBackground = when {
        isSuccess -> Color(0xFF22C55E).copy(alpha = 0.12f)
        isError -> Color(0xFFE9426A).copy(alpha = 0.12f)
        else -> Primary.copy(alpha = 0.10f)
    }

    val iconColor = when {
        isSuccess -> Color(0xFF22C55E)
        isError -> Color(0xFFE9426A)
        else -> Primary
    }

    val title = when {
        isSuccess -> "Contraseña actualizada"
        isError -> "Ups, se encontró un error"
        else -> "Estamos actualizando tu contraseña"
    }

    val description = when {
        isSuccess -> "Ahora inicia sesión con tus nuevas credenciales"
        isError -> "Los datos no se pudieron actualizar"
        else -> "Espera un momento"
    }

    Dialog(
        onDismissRequest = {}
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> {
                            CircularProgressIndicator(
                                color = Primary,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        isSuccess -> {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_24),
                                contentDescription = "Contraseña actualizada",
                                tint = iconColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        isError -> {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cancel_24),
                                contentDescription = "Error al actualizar",
                                tint = iconColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = title,
                    color = OnSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = description,
                    color = OnSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SecurityScreenPreview() {
    AppAhorraPeTheme {
        SecurityScreen()
    }
}