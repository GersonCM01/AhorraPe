package com.gerson.appahorrape.ui.screens.categories

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gerson.appahorrape.R
import com.gerson.appahorrape.data.model.HomeCategoryShortcut
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import com.gerson.appahorrape.utils.LocationHelper
import com.gerson.appahorrape.viewmodel.CategoriesSearchViewModel
import com.gerson.appahorrape.viewmodel.CategoryProductItem
import kotlinx.coroutines.delay

data class CategoryUi(
    val category: HomeCategoryShortcut,
    val title: String,
    val background: androidx.compose.ui.graphics.Color,
    val badgeText: String = "",
    val useDrinkIcon: Boolean = false,
    val iconTint: androidx.compose.ui.graphics.Color = OnSurfaceVariant.copy(alpha = 0.18f)
)

@Composable
fun CategoriesScreen(
    onBackClick: () -> Unit = {},
    onCategoryClick: (HomeCategoryShortcut) -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {},
    searchViewModel: CategoriesSearchViewModel = viewModel()
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val searchState by searchViewModel.uiState.collectAsState()

    val categories = remember {
        listOf(
            CategoryUi(
                category = HomeCategoryShortcut.FRUITS_AND_VEGETABLES,
                title = "Frutas y\nVerduras",
                background = androidx.compose.ui.graphics.Color(0xFFEEDFF6),
                badgeText = "🍎"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.PETS,
                title = "Mascotas",
                background = androidx.compose.ui.graphics.Color(0xFFD8F1FA),
                badgeText = "🐾",
                iconTint = androidx.compose.ui.graphics.Color(0xFF8EC5E8).copy(alpha = 0.35f)
            ),
            CategoryUi(
                category = HomeCategoryShortcut.DRINKS,
                title = "Bebidas",
                background = androidx.compose.ui.graphics.Color(0xFFF1DDF2),
                useDrinkIcon = true,
                iconTint = Primary.copy(alpha = 0.22f)
            ),
            CategoryUi(
                category = HomeCategoryShortcut.DAIRY,
                title = "Lacteos",
                background = androidx.compose.ui.graphics.Color(0xFFD8F1FA),
                badgeText = "🥛"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.CLEANING,
                title = "Limpieza",
                background = androidx.compose.ui.graphics.Color(0xFFE9DDF8),
                badgeText = "🧴"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.PERSONAL_CARE,
                title = "Cuidado\nPersonal",
                background = androidx.compose.ui.graphics.Color(0xFFF1DDF2),
                badgeText = "🧼"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.BAKERY,
                title = "Panaderia",
                background = androidx.compose.ui.graphics.Color(0xFFF6E7CF),
                badgeText = "🥖"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.MEATS,
                title = "Carnes y\nEmbutidos",
                background = androidx.compose.ui.graphics.Color(0xFFF3E6E6),
                badgeText = "🥩"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.SNACKS,
                title = "Snacks",
                background = androidx.compose.ui.graphics.Color(0xFFF3F0D9),
                badgeText = "🍪"
            ),
            CategoryUi(
                category = HomeCategoryShortcut.FROZEN,
                title = "Congelados",
                background = androidx.compose.ui.graphics.Color(0xFFE3EBF9),
                badgeText = "❄️"
            )
        )
    }

    val cleanSearch = searchText.trim()
    val filteredCategories = remember(cleanSearch, categories) {
        if (cleanSearch.isBlank()) {
            categories
        } else {
            categories.filter {
                it.category.displayName.normalizedSearchText()
                    .contains(cleanSearch.normalizedSearchText())
            }
        }
    }

    LaunchedEffect(cleanSearch, filteredCategories.isEmpty()) {
        if (cleanSearch.length < 2 || filteredCategories.isNotEmpty()) {
            searchViewModel.clear()
            return@LaunchedEffect
        }

        delay(350)

        val location = LocationHelper.getCurrentLocationOrNull(context)
        if (location == null) {
            searchViewModel.showLocationUnavailableMessage()
        } else {
            searchViewModel.searchProduct(
                query = cleanSearch,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }
    }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets.safeDrawing,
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
                .padding(horizontal = 16.dp)
        ) {
            CategoriesTopBar(onBackClick = onBackClick)

            Spacer(modifier = Modifier.height(18.dp))

            SearchField(
                value = searchText,
                onValueChange = { searchText = it }
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (cleanSearch.isNotBlank() && filteredCategories.isEmpty()) {
                ProductSearchContent(
                    loading = searchState.loading,
                    products = searchState.products,
                    message = searchState.message,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCategories) { category ->
                        CategoryGridCard(
                            category = category,
                            onClick = {
                                onCategoryClick(category.category)
                            }
                        )
                    }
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
        Surface(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            color = SurfaceContainerLowest,
            shape = CircleShape,
            shadowElevation = 2.dp,
            onClick = onBackClick
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Volver",
                    tint = Primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Categorias",
            color = Primary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit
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
                text = "Busca categorias o productos...",
                color = OnSurfaceVariant.copy(alpha = 0.55f)
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_24),
                contentDescription = "Buscar",
                tint = OnSurfaceVariant.copy(alpha = 0.70f),
                modifier = Modifier.size(22.dp)
            )
        },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SurfaceContainerHigh,
            unfocusedContainerColor = SurfaceContainerHigh,
            disabledContainerColor = SurfaceContainerHigh,
            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
            disabledIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
            focusedTextColor = OnSurface,
            unfocusedTextColor = OnSurface,
            cursorColor = Primary
        )
    )
}

@Composable
private fun CategoryGridCard(
    category: CategoryUi,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(122.dp),
        shape = shape,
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

@Composable
private fun ProductSearchContent(
    loading: Boolean,
    products: List<CategoryProductItem>,
    message: String?,
    modifier: Modifier = Modifier
) {
    when {
        loading -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        }

        products.isNotEmpty() -> {
            LazyColumn(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(products) { product ->
                    ProductResultRow(product = product)
                }
            }
        }

        else -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceContainerLowest,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = message ?: "No encontre productos con ese nombre.",
                    color = OnSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProductResultRow(product: CategoryProductItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductThumbnail(
                imageUrl = product.imageUrl,
                productName = product.productName
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = product.productName,
                color = OnSurface,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProductThumbnail(
    imageUrl: String?,
    productName: String
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    var imageFailed by remember(imageUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(shape)
            .background(
                color = Primary.copy(alpha = 0.10f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNullOrBlank() || imageFailed) {
            Icon(
                painter = painterResource(id = R.drawable.ic_bag_24),
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(25.dp)
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(false)
                    .memoryCacheKey(imageUrl)
                    .diskCacheKey(imageUrl)
                    .size(120, 120)
                    .build(),
                contentDescription = productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = {
                    imageFailed = true
                }
            )
        }
    }
}

private fun String.normalizedSearchText(): String {
    return trim()
        .lowercase()
        .replace("á", "a")
        .replace("é", "e")
        .replace("í", "i")
        .replace("ó", "o")
        .replace("ú", "u")
        .replace(Regex("\\s+"), " ")
}
