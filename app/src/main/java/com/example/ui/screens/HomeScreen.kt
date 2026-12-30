package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.ArlImage
import com.example.ui.ArlMartUiState
import com.example.ui.components.AffiliateDisclosureBanner
import com.example.ui.components.ArlBrandLogo
import com.example.ui.components.ArlProductCard
import com.example.ui.components.GoldObsidianGradientHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIcon
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCharcoal
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: ArlMartUiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onCategoryClick: (String?) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCart: () -> Unit
) {
    val filteredSearch = remember(uiState.products, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            uiState.products.filter {
                it.title.lowercase().contains(q) ||
                    it.brand.lowercase().contains(q) ||
                    it.categoryName.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }
        }
    }

    val featured = remember(uiState.products) { uiState.products.filter { it.isFeatured }.ifEmpty { uiState.products.take(6) } }
    val bestOffers = remember(uiState.products) { uiState.products.filter { it.isBestOffer || it.discountPercent > 0 }.sortedByDescending { it.discountPercent } }
    val trending = remember(uiState.products) { uiState.products.filter { it.isTrending }.ifEmpty { uiState.products.take(6) } }
    val newArrivals = remember(uiState.products) { uiState.products.filter { it.isNewArrival }.ifEmpty { uiState.products.take(6) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Obsidian Black Brand Header + Search Bar
        GoldObsidianGradientHeader {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ArlBrandLogo(showTagline = true, logoSize = 38.dp, lightOnDark = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationsCount > 0) {
                                        Badge(containerColor = BrightGold, contentColor = ObsidianBlack) {
                                            Text(
                                                "${uiState.unreadNotificationsCount}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = PureWhite,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenCart,
                            modifier = Modifier.testTag("home_cart_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.cartCount > 0) {
                                        Badge(containerColor = BrightGold, contentColor = ObsidianBlack) {
                                            Text(
                                                "${uiState.cartCount}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingBag,
                                    contentDescription = stringResource(R.string.cd_cart),
                                    tint = PureWhite,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                    }
                }

                // Luxury White Search Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = ImperialGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianInk.copy(alpha = 0.5f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianBlack),
                                cursorBrush = SolidColor(ImperialGold),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = onClearSearch) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = ObsidianInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (searchQuery.isNotBlank()) {
                item {
                    SectionHeader(
                        title = "Search Results",
                        subtitle = "${filteredSearch.size} matching items for \"$searchQuery\"",
                        actionLabel = "Clear",
                        onActionClick = onClearSearch,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                if (filteredSearch.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching products found",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try searching for phones, watches, shoes, or serum.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    items(filteredSearch.chunked(2)) { pair ->
                        ProductGridRow(
                            pair = pair,
                            wishlistIds = uiState.wishlistIds,
                            onProductClick = onProductClick,
                            onToggleWishlist = onToggleWishlist,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            } else {
                // Trust micro-ribbon
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianCharcoal)
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, null, tint = BrightGold, modifier = Modifier.size(14.dp))
                            Text("100% Authentic", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.LocalShipping, null, tint = BrightGold, modifier = Modifier.size(14.dp))
                            Text("Free COD Over Rs.10k", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Text("PAKISTAN", color = BrightGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    }
                }

                // Hero Banner Carousel
                if (uiState.activeBanners.isNotEmpty()) {
                    item {
                        HeroBannerCarousel(
                            banners = uiState.activeBanners,
                            onBannerClick = { banner -> onCategoryClick(banner.targetCategory.ifBlank { null }) }
                        )
                    }
                }

                // Quick Categories Strip
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Shop by Category",
                            actionLabel = "View All",
                            onActionClick = { onCategoryClick(null) }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.categories, key = { it.id }) { cat ->
                                QuickCategoryChip(
                                    category = cat,
                                    onClick = { onCategoryClick(cat.name) }
                                )
                            }
                        }
                    }
                }

                // Featured Products
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Featured Collection",
                            subtitle = "Curated luxury picks by ARL MART",
                            actionLabel = "Explore",
                            onActionClick = { onCategoryClick(null) }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(featured, key = { "feat_${it.id}" }) { product ->
                                ArlProductCard(
                                    product = product,
                                    isWishlisted = product.id in uiState.wishlistIds,
                                    onClick = { onProductClick(product) },
                                    onToggleWishlist = { onToggleWishlist(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.width(172.dp)
                                )
                            }
                        }
                    }
                }

                // Best Offers
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Best Offers",
                            subtitle = "Limited-time savings across Pakistan"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bestOffers, key = { "offer_${it.id}" }) { product ->
                                ArlProductCard(
                                    product = product,
                                    isWishlisted = product.id in uiState.wishlistIds,
                                    onClick = { onProductClick(product) },
                                    onToggleWishlist = { onToggleWishlist(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.width(172.dp)
                                )
                            }
                        }
                    }
                }

                // Trending Grid (2-column Amazon/Daraz style)
                item {
                    SectionHeader(
                        title = "Trending Now",
                        subtitle = "Most-wanted picks this week"
                    )
                }
                items(trending.chunked(2), key = { "trend_${it.first().id}" }) { pair ->
                    ProductGridRow(
                        pair = pair,
                        wishlistIds = uiState.wishlistIds,
                        onProductClick = onProductClick,
                        onToggleWishlist = onToggleWishlist,
                        onAddToCart = onAddToCart
                    )
                }

                // New Arrivals
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "New Arrivals",
                            subtitle = "Fresh drops added to the catalog"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(newArrivals, key = { "new_${it.id}" }) { product ->
                                ArlProductCard(
                                    product = product,
                                    isWishlisted = product.id in uiState.wishlistIds,
                                    onClick = { onProductClick(product) },
                                    onToggleWishlist = { onToggleWishlist(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.width(172.dp)
                                )
                            }
                        }
                    }
                }

                // Affiliate Disclosure & Brand Footer
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AffiliateDisclosureBanner()
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianBlack,
                            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ArlBrandLogo(showTagline = true, logoSize = 32.dp, lightOnDark = true)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Owner: Arslan Malik · Pakistan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold
                                )
                                Text(
                                    text = "Nationwide Cash on Delivery & Verified Partner Marketplace",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.65f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCarousel(
    banners: List<BannerEntity>,
    onBannerClick: (BannerEntity) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4800L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onBannerClick(banner) }
                    .testTag("hero_banner_$page")
            ) {
                ArlImage(
                    imageKey = banner.imageKey,
                    contentDescription = banner.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.90f),
                                    ObsidianBlack.copy(alpha = 0.62f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.72f)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (banner.badgeText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BrightGold
                        ) {
                            Text(
                                text = banner.badgeText,
                                color = ObsidianBlack,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = banner.title,
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        color = PureWhite,
                        maxLines = 2
                    )
                    Text(
                        text = banner.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = { onBannerClick(banner) },
                        modifier = Modifier.height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = ObsidianBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                    ) {
                        Text(banner.ctaText, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.ArrowForward, null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Animated gold dot indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(banners.size) { index ->
                val selected = pagerState.currentPage == index
                val width by animateDpAsState(if (selected) 22.dp else 7.dp, label = "dot_width")
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (selected) ImperialGold else MaterialTheme.colorScheme.outline)
                )
            }
        }
    }
}

@Composable
private fun QuickCategoryChip(
    category: CategoryEntity,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("quick_cat_${category.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = ObsidianBlack,
            border = BorderStroke(1.5.dp, BrightGold.copy(alpha = 0.7f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = categoryIcon(category.iconKey),
                    contentDescription = category.name,
                    tint = BrightGold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 13.sp,
            fontSize = 10.5.sp
        )
    }
}

@Composable
fun ProductGridRow(
    pair: List<ProductEntity>,
    wishlistIds: Set<Int>,
    onProductClick: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        pair.forEach { product ->
            ArlProductCard(
                product = product,
                isWishlisted = product.id in wishlistIds,
                onClick = { onProductClick(product) },
                onToggleWishlist = { onToggleWishlist(product) },
                onAddToCart = { onAddToCart(product) },
                modifier = Modifier.weight(1f)
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
