package com.gerson.appahorrape.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.theme.AppAhorraPeTheme
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnPrimary
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {}
) {
    var priceDropsEnabled by rememberSaveable { mutableStateOf(true) }
    var nearbyStoresEnabled by rememberSaveable { mutableStateOf(true) }
    var remindersEnabled by rememberSaveable { mutableStateOf(true) }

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
            NotificationsTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "CENTRO DE ALERTAS",
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Primary.copy(alpha = 0.10f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Gestiona tu momentum\nde ahorro",
                color = OnSurface,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Recibe avisos instantáneos cuando tus productos favoritos bajen de precio o existan nuevas tiendas cerca.",
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            NotificationOptionCard(
                iconText = "⌁",
                title = "Bajas de Precio",
                subtitle = "Alertas inmediatas sobre descuentos",
                iconBackground = Primary.copy(alpha = 0.10f),
                iconColor = Primary,
                checked = priceDropsEnabled,
                onCheckedChange = { priceDropsEnabled = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            NotificationOptionCard(
                iconText = "▣",
                title = "Nuevas Tiendas Cercanas",
                subtitle = "Nuevos puntos de venta en tu zona",
                iconBackground = Color(0xFF1CD5FF).copy(alpha = 0.12f),
                iconColor = Color(0xFF00647A),
                checked = nearbyStoresEnabled,
                onCheckedChange = { nearbyStoresEnabled = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            NotificationOptionCard(
                iconText = "♟",
                title = "Recordatorios",
                subtitle = "Avisos de tus listas de compra",
                iconBackground = Primary.copy(alpha = 0.10f),
                iconColor = Primary,
                checked = remindersEnabled,
                onCheckedChange = { remindersEnabled = it }
            )

            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}

@Composable
private fun NotificationsTopBar(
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

        Spacer(modifier = Modifier.size(12.dp))

        Text(
            text = "Notificaciones",
            color = OnSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "◎",
                color = OnSurfaceVariant,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NotificationOptionCard(
    iconText: String,
    title: String,
    subtitle: String,
    iconBackground: Color,
    iconColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            },
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = Color(0xFFEDEFF1)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconText,
                    color = iconColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.size(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = subtitle,
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimary,
                    checkedTrackColor = Primary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFD7DBDE),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NotificationsScreenPreview() {
    AppAhorraPeTheme {
        NotificationsScreen()
    }
}