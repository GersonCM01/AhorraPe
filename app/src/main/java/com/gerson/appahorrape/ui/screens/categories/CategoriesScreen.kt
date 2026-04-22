package com.gerson.appahorrape.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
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

data class CategoryUi(
    val title: String,
    val background: Color,
    val badgeText: String = "",
    val useDrinkIcon: Boolean = false,
    val iconTint: Color = OnSurfaceVariant.copy(alpha = 0.18f)
)

@Composable
fun CategoriesScreen(
    onBackClick: () -> Unit = {}
) {
    var searchText by rememberSaveable { mutableStateOf("") }

    val categories = remember {
        listOf(
            CategoryUi(
                title = "Frutas &\nVerduras",
                background = Color(0xFFEEDFF6),
                badgeText = "🍎"
            ),
            CategoryUi(
                title = "Mascotas",
                background = Color(0xFFD8F1FA),
                badgeText = "🐾",
                iconTint = Color(0xFF8EC5E8).copy(alpha = 0.35f)
            ),
            CategoryUi(
                title = "Bebidas",
                background = Color(0xFFF1DDF2),
                useDrinkIcon = true,
                iconTint = Primary.copy(alpha = 0.22f)
            ),
            CategoryUi(
                title = "Lácteos",
                background = Color(0xFFD8F1FA),
                badgeText = "🥛"
            ),
            CategoryUi(
                title = "Limpieza",
                background = Color(0xFFE9DDF8),
                badgeText = "🧴"
            ),
            CategoryUi(
                title = "Cuidado\nPersonal",
                background = Color(0xFFF1DDF2),
                badgeText = "🧼"
            ),
            CategoryUi(
                title = "Panadería",
                background = Color(0xFFF6E7CF),
                badgeText = "🥖"
            ),
            CategoryUi(
                title = "Carnes &\nEmbutidos",
                background = Color(0xFFF3E6E6),
                badgeText = "🥩"
            ),
            CategoryUi(
                title = "Snacks",
                background = Color(0xFFF3F0D9),
                badgeText = "🍪"
            ),
            CategoryUi(
                title = "Congelados",
                background = Color(0xFFE3EBF9),
                badgeText = "❄️"
            )
        )
    }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Search.route,
                onItemClick = { _ ->
                    // luego aquí pondrás navegación real
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            CategoriesTopBar(
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            TextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        text = "Busca categorías o productos...",
                        color = OnSurfaceVariant.copy(alpha = 0.55f)
                    )
                },
                leadingIcon = {
                    Text(
                        text = "⌕",
                        color = OnSurfaceVariant.copy(alpha = 0.70f),
                        fontSize = 18.sp
                    )
                },
                singleLine = true,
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

            Spacer(modifier = Modifier.height(18.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(categories) { category ->
                    CategoryGridCard(category)
                }
            }
        }
    }
}

@Composable
private fun CategoriesTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp),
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
            text = "Categorías",
            color = OnSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryGridCard(category: CategoryUi) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(122.dp),
        shape = RoundedCornerShape(22.dp),
        color = category.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Text(
                text = category.title,
                color = OnSurface,
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopStart)
            )

            if (category.useDrinkIcon) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_drink_24),
                    contentDescription = category.title,
                    tint = category.iconTint,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .alpha(0.35f)
                )
            } else {
                Text(
                    text = category.badgeText,
                    fontSize = 34.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .alpha(0.35f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CategoriesScreenPreview() {
    AppAhorraPeTheme {
        CategoriesScreen()
    }
}