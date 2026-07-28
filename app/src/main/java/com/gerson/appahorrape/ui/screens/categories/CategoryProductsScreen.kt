package com.gerson.appahorrape.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import com.gerson.appahorrape.utils.LocationHelper
import com.gerson.appahorrape.viewmodel.CategoryProductItem
import com.gerson.appahorrape.viewmodel.CategoryProductsViewModel

@Composable
fun CategoryProductsScreen(
    category: HomeCategoryShortcut?,
    onBackClick: () -> Unit = {},
    onBottomItemClick: (BottomNavItem) -> Unit = {},
    viewModel: CategoryProductsViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(category) {
        if (category == null) {
            return@LaunchedEffect
        }

        val location = LocationHelper.getCurrentLocationOrNull(context)

        if (location == null) {
            viewModel.showLocationUnavailableMessage()
        } else {
            viewModel.loadCategoryProducts(
                category = category,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }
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
                .padding(horizontal = 16.dp)
        ) {
            CategoryProductsTopBar(onBackClick = onBackClick)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = category?.displayName ?: "Categoria",
                color = OnSurface,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Productos cercanos",
                color = OnSurfaceVariant,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            when {
                uiState.loading -> {
                    LoadingContent()
                }

                uiState.products.isNotEmpty() -> {
                    ProductList(
                        products = uiState.products,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    EmptyContent(
                        message = uiState.message ?: "Selecciona una categoria."
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryProductsTopBar(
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
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun ProductList(
    products: List<CategoryProductItem>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        items(products) { product ->
            ProductNameRow(product = product)
        }
    }
}

@Composable
private fun ProductNameRow(
    product: CategoryProductItem
) {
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

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.productName,
                    color = OnSurface,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!product.brand.isNullOrBlank()) {
                    Text(
                        text = product.brand,
                        color = OnSurfaceVariant,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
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

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = Primary
        )
    }
}

@Composable
private fun EmptyContent(
    message: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(
                        color = Primary.copy(alpha = 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bag_24),
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = message,
                color = OnSurfaceVariant,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}
