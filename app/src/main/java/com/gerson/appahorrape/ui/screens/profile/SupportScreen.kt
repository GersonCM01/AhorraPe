package com.gerson.appahorrape.ui.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.appahorrape.R
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest

data class SupportCategoryUi(
    val title: String,
    val subtitle: String,
    val iconRes: Int? = null,
    val iconText: String? = null,
    val iconTint: Color,
    val iconBackground: Color
)

@Composable
fun SupportScreen(
    onBackClick: () -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {}
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    val categories = listOf(
        SupportCategoryUi(
            title = "Cómo funciona",
            subtitle = "Descubre todo sobre AhorraPe",
            iconRes = R.drawable.ic_information_24,
            iconTint = Primary,
            iconBackground = Primary.copy(alpha = 0.06f)
        ),
        SupportCategoryUi(
            title = "Problemas con el Mapa",
            subtitle = "Errores de ubicación o carga",
            iconRes = R.drawable.ic_map_24,
            iconTint = Color(0xFF00647A),
            iconBackground = Color(0xFF1CD5FF).copy(alpha = 0.07f)
        ),
        SupportCategoryUi(
            title = "Precios Incorrectos",
            subtitle = "Reportar inconsistencias",
            iconText = "$",
            iconTint = Color(0xFFA400A4),
            iconBackground = Color(0xFFFF81F5).copy(alpha = 0.08f)
        )
    )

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
            SupportTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(22.dp))

            SupportSearchBar(
                value = searchText,
                onValueChange = { searchText = it }
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "CATEGORÍAS",
                color = OnSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                categories.forEach { item ->
                    SupportCategoryCard(
                        item = item,
                        onClick = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            NeedHelpCard(
                onWhatsAppClick = {
                    val message = Uri.encode("Buenos días, tengo un problema con la app")
                    val url = "https://wa.me/51918663743?text=$message"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                onEmailClick = {
                    val subject = Uri.encode("Problema con AhorraPe")
                    val body = Uri.encode("Buenos días, tengo un problema con la app")
                    val emailUri = Uri.parse(
                        "mailto:gerson.condori.17@gmail.com?subject=$subject&body=$body"
                    )
                    val intent = Intent(Intent.ACTION_SENDTO, emailUri)
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}

@Composable
private fun SupportTopBar(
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

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Ayuda y Soporte",
            color = Primary,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SupportSearchBar(
    value: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        placeholder = {
            Text(
                text = "¿Cómo podemos ayudarte?",
                color = OnSurfaceVariant.copy(alpha = 0.55f),
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_24),
                contentDescription = "Buscar",
                tint = OnSurfaceVariant.copy(alpha = 0.60f),
                modifier = Modifier.size(20.dp)
            )
        },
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
private fun SupportCategoryCard(
    item: SupportCategoryUi,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = Color(0xFFEDEFF1)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.iconBackground),
                contentAlignment = Alignment.Center
            ) {
                when {
                    item.iconRes != null -> {
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = item.title,
                            tint = item.iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    item.iconText != null -> {
                        Text(
                            text = item.iconText,
                            color = item.iconTint,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = item.subtitle,
                    color = OnSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "›",
                color = OnSurfaceVariant.copy(alpha = 0.75f),
                fontSize = 24.sp
            )
        }
    }
}

@Composable
private fun NeedHelpCard(
    onWhatsAppClick: () -> Unit,
    onEmailClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF1F3F4),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Text(
                text = "¿Aún necesitas ayuda?",
                color = OnSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Nuestro equipo de soporte está disponible\nde 8:00 AM a 8:00 PM.",
                color = OnSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ContactCard(
                    title = "WhatsApp",
                    iconPainterRes = R.drawable.ic_whatsapp_24,
                    iconColor = Color(0xFF20C76A),
                    iconBackground = Color(0xFF20C76A).copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f),
                    onClick = onWhatsAppClick
                )

                ContactCard(
                    title = "Email",
                    iconPainterRes = R.drawable.ic_email_24,
                    iconColor = Color(0xFF4A90E2),
                    iconBackground = Color(0xFF4A90E2).copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f),
                    onClick = onEmailClick
                )
            }
        }
    }
}

@Composable
private fun ContactCard(
    title: String,
    iconColor: Color,
    iconBackground: Color,
    modifier: Modifier,
    iconPainterRes: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(88.dp)
            .clickable { onClick() },
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 0.dp,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = Color(0xFFEDEFF1)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconPainterRes),
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = title,
                color = OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SupportScreenPreview() {
    AppAhorraPeTheme {
        SupportScreen()
    }
}