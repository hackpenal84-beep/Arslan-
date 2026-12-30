package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.ArlMartViewModel
import com.example.ui.BottomTab
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CustomerSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.ArlMartTheme
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ArlMartViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val useDark = uiState.session.darkModeOverride || isSystemInDarkTheme()

            ArlMartTheme(darkTheme = useDark) {
                ArlMartRootApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItemSpec(
    val tab: BottomTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavItems = listOf(
    NavItemSpec(BottomTab.HOME, "HOME", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(BottomTab.CATEGORIES, "CATEGORIES", Icons.Rounded.Category, Icons.Outlined.Category, "nav_categories"),
    NavItemSpec(BottomTab.WISHLIST, "WISHLIST", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_wishlist"),
    NavItemSpec(BottomTab.CART, "CART", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_cart"),
    NavItemSpec(BottomTab.PROFILE, "PROFILE", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
private fun ArlMartRootApp(viewModel: ArlMartViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val buyNowProduct by viewModel.buyNowProduct.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentScreen == AppScreen.MainTabs) {
                NavigationBar(
                    containerColor = ObsidianBlack,
                    contentColor = PureWhite,
                    tonalElevation = 6.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = selectedTab == item.tab
                        val badgeCount = when (item.tab) {
                            BottomTab.CART -> uiState.cartCount
                            BottomTab.WISHLIST -> uiState.wishlistProducts.size
                            else -> 0
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (badgeCount > 0) {
                                            Badge(
                                                containerColor = BrightGold,
                                                contentColor = ObsidianBlack
                                            ) {
                                                Text(
                                                    text = if (badgeCount > 99) "99+" else "$badgeCount",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontSize = 9.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrightGold,
                                selectedTextColor = BrightGold,
                                unselectedIconColor = PureWhite.copy(alpha = 0.65f),
                                unselectedTextColor = PureWhite.copy(alpha = 0.65f),
                                indicatorColor = ObsidianElevated
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    AppScreen.MainTabs -> {
                        when (selectedTab) {
                            BottomTab.HOME -> HomeScreen(
                                uiState = uiState,
                                searchQuery = searchQuery,
                                onSearchChange = viewModel::updateSearchQuery,
                                onClearSearch = viewModel::clearSearch,
                                onProductClick = { viewModel.navigateTo(AppScreen.ProductDetail(it.id)) },
                                onCategoryClick = { viewModel.openCategory(it) },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onAddToCart = viewModel::addToCart,
                                onOpenNotifications = { viewModel.navigateTo(AppScreen.Notifications) },
                                onOpenCart = { viewModel.selectTab(BottomTab.CART) }
                            )
                            BottomTab.CATEGORIES -> CategoriesScreen(
                                uiState = uiState,
                                selectedCategory = selectedCategory,
                                onSelectCategory = viewModel::selectCategoryFilter,
                                onProductClick = { viewModel.navigateTo(AppScreen.ProductDetail(it.id)) },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onAddToCart = viewModel::addToCart
                            )
                            BottomTab.WISHLIST -> WishlistScreen(
                                uiState = uiState,
                                onProductClick = { viewModel.navigateTo(AppScreen.ProductDetail(it.id)) },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onAddToCart = viewModel::addToCart,
                                onExploreShopping = { viewModel.selectTab(BottomTab.HOME) }
                            )
                            BottomTab.CART -> CartScreen(
                                uiState = uiState,
                                onProductClick = { viewModel.navigateTo(AppScreen.ProductDetail(it.id)) },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemove = viewModel::removeFromCart,
                                onCheckout = viewModel::startCartCheckout,
                                onContinueShopping = { viewModel.selectTab(BottomTab.HOME) }
                            )
                            BottomTab.PROFILE -> ProfileScreen(
                                uiState = uiState,
                                onOpenAuth = { viewModel.navigateTo(AppScreen.Auth) },
                                onLogout = viewModel::logout,
                                onOpenOrders = { viewModel.navigateTo(AppScreen.OrderHistory) },
                                onOpenWishlist = { viewModel.selectTab(BottomTab.WISHLIST) },
                                onOpenSupport = { viewModel.navigateTo(AppScreen.CustomerSupport) },
                                onOpenNotifications = { viewModel.navigateTo(AppScreen.Notifications) },
                                onOpenAdmin = {
                                    if (uiState.currentUser?.isAdmin == true) {
                                        viewModel.navigateTo(AppScreen.AdminDashboard)
                                    } else {
                                        viewModel.navigateTo(AppScreen.AdminLogin)
                                    }
                                },
                                onToggleDarkMode = viewModel::toggleDarkMode
                            )
                        }
                    }

                    is AppScreen.ProductDetail -> {
                        val product = uiState.products.find { it.id == screen.productId }
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                isWishlisted = product.id in uiState.wishlistIds,
                                reviewsFlow = remember(product.id) { viewModel.observeReviews(product.id) },
                                currentUserName = uiState.currentUser?.fullName,
                                onBack = viewModel::navigateBack,
                                onToggleWishlist = { viewModel.toggleWishlist(product) },
                                onAddToCart = { viewModel.addToCart(product) },
                                onBuyNow = { viewModel.startBuyNow(product) },
                                onAffiliateClick = { viewModel.trackAffiliateClick(product) },
                                onSubmitReview = { author, rating, comment ->
                                    viewModel.submitReview(product.id, author, rating, comment)
                                },
                                onNotify = viewModel::emitToast
                            )
                        } else {
                            viewModel.navigateBack()
                        }
                    }

                    AppScreen.Checkout -> CheckoutScreen(
                        uiState = uiState,
                        buyNowProduct = buyNowProduct,
                        onBack = viewModel::navigateBack,
                        onPlaceOrder = { name, phone, address, city, payment ->
                            viewModel.placeOrder(name, phone, address, city, payment) {}
                        }
                    )

                    AppScreen.Notifications -> NotificationsScreen(
                        uiState = uiState,
                        onBack = viewModel::navigateBack,
                        onMarkAllRead = viewModel::markAllNotificationsRead
                    )

                    AppScreen.OrderHistory -> OrderHistoryScreen(
                        uiState = uiState,
                        onBack = viewModel::navigateBack,
                        onStartShopping = { viewModel.selectTab(BottomTab.HOME) }
                    )

                    AppScreen.CustomerSupport -> CustomerSupportScreen(
                        uiState = uiState,
                        onBack = viewModel::navigateBack,
                        onSubmitTicket = viewModel::submitSupportTicket
                    )

                    AppScreen.Auth -> AuthScreen(
                        onBack = viewModel::navigateBack,
                        onLogin = viewModel::login,
                        onSignUp = viewModel::signUp
                    )

                    AppScreen.AdminLogin -> AdminLoginScreen(
                        onBack = viewModel::navigateBack,
                        onAdminLogin = viewModel::adminLogin
                    )

                    AppScreen.AdminDashboard -> AdminDashboardScreen(
                        uiState = uiState,
                        onBack = viewModel::navigateBack,
                        onSaveProduct = viewModel::saveProduct,
                        onDeleteProduct = viewModel::deleteProduct,
                        onSaveCategory = viewModel::saveCategory,
                        onDeleteCategory = viewModel::deleteCategory,
                        onSaveBanner = viewModel::saveBanner,
                        onToggleBanner = viewModel::toggleBannerActive,
                        onDeleteBanner = viewModel::deleteBanner,
                        onUpdateOrderStatus = viewModel::updateOrderStatus,
                        onPersistPickedImage = viewModel::persistPickedImage
                    )
                }
            }
        }
    }
}
