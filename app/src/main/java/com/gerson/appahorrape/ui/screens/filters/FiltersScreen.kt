package com.gerson.appahorrape.ui.screens.filters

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gerson.appahorrape.R
import com.gerson.appahorrape.ui.theme.OnPrimary
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainer
import com.gerson.appahorrape.ui.theme.SurfaceContainerHigh
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import java.util.Locale

enum class SearchSortOption(
    val label: String
) {
    LOWEST_PRICE("Menor precio"),
    NEAREST("Más cercano"),
    BEST_RATED("Mejor valorados")
}

data class SearchFilters(
    val sortOption: SearchSortOption = SearchSortOption.LOWEST_PRICE,
    val maxDistanceKm: Float = MAX_DISTANCE_KM,
    val openNowOnly: Boolean = true
)

@Composable
fun SearchFiltersSheet(
    productName: String,
    filters: SearchFilters,
    maxDistanceKm: Float,
    onDismiss: () -> Unit,
    onApply: (SearchFilters) -> Unit
) {
    val effectiveMaxDistanceKm = maxDistanceKm.coerceAtMost(MAX_DISTANCE_KM)

    var draftFilters by remember(filters, maxDistanceKm) {
        mutableStateOf(
            filters.copy(
                maxDistanceKm = filters.maxDistanceKm.coerceIn(
                    minimumValue = MIN_DISTANCE_KM,
                    maximumValue = effectiveMaxDistanceKm
                ),
                openNowOnly = true
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 660.dp),
                color = SurfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    FiltersHeader(
                        onDismiss = onDismiss,
                        onReset = {
                            draftFilters = SearchFilters(maxDistanceKm = effectiveMaxDistanceKm)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SearchQueryPill(productName = productName)

                    Spacer(modifier = Modifier.height(16.dp))

                    SectionTitle(text = "Ordenar por")

                    Spacer(modifier = Modifier.height(10.dp))

                    SortOptions(
                        selectedOption = draftFilters.sortOption,
                        onOptionClick = { selectedOption ->
                            draftFilters = draftFilters.copy(sortOption = selectedOption)
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    DistanceRange(
                        distanceKm = draftFilters.maxDistanceKm,
                        maxDistanceKm = effectiveMaxDistanceKm,
                        onDistanceChange = { distance ->
                            draftFilters = draftFilters.copy(maxDistanceKm = distance)
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OpenNowToggle(
                        checked = true,
                        onCheckedChange = {
                            draftFilters = draftFilters.copy(openNowOnly = true)
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onApply(draftFilters.copy(openNowOnly = true))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text(
                            text = "Aplicar Filtros",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltersHeader(
    onDismiss: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Cerrar filtros",
                tint = OnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "Filtros de Búsqueda",
            color = OnSurface,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )

        TextButton(onClick = onReset) {
            Text(
                text = "Reiniciar",
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun SearchQueryPill(
    productName: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_24),
                contentDescription = "Producto buscado",
                tint = Primary,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = productName,
                color = OnSurface,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionTitle(
    text: String
) {
    Text(
        text = text,
        color = OnSurface,
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold
    )
}

@Composable
private fun SortOptions(
    selectedOption: SearchSortOption,
    onOptionClick: (SearchSortOption) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                text = SearchSortOption.LOWEST_PRICE.label,
                selected = selectedOption == SearchSortOption.LOWEST_PRICE,
                onClick = { onOptionClick(SearchSortOption.LOWEST_PRICE) }
            )

            FilterPill(
                text = SearchSortOption.NEAREST.label,
                selected = selectedOption == SearchSortOption.NEAREST,
                onClick = { onOptionClick(SearchSortOption.NEAREST) }
            )
        }

        FilterPill(
            text = SearchSortOption.BEST_RATED.label,
            selected = selectedOption == SearchSortOption.BEST_RATED,
            onClick = { onOptionClick(SearchSortOption.BEST_RATED) }
        )
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = Modifier
            .clip(shape)
            .clickable { onClick() },
        color = if (selected) Primary else SurfaceContainerHigh,
        shape = shape
    ) {
        Text(
            text = text,
            color = if (selected) OnPrimary else OnSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DistanceRange(
    distanceKm: Float,
    maxDistanceKm: Float,
    onDistanceChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(text = "Rango de Distancia")

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = formatDistance(distanceKm),
                color = Primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Slider(
            value = distanceKm,
            onValueChange = onDistanceChange,
            valueRange = MIN_DISTANCE_KM..maxDistanceKm,
            colors = SliderDefaults.colors(
                thumbColor = Primary,
                activeTrackColor = Primary.copy(alpha = 0.25f),
                inactiveTrackColor = SurfaceContainerHigh
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "100M",
                color = OnSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = formatDistance(maxDistanceKm).uppercase(Locale.US),
                color = OnSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OpenNowToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainer,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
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
                Icon(
                    painter = painterResource(id = R.drawable.ic_notification_24),
                    contentDescription = "Abierto ahora",
                    tint = Primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Abierto ahora",
                    color = OnSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "Solo mostrar tiendas operativas",
                    color = OnSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimary,
                    checkedTrackColor = Primary,
                    uncheckedThumbColor = SurfaceContainerLowest,
                    uncheckedTrackColor = SurfaceContainerHigh
                )
            )
        }
    }
}

private const val MIN_DISTANCE_KM = 0.1f
private const val MAX_DISTANCE_KM = 3f

private fun formatDistance(distanceKm: Float): String {
    return if (distanceKm < 1f) {
        "${(distanceKm * 1000).toInt()} m"
    } else {
        "%.1f km".format(Locale.US, distanceKm)
    }
}
