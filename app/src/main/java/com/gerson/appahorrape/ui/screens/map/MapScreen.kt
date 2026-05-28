package com.gerson.appahorrape.ui.screens.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.appahorrape.BuildConfig
import com.gerson.appahorrape.R
import com.gerson.appahorrape.data.model.ProductSearchResult
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BrandLogo
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.screens.filters.SearchFilters
import com.gerson.appahorrape.ui.screens.filters.SearchFiltersSheet
import com.gerson.appahorrape.ui.screens.filters.SearchSortOption
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainer
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import com.gerson.appahorrape.utils.UserCoordinates
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale

@Composable
fun MapScreen(
    productName: String = "",
    results: List<ProductSearchResult> = emptyList(),
    userCoordinates: UserCoordinates? = null,
    onBottomItemClick: (BottomNavItem) -> Unit = {},
    onListClick: () -> Unit = {}
) {
    val hasProductSearch = productName.isNotBlank() && results.isNotEmpty()

    if (!hasProductSearch) {
        EmptyMapScreen(
            onBottomItemClick = onBottomItemClick
        )
        return
    }

    val currentProductName = productName.ifBlank {
        results.firstOrNull()?.productName ?: "Producto"
    }

    val maxFilterDistanceKm = remember(results) {
        getMaxFilterDistanceKm(results)
    }

    var showFilters by remember { mutableStateOf(false) }
    var showListView by remember(currentProductName) { mutableStateOf(false) }
    var filters by remember(currentProductName, maxFilterDistanceKm) {
        mutableStateOf(SearchFilters(maxDistanceKm = maxFilterDistanceKm))
    }

    val filteredResults = remember(results, filters) {
        applySearchFilters(
            results = results,
            filters = filters
        )
    }

    if (showListView) {
        ProductStoresListView(
            productName = currentProductName,
            results = filteredResults,
            userCoordinates = userCoordinates,
            selectedSortOption = filters.sortOption,
            onSortOptionChange = { selectedOption ->
                filters = filters.copy(sortOption = selectedOption)
            },
            onFilterClick = {
                showFilters = true
            },
            onFullMapClick = {
                showListView = false
            },
            onBottomItemClick = onBottomItemClick
        )

        if (showFilters) {
            SearchFiltersSheet(
                productName = currentProductName,
                filters = filters,
                maxDistanceKm = maxFilterDistanceKm,
                onDismiss = {
                    showFilters = false
                },
                onApply = { selectedFilters ->
                    filters = selectedFilters
                    showFilters = false
                }
            )
        }

        return
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Map.route,
                onItemClick = onBottomItemClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            GoogleMapsStoreMap(
                results = filteredResults,
                userCoordinates = userCoordinates,
                modifier = Modifier.fillMaxSize()
            )

            MapHeaderFloating(
                modifier = Modifier
                    .padding(top = 0.dp)
            )

            SearchProductCard(
                productName = currentProductName,
                onFilterClick = {
                    showFilters = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 42.dp)
            )

            ViewListButton(
                onClick = {
                    showListView = true
                    onListClick()
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-86).dp)
            )

            if (showFilters) {
                SearchFiltersSheet(
                    productName = currentProductName,
                    filters = filters,
                    maxDistanceKm = maxFilterDistanceKm,
                    onDismiss = {
                        showFilters = false
                    },
                    onApply = { selectedFilters ->
                        filters = selectedFilters
                        showFilters = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ProductStoresListView(
    productName: String,
    results: List<ProductSearchResult>,
    userCoordinates: UserCoordinates?,
    selectedSortOption: SearchSortOption,
    onSortOptionChange: (SearchSortOption) -> Unit,
    onFilterClick: () -> Unit,
    onFullMapClick: () -> Unit,
    onBottomItemClick: (BottomNavItem) -> Unit
) {
    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Map.route,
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
                .padding(horizontal = 14.dp)
        ) {
            StoresListHeader(
                productName = productName,
                onBackClick = onFullMapClick,
                onFilterClick = onFilterClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = formatStoreCount(results.size),
                color = OnSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            ListSortControls(
                selectedSortOption = selectedSortOption,
                onSortOptionChange = onSortOptionChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (results.isEmpty()) {
                EmptyStoreListCard()
            } else {
                val bestPrice = results.minOf { it.price }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    results.forEach { item ->
                        StoreResultCard(
                            item = item,
                            isBestPrice = item.price == bestPrice
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cerca de tu ubicación",
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Ver mapa completo",
                    color = Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clickable { onFullMapClick() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            MiniNearbyMap(
                results = results,
                userCoordinates = userCoordinates,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun StoresListHeader(
    productName: String,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Volver al mapa",
                    tint = Primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "BUSCANDO",
                    color = OnSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )

                Text(
                    text = productName,
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_filter_24),
                    contentDescription = "Filtros",
                    tint = Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ListSortControls(
    selectedSortOption: SearchSortOption,
    onSortOptionChange: (SearchSortOption) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ListSortChip(
            text = "Menor precio",
            iconRes = R.drawable.ic_price_24,
            selected = selectedSortOption == SearchSortOption.LOWEST_PRICE,
            onClick = {
                onSortOptionChange(SearchSortOption.LOWEST_PRICE)
            }
        )

        ListSortChip(
            text = "Más cercano",
            iconRes = R.drawable.ic_map_24,
            selected = selectedSortOption == SearchSortOption.NEAREST,
            onClick = {
                onSortOptionChange(SearchSortOption.NEAREST)
            }
        )
    }
}

@Composable
private fun ListSortChip(
    text: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier
            .clip(shape)
            .clickable { onClick() },
        color = if (selected) Primary else SurfaceContainerLowest,
        shape = shape,
        shadowElevation = if (selected) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = text,
                tint = if (selected) Color.White else OnSurface,
                modifier = Modifier.size(15.dp)
            )

            Spacer(modifier = Modifier.width(7.dp))

            Text(
                text = text,
                color = if (selected) Color.White else OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun StoreResultCard(
    item: ProductSearchResult,
    isBestPrice: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isBestPrice) {
                BestPriceBadge(
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StoreAvatar()

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.storeName,
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatDistanceForList(item.distanceKm),
                            color = OnSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = if (item.stock > 0) "Abierto ahora" else "Sin stock",
                            color = if (item.stock > 0) Primary else OnSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    val address = item.addressText.orEmpty()
                    if (address.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = address,
                            color = OnSurfaceVariant,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = formatListPrice(item.price),
                    color = OnSurface,
                    fontSize = 18.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun BoxScope.BestPriceBadge(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF1CD5FF),
        shape = RoundedCornerShape(bottomStart = 12.dp, topEnd = 18.dp)
    ) {
        Text(
            text = "MEJOR PRECIO",
            color = Color(0xFF004B60),
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun StoreAvatar() {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    color = Primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_store_24),
                contentDescription = "Tienda",
                tint = Primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun EmptyStoreListCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_store_24),
                contentDescription = "Sin tiendas",
                tint = Primary,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "No hay tiendas con estos filtros",
                color = OnSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MiniNearbyMap(
    results: List<ProductSearchResult>,
    userCoordinates: UserCoordinates?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SurfaceContainer,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
        ) {
            GoogleMapsStoreMap(
                results = results,
                userCoordinates = userCoordinates,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun EmptyMapScreen(
    onBottomItemClick: (BottomNavItem) -> Unit
) {
    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Map.route,
                onItemClick = onBottomItemClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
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
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(
                                color = Primary.copy(alpha = 0.10f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search_24),
                            contentDescription = "Buscar producto",
                            tint = Primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Busca un producto",
                        color = OnSurface,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Para poder ver el mapa, primero realiza una búsqueda desde la pantalla principal.",
                        color = OnSurfaceVariant,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun GoogleMapsStoreMap(
    results: List<ProductSearchResult>,
    userCoordinates: UserCoordinates?,
    modifier: Modifier = Modifier
) {
    val userLocation = remember(userCoordinates) {
        userCoordinates?.let {
            LatLng(it.latitude, it.longitude)
        }
    }

    val fallbackLocation = remember(results) {
        results.firstOrNull()?.let {
            LatLng(it.latitude, it.longitude)
        } ?: LatLng(-14.07, -75.73)
    }

    val mapCenter = userLocation ?: fallbackLocation
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            mapCenter,
            MAP_DEFAULT_ZOOM
        )
    }

    LaunchedEffect(mapCenter) {
        cameraPositionState.move(
            CameraUpdateFactory.newLatLngZoom(
                mapCenter,
                MAP_DEFAULT_ZOOM
            )
        )
    }

    Box(
        modifier = modifier
    ) {
        if (BuildConfig.GOOGLE_MAPS_API_KEY.isBlank()) {
            MissingGoogleMapsKeyCard(
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(),
            uiSettings = MapUiSettings(
                compassEnabled = false,
                mapToolbarEnabled = false,
                zoomControlsEnabled = false
            )
        ) {
            userLocation?.let { location ->
                Circle(
                    center = location,
                    fillColor = Color(0xFF1CD5FF).copy(alpha = 0.28f),
                    radius = 55.0,
                    strokeColor = Color.Transparent,
                    strokeWidth = 0f
                )

                Marker(
                    state = MarkerState(position = location),
                    title = "Tu ubicacion",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }

            val bestPriceStoreProductId = results.minByOrNull { it.price }?.storeProductId

            results.forEach { item ->
                val isBestPrice = item.storeProductId == bestPriceStoreProductId
                val price = formatPrice(item.price)

                Marker(
                    state = MarkerState(
                        position = LatLng(
                            item.latitude,
                            item.longitude
                        )
                    ),
                    title = item.storeName,
                    snippet = if (isBestPrice) {
                        "Mejor precio: $price"
                    } else {
                        "Precio: $price"
                    },
                    icon = BitmapDescriptorFactory.defaultMarker(
                        if (isBestPrice) {
                            BitmapDescriptorFactory.HUE_CYAN
                        } else {
                            BitmapDescriptorFactory.HUE_VIOLET
                        }
                    ),
                    zIndex = if (isBestPrice) 1f else 0f
                )
            }
        }
    }
}

@Composable
private fun MissingGoogleMapsKeyCard(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            color = SurfaceContainerLowest,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_24),
                    contentDescription = "Google Maps",
                    tint = Primary,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Falta la API key de Google Maps",
                    color = OnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Agrega GOOGLE_MAPS_API_KEY en local.properties y vuelve a sincronizar Gradle.",
                    color = OnSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MapHeaderFloating(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SurfaceContainerLowest,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = 10.dp,
            bottomEnd = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .padding(start = 24.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_24),
                contentDescription = "Buscar",
                tint = Primary,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            BrandLogo(
                modifier = Modifier
                    .width(112.dp)
                    .height(34.dp)
            )
        }
    }
}

@Composable
private fun SearchProductCard(
    productName: String,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SurfaceContainerLowest,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = 12.dp,
            bottomEnd = 12.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = Primary.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bag_24),
                    contentDescription = "Producto",
                    tint = Primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "BUSCANDO:",
                    color = OnSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = productName,
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_filter_24),
                    contentDescription = "Filtros",
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ViewListButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)

    Card(
        modifier = modifier
            .clip(shape)
            .clickable { onClick() },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = SurfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_list_24),
                contentDescription = "Ver como lista",
                tint = Primary,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Ver como\nlista",
                color = Primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

private fun formatPrice(price: Double): String {
    return "s/ %.2f".format(Locale.US, price)
}

private fun formatListPrice(price: Double): String {
    return "S/\n%.2f".format(Locale.US, price)
}

private fun formatDistanceForList(distanceKm: Double): String {
    return if (distanceKm < 1.0) {
        "${(distanceKm * 1000).toInt()}m"
    } else {
        "%.1fkm".format(Locale.US, distanceKm)
    }
}

private fun formatStoreCount(count: Int): String {
    return if (count == 1) {
        "1 tienda encontrada cerca"
    } else {
        "$count tiendas encontradas cerca"
    }
}

private fun getMaxFilterDistanceKm(results: List<ProductSearchResult>): Float {
    return MAX_FILTER_DISTANCE_KM
}

private fun applySearchFilters(
    results: List<ProductSearchResult>,
    filters: SearchFilters
): List<ProductSearchResult> {
    val filteredResults = results.filter { result ->
        result.distanceKm <= filters.maxDistanceKm &&
            (!filters.openNowOnly || result.stock > 0)
    }

    return when (filters.sortOption) {
        SearchSortOption.LOWEST_PRICE -> filteredResults.sortedWith(
            compareBy<ProductSearchResult> { it.price }
                .thenBy { it.distanceKm }
        )

        SearchSortOption.NEAREST -> filteredResults.sortedWith(
            compareBy<ProductSearchResult> { it.distanceKm }
                .thenBy { it.price }
        )

        SearchSortOption.BEST_RATED -> filteredResults.sortedWith(
            compareByDescending<ProductSearchResult> { it.stock }
                .thenBy { it.distanceKm }
                .thenBy { it.price }
        )
    }
}

private const val MAX_FILTER_DISTANCE_KM = 3f
private const val MAP_DEFAULT_ZOOM = 16f
