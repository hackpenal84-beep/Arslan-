package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.ArlImage
import com.example.ui.ArlMartUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldObsidianGradientHeader
import com.example.ui.components.categoryIcon
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite

private enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price ↑"),
    PRICE_HIGH("Price ↓"),
    TOP_RATED("Top Rated")
}

@Composable
fun CategoriesScreen(
    uiState: ArlMartUiState,
    selectedCategory: String?,
    onSelectCategory: (String?) -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit
) {
    var sortOption by remember { mutableStateOf(SortOption.FEATURED) }

    val displayedProducts = remember(uiState.products, selectedCategory, sortOption) {
        val base = if (selectedCategory == null) uiState.products
        else uiState.products.filter { it.categoryName.equals(selectedCategory, ignoreCase = true) }
        when (sortOption) {
            SortOption.FEATURED -> base.sortedByDescending { it.isFeatured }
            SortOption.PRICE_LOW -> base.sortedBy { it.pricePkr }
            SortOption.PRICE_HIGH -> base.sortedByDescending { it.pricePkr }
            SortOption.TOP_RATED -> base.sortedByDescending { it.rating }
        }
    }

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
                    text = "Categories",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = PureWhite
                )
                Text(
                    text = "${uiState.categories.size} curated departments · ${uiState.products.size} products",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrightGold
                )
            }
        }

        // Category horizontal filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("All Departments", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ObsidianBlack,
                        selectedLabelColor = BrightGold
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
            items(uiState.categories, key = { "chip_${it.id}" }) { cat ->
                FilterChip(
                    selected = selectedCategory.equals(cat.name, ignoreCase = true),
                    onClick = { onSelectCategory(cat.name) },
                    label = { Text(cat.name, maxLines = 1) },
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(cat.iconKey),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ObsidianBlack,
                        selectedLabelColor = BrightGold,
                        selectedLeadingIconColor = BrightGold
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Show rich department visual cards when viewing "All"
            if (selectedCategory == null) {
                item {
                    Text(
                        text = "Browse All Departments",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(uiState.categories.chunked(2), key = { "catrow_${it.first().id}" }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            val count = uiState.products.count { it.categoryName.equals(cat.name, true) }
                            DepartmentCard(
                                category = cat,
                                productCount = count,
                                onClick = { onSelectCategory(cat.name) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Sort row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedCategory ?: "All Products (${displayedProducts.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SortOption.entries) { opt ->
                        val active = opt == sortOption
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { sortOption = opt },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) ImperialGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) ImperialGold else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (active) {
                                    Icon(Icons.Rounded.Sort, null, tint = ImperialGold, modifier = Modifier.size(14.dp))
                                }
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onBackground
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (displayedProducts.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.Storefront,
                        title = "No Items Yet",
                        subtitle = "Add products to this category from the Admin Panel to display them here.",
                        actionLabel = "View All Departments",
                        onAction = { onSelectCategory(null) }
                    )
                }
            } else {
                items(displayedProducts.chunked(2), key = { "prodrow_${it.first().id}" }) { pair ->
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

@Composable
private fun DepartmentCard(
    category: CategoryEntity,
    productCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.25f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("dept_card_${category.name}")
    ) {
        ArlImage(
            imageKey = category.imageKey,
            contentDescription = category.name,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1
            )
            Text(
                text = "$productCount items · ${category.subtitle}",
                style = MaterialTheme.typography.bodySmall,
                color = BrightGold,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
