package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductEntity
import com.example.ui.ArlMartUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldObsidianGradientHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite

@Composable
fun WishlistScreen(
    uiState: ArlMartUiState,
    onProductClick: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onExploreShopping: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GoldObsidianGradientHeader {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Wishlist",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = PureWhite
                )
                Text(
                    text = "${uiState.wishlistProducts.size} saved treasures",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrightGold
                )
            }
        }

        if (uiState.wishlistProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.FavoriteBorder,
                title = "Your Wishlist Is Empty",
                subtitle = "Tap the heart on any item to save your favorite phones, watches, fashion, and deals for later.",
                actionLabel = "Explore ARL MART",
                onAction = onExploreShopping
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.wishlistProducts.chunked(2), key = { "wish_${it.first().id}" }) { pair ->
                    ProductGridRow(
                        pair = pair,
                        wishlistIds = uiState.wishlistIds,
                        onProductClick = onProductClick,
                        onToggleWishlist = onToggleWishlist,
                        onAddToCart = onAddToCart
                    )
                }
            }
        }
    }
}
