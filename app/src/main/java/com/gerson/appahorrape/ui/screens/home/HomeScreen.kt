package com.gerson.appahorrape.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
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
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest

@Composable
fun HomeScreen() {
    var searchText by rememberSaveable { mutableStateOf("") }

    val recentSearches = remember {
        listOf("Aji-no-men de pollo", "Leche Entera", "Papel Higiénico")
    }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Search.route,
                onItemClick = { _ ->
                    // ACA SE COLOCA LA NAVEGACION DEL BOTTOM NAV
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            HomeTopBar()

            Spacer(modifier = Modifier.height(24.dp))

            HeroTitle()

            Spacer(modifier = Modifier.height(26.dp))

            SearchBox(
                value = searchText,
                onValueChange = { searchText = it }
            )

            Spacer(modifier = Modifier.height(28.dp))

            SectionTitle("Explorar Categorías")

            Spacer(modifier = Modifier.height(14.dp))

            CategoriesGrid()

            Spacer(modifier = Modifier.height(28.dp))

            RecentSearchesSection(recentSearches)

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HomeTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "☰",
            color = Primary,
            fontSize = 22.sp,
            modifier = Modifier.padding(end = 14.dp)
        )

        Text(
            text = "AhorraPe",
            color = Primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = SurfaceContainerLowest,
                    shape = CircleShape
                )
                .shadow(2.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = Primary.copy(alpha = 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👤",
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun HeroTitle() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "¿Qué\nbuscas",
            color = OnSurface,
            fontSize = 58.sp,
            lineHeight = 58.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "hoy?",
            color = Primary,
            fontSize = 58.sp,
            lineHeight = 58.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SearchBox(
    value: String,
    onValueChange: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = "Busca productos, marcas...",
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

        Button(
            onClick = {},
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .height(46.dp)
                .shadow(10.dp, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary
            )
        ) {
            Text(
                text = "Buscar",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = OnSurface,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun CategoriesGrid() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryCard(
            title = "Frutas &\nVerduras",
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            background = Color(0xFFEEDFF6),
            accent = Primary.copy(alpha = 0.10f),
            badge = "🍴"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryCard(
                title = "Mascotas",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                background = Color(0xFFD8F1FA),
                accent = Color(0xFF00647A).copy(alpha = 0.10f),
                badge = "🐾"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallCategoryCard(
                    title = "BEBIDAS",
                    modifier = Modifier.weight(1f),
                    background = Color(0xFFF1DDF2),
                    badge = "🥤"
                )

                SmallCategoryCard(
                    title = "→",
                    modifier = Modifier.weight(1f),
                    background = Color(0xFFE4E5E8),
                    badge = ""
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    modifier: Modifier,
    background: Color,
    accent: Color,
    badge: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                color = OnSurface,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold
            )

            if (badge.isNotEmpty()) {
                Text(
                    text = badge,
                    modifier = Modifier.align(Alignment.BottomEnd),
                    fontSize = 44.sp,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun SmallCategoryCard(
    title: String,
    modifier: Modifier,
    background: Color,
    badge: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (badge.isNotEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = badge,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        color = Primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = title,
                    color = OnSurfaceVariant,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentSearchesSection(items: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle("Búsquedas Recientes")
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Borrar",
            color = OnSurfaceVariant,
            fontSize = 14.sp
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items.forEach { item ->
            SearchChip(text = item)
        }
    }
}

@Composable
private fun SearchChip(text: String) {
    Surface(
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(999.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "◔",
                color = Primary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = text,
                color = OnSurface,
                fontSize = 14.sp,
                modifier = Modifier.widthIn(max = 170.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "×",
                color = OnSurfaceVariant.copy(alpha = 0.65f),
                fontSize = 12.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    AppAhorraPeTheme {
        HomeScreen()
    }
}