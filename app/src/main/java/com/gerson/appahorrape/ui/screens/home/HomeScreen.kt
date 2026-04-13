package com.gerson.appahorrape.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.appahorrape.ui.theme.EggplantText
import com.gerson.appahorrape.ui.theme.ElectricLime
import com.gerson.appahorrape.ui.theme.PurplePrimary
import com.gerson.appahorrape.ui.theme.SurfaceLow

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp) // Margen amplio
    ) {
        // 1. ESPACIADO SUPERIOR
        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "DISPONIBLE",
            style = MaterialTheme.typography.labelMedium,
            color = EggplantText.copy(alpha = 0.5f)
        )

        // 2. IMPACT ANCHOR
        Text(
            text = "S/ 1,250.00",
            style = MaterialTheme.typography.displayLarge,
            color = EggplantText,
            lineHeight = 56.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        // 3. SECCIÓN DE MOVIMIENTOS
        Text(
            text = "ACTIVIDAD RECIENTE",
            style = MaterialTheme.typography.labelMedium,
            color = EggplantText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Contenedor tallado en el fondo
        Surface(
            color = SurfaceLow,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                MovimientoRow("Cena UTP", "- S/ 12.00", true)
                Spacer(modifier = Modifier.height(20.dp))
                MovimientoRow("Proyecto Freelance", "+ S/ 500.00", false)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 4. BOTÓN HERO
        Surface(
            color = PurplePrimary,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NUEVO MOVIMIENTO",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MovimientoRow(nombre: String, monto: String, esGasto: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = nombre, color = EggplantText, fontWeight = FontWeight.Medium)
        Text(
            text = monto,
            color = if (esGasto) EggplantText else ElectricLime,
            fontWeight = FontWeight.Bold
        )
    }
}