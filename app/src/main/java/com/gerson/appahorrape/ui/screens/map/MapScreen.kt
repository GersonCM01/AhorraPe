package com.gerson.appahorrape.ui.screens.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.Color as AndroidColor
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
    val liveUserCoordinates = rememberLiveUserCoordinates(userCoordinates)

    val maxFilterDistanceKm = remember(results) {
        getMaxFilterDistanceKm(results)
    }

    var showFilters by remember { mutableStateOf(false) }
    var showListView by remember(currentProductName) { mutableStateOf(false) }
    var filters by remember(currentProductName, maxFilterDistanceKm) {
        mutableStateOf(
            SearchFilters(
                openNowOnly = false
            )
        )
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
            userCoordinates = liveUserCoordinates,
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
                userCoordinates = liveUserCoordinates,
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = 146.dp,
                    end = 24.dp,
                    bottom = 18.dp
                ),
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
                    .offset(y = (-56).dp)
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

@SuppressLint("MissingPermission")
@Composable
private fun rememberLiveUserCoordinates(
    initialCoordinates: UserCoordinates?
): UserCoordinates? {
    val context = LocalContext.current
    var liveCoordinates by remember { mutableStateOf(initialCoordinates) }

    LaunchedEffect(initialCoordinates) {
        if (initialCoordinates != null) {
            liveCoordinates = initialCoordinates
        }
    }

    DisposableEffect(context) {
        if (!hasAnyLocationPermission(context)) {
            return@DisposableEffect onDispose {}
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL_MILLIS
        )
            .setMinUpdateIntervalMillis(LOCATION_FASTEST_UPDATE_INTERVAL_MILLIS)
            .setMinUpdateDistanceMeters(LOCATION_MIN_UPDATE_DISTANCE_METERS)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                liveCoordinates = UserCoordinates(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }
        }

        fusedClient.requestLocationUpdates(
            locationRequest,
            callback,
            Looper.getMainLooper()
        )

        onDispose {
            fusedClient.removeLocationUpdates(callback)
        }
    }

    return liveCoordinates
}

private fun hasAnyLocationPermission(context: Context): Boolean {
    val hasFineLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val hasCoarseLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    return hasFineLocation || hasCoarseLocation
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
    contentPadding: PaddingValues = PaddingValues(0.dp),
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
    val markerItems = remember(results) {
        buildMapStoreMarkers(results)
    }

    val mapCenter = userLocation ?: fallbackLocation
    val visiblePoints = remember(userLocation, markerItems) {
        buildList {
            userLocation?.let { add(it) }
            markerItems.forEach { item ->
                add(item.position)
            }
        }.distinctBy { point ->
            "${point.latitude},${point.longitude}"
        }
    }
    val cameraTargetKey = remember(visiblePoints) {
        visiblePoints.joinToString(separator = "|") { point ->
            "${point.latitude},${point.longitude}"
        }
    }
    val density = LocalDensity.current
    val cameraPaddingPx = with(density) {
        MAP_CAMERA_BOUNDS_PADDING_DP.roundToPx()
    }
    val userLocationDotSizePx = with(density) {
        USER_LOCATION_DOT_SIZE_DP.roundToPx()
    }
    val storePriceMarkerWidthPx = with(density) {
        STORE_PRICE_MARKER_WIDTH_DP.roundToPx()
    }
    val storePriceMarkerHeightPx = with(density) {
        STORE_PRICE_MARKER_HEIGHT_DP.roundToPx()
    }
    val storeFeaturedMarkerWidthPx = with(density) {
        STORE_FEATURED_MARKER_WIDTH_DP.roundToPx()
    }
    val storeFeaturedMarkerHeightPx = with(density) {
        STORE_FEATURED_MARKER_HEIGHT_DP.roundToPx()
    }
    val storeDotMarkerWidthPx = with(density) {
        STORE_DOT_MARKER_WIDTH_DP.roundToPx()
    }
    val storeDotMarkerHeightPx = with(density) {
        STORE_DOT_MARKER_HEIGHT_DP.roundToPx()
    }
    val storesByPrice = remember(results) {
        results.sortedWith(
            compareBy<ProductSearchResult> { it.price }
                .thenBy { it.distanceKm }
                .thenBy { it.storeName }
        )
    }
    val topPriceStoreIds = remember(storesByPrice) {
        storesByPrice
            .take(MAP_VISIBLE_PRICE_MARKER_LIMIT)
            .map { it.storeProductId }
            .toSet()
    }
    var selectedStoreProductId by remember { mutableStateOf<String?>(null) }
    val highlightedStoreProductId = selectedStoreProductId ?: storesByPrice.firstOrNull()?.storeProductId
    val markerTransition = remember { Animatable(1f) }
    var previousHighlightedStoreProductId by remember { mutableStateOf<String?>(null) }
    var lastHighlightedStoreProductId by remember { mutableStateOf(highlightedStoreProductId) }
    val markerTransitionFrame = (markerTransition.value * MARKER_ANIMATION_STEPS)
        .roundToInt()
        .coerceIn(0, MARKER_ANIMATION_STEPS)
    val markerTransitionProgress = markerTransitionFrame / MARKER_ANIMATION_STEPS.toFloat()

    LaunchedEffect(highlightedStoreProductId) {
        if (highlightedStoreProductId != lastHighlightedStoreProductId) {
            previousHighlightedStoreProductId = lastHighlightedStoreProductId
            lastHighlightedStoreProductId = highlightedStoreProductId
            markerTransition.snapTo(0f)
            markerTransition.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 260,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    LaunchedEffect(results) {
        if (selectedStoreProductId != null && results.none { it.storeProductId == selectedStoreProductId }) {
            selectedStoreProductId = null
        }
    }

    var mapLoaded by remember { mutableStateOf(false) }
    val userLocationIcon = remember(mapLoaded, userLocationDotSizePx) {
        if (mapLoaded) {
            createUserLocationDotIcon(userLocationDotSizePx)
        } else {
            null
        }
    }
    val storeDotIcon = remember(
        mapLoaded,
        storeDotMarkerWidthPx,
        storeDotMarkerHeightPx
    ) {
        if (mapLoaded) {
            createStoreDotMarkerIcon(
                widthPx = storeDotMarkerWidthPx,
                heightPx = storeDotMarkerHeightPx
            )
        } else {
            null
        }
    }
    val storePriceIcons = remember(
        mapLoaded,
        storesByPrice,
        topPriceStoreIds,
        highlightedStoreProductId,
        previousHighlightedStoreProductId,
        selectedStoreProductId,
        markerTransitionFrame,
        storePriceMarkerWidthPx,
        storePriceMarkerHeightPx,
        storeFeaturedMarkerWidthPx,
        storeFeaturedMarkerHeightPx
    ) {
        if (!mapLoaded) {
            emptyMap()
        } else {
            storesByPrice
                .filter { item ->
                    item.storeProductId in topPriceStoreIds ||
                        item.storeProductId == highlightedStoreProductId ||
                        item.storeProductId == previousHighlightedStoreProductId
                }
                .associate { item ->
                    val isHighlighted = item.storeProductId == highlightedStoreProductId
                    val isPreviousHighlighted = item.storeProductId == previousHighlightedStoreProductId &&
                        item.storeProductId != highlightedStoreProductId &&
                        markerTransitionProgress < 1f

                    item.storeProductId to if (isHighlighted || isPreviousHighlighted) {
                        createStoreFeaturedPriceMarkerIcon(
                            price = formatMapPrice(item.price),
                            widthPx = storeFeaturedMarkerWidthPx,
                            heightPx = storeFeaturedMarkerHeightPx,
                            animationProgress = if (isHighlighted) {
                                markerTransitionProgress
                            } else {
                                1f - markerTransitionProgress
                            }
                        )
                    } else {
                        createStorePriceMarkerIcon(
                            price = formatMapPrice(item.price),
                            widthPx = storePriceMarkerWidthPx,
                            heightPx = storePriceMarkerHeightPx
                        )
                    }
                }
        }
    }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            mapCenter,
            MAP_DEFAULT_ZOOM
        )
    }

    LaunchedEffect(mapLoaded, cameraTargetKey, cameraPaddingPx) {
        if (!mapLoaded || visiblePoints.isEmpty()) {
            return@LaunchedEffect
        }

        runCatching {
            val cameraUpdate = if (visiblePoints.size == 1) {
                CameraUpdateFactory.newLatLngZoom(
                    visiblePoints.first(),
                    MAP_DEFAULT_ZOOM
                )
            } else {
                val boundsBuilder = LatLngBounds.Builder()
                visiblePoints.forEach { point ->
                    boundsBuilder.include(point)
                }
                CameraUpdateFactory.newLatLngBounds(
                    boundsBuilder.build(),
                    cameraPaddingPx
                )
            }

            cameraPositionState.animate(cameraUpdate)
        }.onFailure {
            runCatching {
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngZoom(
                        mapCenter,
                        MAP_DEFAULT_ZOOM
                    )
                )
            }
        }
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
            contentPadding = contentPadding,
            properties = MapProperties(),
            uiSettings = MapUiSettings(
                compassEnabled = false,
                mapToolbarEnabled = false,
                zoomControlsEnabled = false
            ),
            onMapLoaded = {
                mapLoaded = true
            }
        ) {
            userLocation?.let { location ->
                userLocationIcon?.let { icon ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "Tu ubicacion",
                        icon = icon,
                        anchor = Offset(0.5f, 0.5f),
                        zIndex = 2f
                    )
                }
            }

            markerItems.forEach { markerItem ->
                val item = markerItem.result
                val isHighlighted = item.storeProductId == highlightedStoreProductId
                val isPreviousHighlighted = item.storeProductId == previousHighlightedStoreProductId &&
                    item.storeProductId != highlightedStoreProductId &&
                    markerTransitionProgress < 1f
                val showPrice = item.storeProductId in topPriceStoreIds ||
                    isHighlighted ||
                    isPreviousHighlighted
                val priceIcon = storePriceIcons[item.storeProductId]
                val markerIcon = if (showPrice && priceIcon != null) {
                    priceIcon
                } else {
                    storeDotIcon
                }

                Marker(
                    state = MarkerState(
                        position = markerItem.position
                    ),
                    title = item.storeName,
                    snippet = "Precio: ${formatMapPrice(item.price)}",
                    icon = markerIcon ?: BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET),
                    anchor = if (showPrice) Offset(0.5f, 1f) else Offset(0.5f, 0.5f),
                    zIndex = if (isHighlighted || isPreviousHighlighted) 2f else if (showPrice) 1f else 0f,
                    onClick = {
                        selectedStoreProductId = item.storeProductId
                        true
                    }
                )
            }
        }
    }
}

private data class MapStoreMarker(
    val result: ProductSearchResult,
    val position: LatLng
)

private fun buildMapStoreMarkers(results: List<ProductSearchResult>): List<MapStoreMarker> {
    return results
        .groupBy { item -> coordinateGroupKey(item.latitude, item.longitude) }
        .flatMap { (_, groupedItems) ->
            if (groupedItems.size == 1) {
                groupedItems.map { item ->
                    MapStoreMarker(
                        result = item,
                        position = LatLng(item.latitude, item.longitude)
                    )
                }
            } else {
                val sortedItems = groupedItems.sortedWith(
                    compareBy<ProductSearchResult> { it.price }
                        .thenBy { it.storeProductId }
                )
                val spreadMeters = when (sortedItems.size) {
                    2 -> 34.0
                    3 -> 38.0
                    else -> 42.0
                }
                val startAngle = -PI / 2.0
                val step = (2.0 * PI) / sortedItems.size

                sortedItems.mapIndexed { index, item ->
                    MapStoreMarker(
                        result = item,
                        position = offsetLatLng(
                            latitude = item.latitude,
                            longitude = item.longitude,
                            distanceMeters = spreadMeters,
                            angleRadians = startAngle + (step * index)
                        )
                    )
                }
            }
        }
}

private fun coordinateGroupKey(latitude: Double, longitude: Double): String {
    return "%.5f,%.5f".format(Locale.US, latitude, longitude)
}

private fun offsetLatLng(
    latitude: Double,
    longitude: Double,
    distanceMeters: Double,
    angleRadians: Double
): LatLng {
    val metersPerLatitudeDegree = 111_320.0
    val latitudeRadians = latitude * PI / 180.0
    val metersPerLongitudeDegree = (metersPerLatitudeDegree * cos(latitudeRadians))
        .coerceAtLeast(20_000.0)
    val latitudeOffset = (sin(angleRadians) * distanceMeters) / metersPerLatitudeDegree
    val longitudeOffset = (cos(angleRadians) * distanceMeters) / metersPerLongitudeDegree

    return LatLng(
        latitude + latitudeOffset,
        longitude + longitudeOffset
    )
}

private fun createUserLocationDotIcon(sizePx: Int): BitmapDescriptor? {
    val safeSizePx = sizePx.coerceAtLeast(28)
    val center = safeSizePx / 2f
    val bitmap = Bitmap.createBitmap(safeSizePx, safeSizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = AndroidColor.argb(70, 0, 0, 0)
    canvas.drawCircle(center, center, center - 1f, paint)

    paint.color = AndroidColor.WHITE
    canvas.drawCircle(center, center, center * 0.70f, paint)

    paint.color = AndroidColor.rgb(26, 115, 232)
    canvas.drawCircle(center, center, center * 0.46f, paint)

    return runCatching {
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }.getOrNull()
}

private fun createStorePriceMarkerIcon(
    price: String,
    widthPx: Int,
    heightPx: Int
): BitmapDescriptor? {
    val safeWidthPx = widthPx.coerceAtLeast(94)
    val safeHeightPx = heightPx.coerceAtLeast(46)
    val bitmap = Bitmap.createBitmap(safeWidthPx, safeHeightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val purple = AndroidColor.rgb(121, 0, 243)
    val darkPurple = AndroidColor.rgb(88, 0, 176)
    val softPurple = AndroidColor.rgb(249, 243, 255)

    val pointerHeight = safeHeightPx * 0.20f
    val pillBottom = safeHeightPx - pointerHeight
    val centerX = safeWidthPx / 2f

    val shadowRect = RectF(5f, 7f, safeWidthPx - 5f, pillBottom + 1f)
    paint.style = Paint.Style.FILL
    paint.color = AndroidColor.argb(30, 44, 47, 48)
    canvas.drawRoundRect(shadowRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)

    val pillRect = RectF(3f, 2f, safeWidthPx - 3f, pillBottom)
    paint.color = softPurple
    canvas.drawRoundRect(pillRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2.4f
    paint.color = AndroidColor.argb(210, 121, 0, 243)
    canvas.drawRoundRect(pillRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)
    paint.style = Paint.Style.FILL

    val pointerPath = Path().apply {
        moveTo(centerX - 9f, pillBottom - 1f)
        lineTo(centerX, safeHeightPx - 2f)
        lineTo(centerX + 9f, pillBottom - 1f)
        close()
    }
    paint.color = softPurple
    canvas.drawPath(pointerPath, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2.4f
    paint.color = AndroidColor.argb(210, 121, 0, 243)
    canvas.drawPath(pointerPath, paint)
    paint.style = Paint.Style.FILL

    paint.style = Paint.Style.FILL
    paint.textAlign = Paint.Align.CENTER
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = darkPurple
    paint.textSize = fitTextSize(
        paint = paint,
        text = price,
        startSize = 30f,
        minimumSize = 20f,
        maxWidth = safeWidthPx - 14f
    )
    val textY = pillRect.centerY() - ((paint.descent() + paint.ascent()) / 2f)
    canvas.drawText(price, pillRect.centerX(), textY, paint)

    return runCatching {
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }.getOrNull()
}

private fun createStoreFeaturedPriceMarkerIcon(
    price: String,
    widthPx: Int,
    heightPx: Int,
    animationProgress: Float = 1f
): BitmapDescriptor? {
    val safeWidthPx = widthPx.coerceAtLeast(148)
    val safeHeightPx = heightPx.coerceAtLeast(60)
    val bitmap = Bitmap.createBitmap(safeWidthPx, safeHeightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val purple = AndroidColor.rgb(121, 0, 243)
    val darkPurple = AndroidColor.rgb(92, 0, 188)
    val progress = animationProgress.coerceIn(0f, 1f)

    val pointerHeight = safeHeightPx * 0.17f
    val bubbleBottom = safeHeightPx - pointerHeight
    val centerX = safeWidthPx / 2f
    val scale = 0.20f + (0.80f * progress)
    val settleOffsetY = (1f - progress) * (safeHeightPx * 0.42f)

    canvas.save()
    canvas.translate(0f, settleOffsetY)
    canvas.scale(scale, scale, centerX, safeHeightPx - 2f)

    val shadowRect = RectF(6f, 8f, safeWidthPx - 6f, bubbleBottom + 2f)
    paint.style = Paint.Style.FILL
    paint.color = AndroidColor.argb(42, 44, 47, 48)
    canvas.drawRoundRect(shadowRect, bubbleBottom / 2f, bubbleBottom / 2f, paint)

    val bubbleRect = RectF(3f, 2f, safeWidthPx - 3f, bubbleBottom)
    paint.color = purple
    canvas.drawRoundRect(bubbleRect, bubbleBottom / 2f, bubbleBottom / 2f, paint)

    val pointerPath = Path().apply {
        moveTo(centerX - 11f, bubbleBottom - 1f)
        lineTo(centerX, safeHeightPx - 2f)
        lineTo(centerX + 11f, bubbleBottom - 1f)
        close()
    }
    canvas.drawPath(pointerPath, paint)

    paint.textAlign = Paint.Align.LEFT
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = AndroidColor.WHITE
    paint.textSize = fitTextSize(
        paint = paint,
        text = price,
        startSize = 31f,
        minimumSize = 22f,
        maxWidth = bubbleRect.width() - 78f
    )

    val iconRadius = 18f
    val gap = 8f
    val textWidth = paint.measureText(price)
    val groupWidth = (iconRadius * 2f) + gap + textWidth
    val iconCenterX = bubbleRect.left + ((bubbleRect.width() - groupWidth) / 2f) + iconRadius
    val iconCenterY = bubbleRect.centerY()
    paint.color = AndroidColor.WHITE
    canvas.drawCircle(iconCenterX, iconCenterY, iconRadius, paint)

    drawStoreGlyphOnLight(
        canvas = canvas,
        paint = paint,
        centerX = iconCenterX,
        centerY = iconCenterY,
        size = 22f,
        purple = darkPurple
    )

    val textLeft = iconCenterX + iconRadius + gap
    paint.color = AndroidColor.WHITE
    val textY = bubbleRect.centerY() - ((paint.descent() + paint.ascent()) / 2f)
    canvas.drawText(price, textLeft, textY, paint)
    canvas.restore()

    return runCatching {
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }.getOrNull()
}

private fun createStoreDotMarkerIcon(
    widthPx: Int,
    heightPx: Int
): BitmapDescriptor? {
    val safeWidthPx = widthPx.coerceAtLeast(28)
    val safeHeightPx = heightPx.coerceAtLeast(18)
    val bitmap = Bitmap.createBitmap(safeWidthPx, safeHeightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val shadowRect = RectF(3f, 5f, safeWidthPx - 3f, safeHeightPx - 2f)
    paint.style = Paint.Style.FILL
    paint.color = AndroidColor.argb(24, 44, 47, 48)
    canvas.drawRoundRect(shadowRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)

    val dotRect = RectF(2f, 2f, safeWidthPx - 2f, safeHeightPx - 5f)
    paint.color = AndroidColor.WHITE
    canvas.drawRoundRect(dotRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.8f
    paint.color = AndroidColor.argb(70, 44, 47, 48)
    canvas.drawRoundRect(dotRect, safeHeightPx / 2f, safeHeightPx / 2f, paint)

    return runCatching {
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }.getOrNull()
}

private fun createStoreHighlightMarkerIcon(
    label: String,
    price: String,
    widthPx: Int,
    heightPx: Int
): BitmapDescriptor? {
    val safeWidthPx = widthPx.coerceAtLeast(320)
    val safeHeightPx = heightPx.coerceAtLeast(142)
    val markerPointerHeight = safeHeightPx * 0.18f
    val bubbleBottom = safeHeightPx - markerPointerHeight
    val centerX = safeWidthPx / 2f
    val purple = AndroidColor.rgb(121, 0, 243)
    val darkText = AndroidColor.rgb(44, 47, 48)
    val mutedText = AndroidColor.rgb(107, 114, 128)

    val bitmap = Bitmap.createBitmap(safeWidthPx, safeHeightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val shadowRect = RectF(8f, 10f, safeWidthPx - 8f, bubbleBottom - 2f)
    paint.color = AndroidColor.argb(40, 44, 47, 48)
    canvas.drawRoundRect(shadowRect, 28f, 28f, paint)

    val bubbleRect = RectF(5f, 4f, safeWidthPx - 5f, bubbleBottom - 9f)
    paint.style = Paint.Style.FILL
    paint.color = AndroidColor.WHITE
    canvas.drawRoundRect(bubbleRect, 28f, 28f, paint)

    val pointerPath = Path().apply {
        moveTo(centerX - 22f, bubbleBottom - 15f)
        lineTo(centerX, safeHeightPx - 5f)
        lineTo(centerX + 22f, bubbleBottom - 15f)
        close()
    }
    canvas.drawPath(pointerPath, paint)

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 5f
    paint.color = purple
    canvas.drawRoundRect(bubbleRect, 28f, 28f, paint)
    canvas.drawPath(pointerPath, paint)
    paint.style = Paint.Style.FILL

    val iconCenterX = 45f
    val iconCenterY = bubbleBottom / 2f - 2f
    val iconRadius = 24f
    paint.color = purple
    canvas.drawCircle(iconCenterX, iconCenterY, iconRadius, paint)
    drawStoreGlyph(
        canvas = canvas,
        paint = paint,
        centerX = iconCenterX,
        centerY = iconCenterY,
        size = 30f,
        purple = purple
    )

    val textLeft = iconCenterX + iconRadius + 16f
    val textRight = safeWidthPx - 18f
    val maxTextWidth = textRight - textLeft
    val labelText = label.uppercase(Locale.US)

    paint.textAlign = Paint.Align.LEFT
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = mutedText
    paint.textSize = fitTextSize(
        paint = paint,
        text = labelText,
        startSize = 22f,
        minimumSize = 16f,
        maxWidth = maxTextWidth
    )
    canvas.drawText(labelText, textLeft, iconCenterY - 4f, paint)

    paint.color = darkText
    paint.textSize = fitTextSize(
        paint = paint,
        text = price,
        startSize = 34f,
        minimumSize = 22f,
        maxWidth = maxTextWidth
    )
    canvas.drawText(price, textLeft, iconCenterY + 32f, paint)

    return runCatching {
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }.getOrNull()
}

private fun drawStoreGlyph(
    canvas: Canvas,
    paint: Paint,
    centerX: Float,
    centerY: Float,
    size: Float,
    purple: Int
) {
    paint.style = Paint.Style.FILL
    paint.color = AndroidColor.WHITE

    val roof = Path().apply {
        moveTo(centerX - size * 0.52f, centerY - size * 0.12f)
        lineTo(centerX, centerY - size * 0.48f)
        lineTo(centerX + size * 0.52f, centerY - size * 0.12f)
        close()
    }
    canvas.drawPath(roof, paint)

    val body = RectF(
        centerX - size * 0.42f,
        centerY - size * 0.08f,
        centerX + size * 0.42f,
        centerY + size * 0.42f
    )
    canvas.drawRoundRect(body, 3f, 3f, paint)

    paint.color = purple
    val door = RectF(
        centerX - size * 0.10f,
        centerY + size * 0.15f,
        centerX + size * 0.10f,
        centerY + size * 0.42f
    )
    canvas.drawRoundRect(door, 2f, 2f, paint)

    paint.color = AndroidColor.WHITE
    canvas.drawRect(
        centerX - size * 0.56f,
        centerY - size * 0.02f,
        centerX + size * 0.56f,
        centerY + size * 0.06f,
        paint
    )
}

private fun drawStoreGlyphOnLight(
    canvas: Canvas,
    paint: Paint,
    centerX: Float,
    centerY: Float,
    size: Float,
    purple: Int
) {
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = size * 0.10f
    paint.strokeCap = Paint.Cap.ROUND
    paint.strokeJoin = Paint.Join.ROUND
    paint.color = purple

    val roof = Path().apply {
        moveTo(centerX - size * 0.44f, centerY - size * 0.06f)
        lineTo(centerX, centerY - size * 0.42f)
        lineTo(centerX + size * 0.44f, centerY - size * 0.06f)
    }
    canvas.drawPath(roof, paint)

    val body = RectF(
        centerX - size * 0.34f,
        centerY - size * 0.02f,
        centerX + size * 0.34f,
        centerY + size * 0.38f
    )
    canvas.drawRoundRect(body, 3f, 3f, paint)

    paint.style = Paint.Style.FILL
    val door = RectF(
        centerX - size * 0.09f,
        centerY + size * 0.16f,
        centerX + size * 0.09f,
        centerY + size * 0.38f
    )
    canvas.drawRoundRect(door, 2f, 2f, paint)
}

private fun fitTextSize(
    paint: Paint,
    text: String,
    startSize: Float,
    minimumSize: Float,
    maxWidth: Float
): Float {
    var textSize = startSize
    paint.textSize = textSize

    while (textSize > minimumSize && paint.measureText(text) > maxWidth) {
        textSize -= 1f
        paint.textSize = textSize
    }

    return textSize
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

private fun formatMapPrice(price: Double): String {
    return "S/%.2f".format(Locale.US, price)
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
private const val LOCATION_UPDATE_INTERVAL_MILLIS = 3_000L
private const val LOCATION_FASTEST_UPDATE_INTERVAL_MILLIS = 1_500L
private const val LOCATION_MIN_UPDATE_DISTANCE_METERS = 5f
private const val MAP_VISIBLE_PRICE_MARKER_LIMIT = 5
private const val MARKER_ANIMATION_STEPS = 6
private val USER_LOCATION_DOT_SIZE_DP = 30.dp
private val STORE_FEATURED_MARKER_WIDTH_DP = 92.dp
private val STORE_FEATURED_MARKER_HEIGHT_DP = 38.dp
private val STORE_PRICE_MARKER_WIDTH_DP = 58.dp
private val STORE_PRICE_MARKER_HEIGHT_DP = 30.dp
private val STORE_DOT_MARKER_WIDTH_DP = 18.dp
private val STORE_DOT_MARKER_HEIGHT_DP = 12.dp
private val MAP_CAMERA_BOUNDS_PADDING_DP = 72.dp
