package com.gerson.appahorrape.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gerson.appahorrape.R
import com.gerson.appahorrape.data.local.ProductCollectionStore
import com.gerson.appahorrape.data.model.FavoriteProduct
import com.gerson.appahorrape.navigation.BottomNavItem
import com.gerson.appahorrape.ui.components.BrandLogo
import com.gerson.appahorrape.ui.components.BottomBar
import com.gerson.appahorrape.ui.screens.profile.ProductImage
import com.gerson.appahorrape.ui.theme.Background
import com.gerson.appahorrape.ui.theme.OnSurface
import com.gerson.appahorrape.ui.theme.OnSurfaceVariant
import com.gerson.appahorrape.ui.theme.Primary
import com.gerson.appahorrape.ui.theme.SurfaceContainerLowest
import java.util.Locale

@Composable
fun FavoritesScreen(
    onBottomItemClick: (BottomNavItem) -> Unit = {}
) {
    val favorites by ProductCollectionStore.favorites.collectAsState()

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomBar(
                currentRoute = BottomNavItem.Favorites.route,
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
                .padding(horizontal = 16.dp)
        ) {
            FavoritesTitleBar()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Favoritos",
                color = OnSurface,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Monitorea tus ahorros en tiempo real.",
                color = OnSurfaceVariant,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (favorites.isEmpty()) {
                EmptyFavoritesCard()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = favorites,
                        key = { item -> item.productId }
                    ) { item ->
                        FavoriteProductCard(
                            item = item,
                            onFavoriteClick = {
                                ProductCollectionStore.toggleFavorite(item)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesTitleBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandLogo(
            modifier = Modifier
                .width(152.dp)
                .height(38.dp)
        )
    }
}

@Composable
private fun FavoriteProductCard(
    item: FavoriteProduct,
    onFavoriteClick: () -> Unit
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
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                imageUrl = item.imageUrl,
                modifier = Modifier.size(74.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.brand?.uppercase(Locale.getDefault()) ?: "PRODUCTO",
                    color = OnSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.productName,
                    color = OnSurface,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.storeName,
                    color = OnSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = Primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "S/ %.2f".format(Locale.US, item.bestPrice),
                        color = Primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_favorite_filled_24),
                    contentDescription = "Quitar de favoritos",
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyFavoritesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_favorite_24),
                contentDescription = "Favoritos vacíos",
                tint = Primary,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Aún no tienes favoritos",
                color = OnSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Marca productos desde el historial para verlos aquí.",
                color = OnSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

