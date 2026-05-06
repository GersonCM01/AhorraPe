package com.gerson.appahorrape.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLow
import com.gerson.appahorrape.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

private enum class UpdateDialogState {
    NONE,
    LOADING,
    SUCCESS,
    ERROR
}

@Composable
fun MyDataScreen(
    onBackClick: () -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {}
) {
    val authViewModel: AuthViewModel = viewModel()

    val displayName by authViewModel.displayName.collectAsState()
    val emailFromDb by authViewModel.email.collectAsState()
    val phoneFromDb by authViewModel.phone.collectAsState()
    val loading by authViewModel.loading.collectAsState()
    val error by authViewModel.error.collectAsState()
    val successMessage by authViewModel.successMessage.collectAsState()

    var fullName by rememberSaveable { mutableStateOf("") }
    var dialogState by rememberSaveable { mutableStateOf(UpdateDialogState.NONE) }

    LaunchedEffect(Unit) {
        authViewModel.loadCurrentUserProfile()
    }

    LaunchedEffect(displayName) {
        fullName = displayName.ifBlank { "Usuario" }
    }

    LaunchedEffect(successMessage, error) {
        if (dialogState == UpdateDialogState.LOADING) {
            when {
                !successMessage.isNullOrBlank() -> {
                    delay(2000)
                    dialogState = UpdateDialogState.SUCCESS
                }

                !error.isNullOrBlank() -> {
                    delay(2000)
                    dialogState = UpdateDialogState.ERROR
                }
            }
        }
    }

    LaunchedEffect(dialogState) {
        when (dialogState) {
            UpdateDialogState.SUCCESS -> {
                delay(1000)
                dialogState = UpdateDialogState.NONE
                authViewModel.clearSuccessMessage()
                authViewModel.loadCurrentUserProfile()
            }

            UpdateDialogState.ERROR -> {
                delay(1000)
                dialogState = UpdateDialogState.NONE
                authViewModel.clearError()
            }

            else -> Unit
        }
    }

    when (dialogState) {
        UpdateDialogState.LOADING -> {
            UpdateStatusDialog(
                state = UpdateDialogState.LOADING
            )
        }

        UpdateDialogState.SUCCESS -> {
            UpdateStatusDialog(
                state = UpdateDialogState.SUCCESS
            )
        }

        UpdateDialogState.ERROR -> {
            UpdateStatusDialog(
                state = UpdateDialogState.ERROR
            )
        }

        UpdateDialogState.NONE -> Unit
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MyDataTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(26.dp))

            AvatarOnlyIcon()

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Mis Datos",
                color = OnSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Actualiza tu información personal",
                color = OnSurfaceVariant,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            FormLabel("Nombre Completo")
            MyDataTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    authViewModel.clearError()
                    authViewModel.clearSuccessMessage()
                },
                trailingIconRes = R.drawable.ic_person_24,
                readOnly = false
            )

            Spacer(modifier = Modifier.height(20.dp))

            FormLabel("Email")
            MyDataTextField(
                value = emailFromDb.ifBlank { "No se encuentra correo" },
                onValueChange = {},
                trailingIconRes = R.drawable.ic_email_24,
                readOnly = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            FormLabel("Teléfono")
            MyDataTextField(
                value = phoneFromDb.ifBlank { "No se encuentra celular" },
                onValueChange = {},
                trailingIconRes = R.drawable.ic_phone_24,
                readOnly = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    authViewModel.clearError()
                    authViewModel.clearSuccessMessage()
                    dialogState = UpdateDialogState.LOADING
                    authViewModel.updateFullName(fullName)
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(if (loading) 0.65f else 1f)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = Primary.copy(alpha = 0.22f),
                        spotColor = Primary.copy(alpha = 0.22f)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White,
                    disabledContainerColor = Primary,
                    disabledContentColor = Color.White
                )
            ) {
                Text(
                    text = if (loading) "Guardando..." else "Guardar Cambios",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MyDataTopBar(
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

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "Mis Datos",
            color = Primary,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun AvatarOnlyIcon() {
    Box(
        modifier = Modifier
            .size(92.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = Primary,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_person_24),
            contentDescription = "Usuario",
            tint = Primary,
            modifier = Modifier.size(42.dp)
        )
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = OnSurface,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 2.dp, bottom = 8.dp)
    )
}

@Composable
private fun MyDataTextField(
    value: String,
    onValueChange: (String) -> Unit,
    trailingIconRes: Int,
    readOnly: Boolean
) {
    val fieldBackground = if (readOnly) {
        SurfaceContainerLow.copy(alpha = 0.78f)
    } else {
        SurfaceContainerHigh
    }

    val textColor = if (readOnly) {
        OnSurfaceVariant.copy(alpha = 0.82f)
    } else {
        OnSurface
    }

    val iconColor = if (readOnly) {
        OnSurfaceVariant.copy(alpha = 0.55f)
    } else {
        OnSurfaceVariant.copy(alpha = 0.65f)
    }

    TextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp)),
        singleLine = true,
        trailingIcon = {
            Icon(
                painter = painterResource(id = trailingIconRes),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = fieldBackground,
            unfocusedContainerColor = fieldBackground,
            disabledContainerColor = fieldBackground,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            cursorColor = Primary
        ),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 15.sp,
            color = textColor
        )
    )
}

@Composable
private fun UpdateStatusDialog(
    state: UpdateDialogState
) {
    val isLoading = state == UpdateDialogState.LOADING
    val isSuccess = state == UpdateDialogState.SUCCESS
    val isError = state == UpdateDialogState.ERROR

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
        isSuccess -> "Datos actualizados"
        isError -> "Ups, se encontró un error"
        else -> "Estamos cambiando tus datos"
    }

    val description = when {
        isSuccess -> "Sus datos han sido actualizados correctamente"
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
                                contentDescription = "Datos actualizados",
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
private fun MyDataScreenPreview() {
    AppAhorraPeTheme {
        MyDataScreen()
    }
}