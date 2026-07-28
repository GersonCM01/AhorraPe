package com.gerson.appahorrape.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gerson.appahorrape.R
import com.gerson.appahorrape.data.model.HomeCategoryShortcut
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BrandLogo
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnPrimary
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import com.gerson.appahorrape.utils.LocationHelper
import com.gerson.appahorrape.utils.UserCoordinates
import com.gerson.appahorrape.viewmodel.SearchViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    resetSearchKey: Int = 0,
    onArrowClick: () -> Unit = {},
    onCategoryClick: (HomeCategoryShortcut) -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {},
    onSearchResults: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    searchViewModel: SearchViewModel = viewModel()
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var pendingNavigation by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val loading by searchViewModel.loading.collectAsState()
    val results by searchViewModel.results.collectAsState()
    val message by searchViewModel.message.collectAsState()

    LaunchedEffect(resetSearchKey) {
        if (resetSearchKey > 0) {
            searchText = ""
            pendingNavigation = false
            searchViewModel.clearMessage()
            searchViewModel.clearResults()
        }
    }

    LaunchedEffect(results) {
        if (pendingNavigation && results.isNotEmpty()) {
            pendingNavigation = false
            onSearchResults()
        }
    }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            pendingNavigation = false
        }
    }

    if (!message.isNullOrBlank()) {
        SearchUnavailableDialog(
            message = message ?: "",
            onDismiss = {
                searchViewModel.clearMessage()
            }
        )
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Search.route,
                onItemClick = onBottomItemClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            HomeTopBar(
                onProfileClick = onProfileClick
            )

            Spacer16()

            HeroTitle()

            Spacer28()

            SearchBox(
                value = searchText,
                loading = loading,
                onValueChange = {
                    searchText = it
                    searchViewModel.clearMessage()
                },
                onSearchClick = {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()

                    scope.launch {
                        if (searchText.trim().isEmpty()) {
                            searchViewModel.clearResults()
                            searchViewModel.clearMessage()
                            return@launch
                        }

                        val location = LocationHelper.getCurrentLocationOrNull(context)

                        if (location == null) {
                            pendingNavigation = false
                            searchViewModel.showLocationUnavailableMessage()
                            return@launch
                        }

                        pendingNavigation = true

                        searchViewModel.searchProductNearby(
                            query = searchText,
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    }
                }
            )

            Spacer32()

            SectionTitle("Explorar Categorías")

            Spacer12()

            CategoriesGrid(
                onArrowClick = onArrowClick,
                onCategoryClick = onCategoryClick
            )

            Spacer24()
        }
    }
}

@Composable
private fun SearchUnavailableDialog(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .background(
                        color = Primary.copy(alpha = 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search_24),
                    contentDescription = "Producto no encontrado",
                    tint = Primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        title = {
            Text(
                text = "Producto no disponible",
                color = OnSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = message,
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Entendido",
                    color = Primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun HomeTopBar(
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandLogo(
            modifier = Modifier
                .width(152.dp)
                .height(38.dp)
        )

        Box(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .clickable { onProfileClick() }
                .background(
                    color = SurfaceContainerLowest,
                    shape = CircleShape
                )
                .border(
                    width = 2.dp,
                    color = Primary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_person_24),
                contentDescription = "Perfil",
                tint = Primary,
                modifier = Modifier.size(25.dp)
            )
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
            fontSize = 54.sp,
            lineHeight = 54.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "hoy?",
            color = Primary,
            fontSize = 54.sp,
            lineHeight = 54.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SearchBox(
    value: String,
    loading: Boolean,
    onValueChange: (String) -> Unit,
    onSearchClick: () -> Unit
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
                    text = "Busca tu producto.",
                    color = OnSurfaceVariant.copy(alpha = 0.55f)
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search_24),
                    contentDescription = "Buscar",
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(25.dp)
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
            onClick = onSearchClick,
            enabled = !loading,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .height(44.dp)
                .alpha(if (loading) 0.65f else 1f)
                .shadow(8.dp, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = OnPrimary,
                disabledContainerColor = Primary,
                disabledContentColor = OnPrimary
            )
        ) {
            Text(
                text = if (loading) "..." else "Buscar",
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
private fun CategoriesGrid(
    onArrowClick: () -> Unit,
    onCategoryClick: (HomeCategoryShortcut) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryCardLarge(
            title = "Frutas y\nVerduras",
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            background = Color(0xFFEEDFF6),
            badge = "🍎",
            badgeColor = Color(0xFFFF6B6B).copy(alpha = 0.28f),
            onClick = {
                onCategoryClick(HomeCategoryShortcut.FRUITS_AND_VEGETABLES)
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryCardLarge(
                title = "Mascotas",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                background = Color(0xFFD8F1FA),
                badge = "🐾",
                badgeColor = Color(0xFF4A90E2).copy(alpha = 0.28f),
                onClick = {
                    onCategoryClick(HomeCategoryShortcut.PETS)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DrinksCard(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onCategoryClick(HomeCategoryShortcut.DRINKS)
                    }
                )

                ArrowCard(
                    modifier = Modifier.weight(1f),
                    onClick = onArrowClick
                )
            }
        }
    }
}

@Composable
private fun CategoryCardLarge(
    title: String,
    modifier: Modifier,
    background: Color,
    badge: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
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

            Text(
                text = badge,
                modifier = Modifier.align(Alignment.BottomEnd),
                fontSize = 40.sp,
                color = badgeColor
            )
        }
    }
}

@Composable
private fun DrinksCard(
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        color = Color(0xFFF1DDF2)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_drink_24),
                contentDescription = "Bebidas",
                tint = Primary.copy(alpha = 0.28f),
                modifier = Modifier.size(34.dp)
            )

            Text(
                text = "Bebidas",
                color = OnSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun ArrowCard(
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        color = Color(0xFFE4E5E8)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "➜",
                color = OnSurfaceVariant,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun Spacer12() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
    )
}

@Composable
private fun Spacer16() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
    )
}

@Composable
private fun Spacer24() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    )
}

@Composable
private fun Spacer28() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
    )
}

@Composable
private fun Spacer32() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
        .height(32.dp)
    )
}
