package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AffiliateClickEntity
import com.example.data.ArlMartDatabase
import com.example.data.ArlMartRepository
import com.example.data.BannerEntity
import com.example.data.CartItemEntity
import com.example.data.CategoryEntity
import com.example.data.NotificationEntity
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.data.ReviewEntity
import com.example.data.SessionState
import com.example.data.SupportTicketEntity
import com.example.data.UserAccountEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BottomTab {
    HOME, CATEGORIES, WISHLIST, CART, PROFILE
}

sealed interface AppScreen {
    data object MainTabs : AppScreen
    data class ProductDetail(val productId: Int) : AppScreen
    data object Checkout : AppScreen
    data object Notifications : AppScreen
    data object OrderHistory : AppScreen
    data object CustomerSupport : AppScreen
    data object Auth : AppScreen
    data object AdminLogin : AppScreen
    data object AdminDashboard : AppScreen
}

data class CartProductRow(
    val product: ProductEntity,
    val quantity: Int
) {
    val lineTotal: Long get() = product.pricePkr * quantity
}

data class ArlMartUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val cartRows: List<CartProductRow> = emptyList(),
    val wishlistProducts: List<ProductEntity> = emptyList(),
    val wishlistIds: Set<Int> = emptySet(),
    val orders: List<OrderEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val affiliateClicks: List<AffiliateClickEntity> = emptyList(),
    val accounts: List<UserAccountEntity> = emptyList(),
    val session: SessionState = SessionState(),
    val currentUser: UserAccountEntity? = null,
    val isReady: Boolean = false
) {
    val cartCount: Int get() = cartRows.sumOf { it.quantity }
    val cartSubtotal: Long get() = cartRows.sumOf { it.lineTotal }
    val deliveryFee: Long get() = if (cartSubtotal == 0L || cartSubtotal >= 10000L) 0L else 299L
    val cartTotal: Long get() = cartSubtotal + deliveryFee
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
    val activeBanners: List<BannerEntity> get() = banners.filter { it.isActive }
    val totalRevenuePkr: Long get() = orders.sumOf { it.totalPkr }
    val totalAffiliateClicks: Int get() = affiliateClicks.size
}

private data class CatalogBundle(
    val categories: List<CategoryEntity>,
    val products: List<ProductEntity>,
    val banners: List<BannerEntity>,
    val cart: List<CartItemEntity>,
    val wishlistIds: Set<Int>
)

private data class OpsBundle(
    val orders: List<OrderEntity>,
    val notifications: List<NotificationEntity>,
    val tickets: List<SupportTicketEntity>,
    val affiliateClicks: List<AffiliateClickEntity>,
    val accounts: List<UserAccountEntity>
)

class ArlMartViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val dao = ArlMartDatabase.getInstance(application).arlMartDao()
    val repository = ArlMartRepository(application, dao)

    private val _selectedTab = MutableStateFlow(BottomTab.HOME)
    val selectedTab: StateFlow<BottomTab> = _selectedTab.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.MainTabs))
    val currentScreen: StateFlow<AppScreen> = _backStack
        .combine(_selectedTab) { stack, _ -> stack.lastOrNull() ?: AppScreen.MainTabs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppScreen.MainTabs)

    val canNavigateBack: Boolean get() = _backStack.value.size > 1

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _buyNowProduct = MutableStateFlow<ProductEntity?>(null)
    val buyNowProduct: StateFlow<ProductEntity?> = _buyNowProduct.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val catalogFlow = combine(
        repository.categories,
        repository.products,
        repository.banners,
        repository.cartItems,
        repository.wishlistItems
    ) { cats, prods, bans, cart, wish ->
        CatalogBundle(
            categories = cats,
            products = prods,
            banners = bans,
            cart = cart,
            wishlistIds = wish.map { it.productId }.toSet()
        )
    }

    private val opsFlow = combine(
        repository.orders,
        repository.notifications,
        repository.supportTickets,
        repository.affiliateClicks,
        repository.accounts
    ) { orders, notifs, tickets, clicks, accounts ->
        OpsBundle(orders, notifs, tickets, clicks, accounts)
    }

    val uiState: StateFlow<ArlMartUiState> = combine(
        catalogFlow,
        opsFlow,
        repository.sessionFlow
    ) { catalog, ops, session ->
        val prodById = catalog.products.associateBy { it.id }
        val cartRows = catalog.cart.mapNotNull { item ->
            prodById[item.productId]?.let { CartProductRow(it, item.quantity) }
        }
        val wishlistProds = catalog.products.filter { it.id in catalog.wishlistIds }
        val matchedUser = session.userEmail?.let { email ->
            ops.accounts.find { it.email.equals(email, ignoreCase = true) }
        }
        ArlMartUiState(
            categories = catalog.categories,
            products = catalog.products,
            banners = catalog.banners,
            cartRows = cartRows,
            wishlistProducts = wishlistProds,
            wishlistIds = catalog.wishlistIds,
            orders = ops.orders,
            notifications = ops.notifications,
            supportTickets = ops.tickets,
            affiliateClicks = ops.affiliateClicks,
            accounts = ops.accounts,
            session = session,
            currentUser = matchedUser,
            isReady = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArlMartUiState())

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    // Navigation helpers
    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
        _backStack.value = listOf(AppScreen.MainTabs)
    }

    fun openCategory(categoryName: String?) {
        _selectedCategoryFilter.value = categoryName
        _selectedTab.value = BottomTab.CATEGORIES
        _backStack.value = listOf(AppScreen.MainTabs)
    }

    fun navigateTo(screen: AppScreen) {
        val current = _backStack.value
        if (current.lastOrNull() != screen) {
            _backStack.value = current + screen
        }
    }

    fun navigateBack() {
        val current = _backStack.value
        if (current.size > 1) {
            val popped = current.dropLast(1)
            if (current.lastOrNull() == AppScreen.Checkout) {
                _buyNowProduct.value = null
            }
            _backStack.value = popped
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun selectCategoryFilter(name: String?) {
        _selectedCategoryFilter.value = name
    }

    // Shopping actions
    fun addToCart(product: ProductEntity) {
        viewModelScope.launch {
            repository.addToCart(product.id, 1)
            emitToast("Added to Cart: ${product.title}")
        }
    }

    fun updateCartQuantity(productId: Int, newQty: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, newQty)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            emitToast("Removed from Cart")
        }
    }

    fun toggleWishlist(product: ProductEntity) {
        viewModelScope.launch {
            val added = repository.toggleWishlist(product.id)
            emitToast(if (added) "Saved to Wishlist" else "Removed from Wishlist")
        }
    }

    fun startBuyNow(product: ProductEntity) {
        _buyNowProduct.value = product
        navigateTo(AppScreen.Checkout)
    }

    fun startCartCheckout() {
        _buyNowProduct.value = null
        navigateTo(AppScreen.Checkout)
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        city: String,
        paymentMethod: String,
        onSuccess: (OrderEntity) -> Unit
    ) {
        viewModelScope.launch {
            val single = _buyNowProduct.value
            val state = uiState.value
            val summary: String
            val count: Int
            val total: Long
            if (single != null) {
                summary = "1× ${single.title}"
                count = 1
                total = single.pricePkr + if (single.pricePkr >= 10000L) 0L else 299L
            } else {
                summary = state.cartRows.joinToString(", ") { "${it.quantity}× ${it.product.title}" }
                count = state.cartCount
                total = state.cartTotal
            }
            if (count <= 0) {
                emitToast("Your cart is empty.")
                return@launch
            }
            val order = repository.placeOrder(
                customerName = customerName.ifBlank { state.currentUser?.fullName ?: "Guest Customer" },
                customerEmail = state.currentUser?.email ?: "guest@arlmart.pk",
                customerPhone = customerPhone,
                shippingAddress = shippingAddress,
                city = city,
                paymentMethod = paymentMethod,
                itemsSummary = summary,
                itemCount = count,
                totalPkr = total,
                clearCartAfter = single == null
            )
            _buyNowProduct.value = null
            emitToast("Order ${order.orderCode} placed successfully!")
            onSuccess(order)
            _backStack.value = listOf(AppScreen.MainTabs, AppScreen.OrderHistory)
        }
    }

    fun observeReviews(productId: Int): Flow<List<ReviewEntity>> =
        repository.observeReviews(productId)

    fun submitReview(productId: Int, author: String, rating: Int, comment: String) {
        if (comment.isBlank()) {
            emitToast("Please write a short review first.")
            return
        }
        viewModelScope.launch {
            repository.addReview(productId, author, rating, comment)
            emitToast("Thank you for your review!")
        }
    }

    fun trackAffiliateClick(product: ProductEntity) {
        viewModelScope.launch {
            repository.trackAffiliateClick(product)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun submitSupportTicket(name: String, email: String, subject: String, message: String) {
        if (subject.isBlank() || message.isBlank()) {
            emitToast("Please enter both subject and message.")
            return
        }
        viewModelScope.launch {
            repository.submitSupportTicket(name, email, subject, message)
            emitToast("Support ticket submitted to ARL MART Care.")
        }
    }

    // Auth
    fun signUp(
        fullName: String,
        email: String,
        phone: String,
        city: String,
        address: String,
        password: String,
        onResult: (Result<UserAccountEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.signUp(fullName, email, phone, city, address, password)
            if (res.isSuccess) {
                emitToast("Welcome to ARL MART, ${res.getOrNull()?.fullName}!")
                navigateBack()
            }
            onResult(res)
        }
    }

    fun login(
        email: String,
        password: String,
        onResult: (Result<UserAccountEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.login(email, password)
            if (res.isSuccess) {
                emitToast("Signed in as ${res.getOrNull()?.fullName}")
                navigateBack()
            }
            onResult(res)
        }
    }

    fun adminLogin(
        email: String,
        password: String,
        onResult: (Result<UserAccountEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.adminLogin(email, password)
            if (res.isSuccess) {
                emitToast("Admin access unlocked — Welcome, Arslan Malik")
                val stack = _backStack.value.dropLast(1)
                _backStack.value = stack + AppScreen.AdminDashboard
            }
            onResult(res)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            emitToast("Signed out")
            if (_backStack.value.lastOrNull() == AppScreen.AdminDashboard) {
                navigateBack()
            }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.toggleDarkMode()
        }
    }

    // Admin actions
    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (product.id == 0) {
                repository.saveProduct(product)
                emitToast("Product added to catalog")
            } else {
                repository.updateProduct(product)
                emitToast("Product updated")
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            emitToast("Deleted \"${product.title}\"")
        }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.saveCategory(category)
            emitToast("Category saved")
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            emitToast("Category deleted")
        }
    }

    fun saveBanner(banner: BannerEntity) {
        viewModelScope.launch {
            if (banner.id == 0) repository.saveBanner(banner) else repository.updateBanner(banner)
            emitToast("Banner saved")
        }
    }

    fun toggleBannerActive(banner: BannerEntity) {
        viewModelScope.launch {
            repository.updateBanner(banner.copy(isActive = !banner.isActive))
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.deleteBanner(banner)
            emitToast("Banner deleted")
        }
    }

    fun updateOrderStatus(orderId: Int, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
            emitToast("Order marked $status")
        }
    }

    fun updateTicketStatus(ticketId: Int, status: String) {
        viewModelScope.launch {
            repository.updateTicketStatus(ticketId, status)
            emitToast("Ticket marked $status")
        }
    }

    suspend fun persistPickedImage(uri: Uri): String? =
        repository.savePickedImageToInternalStorage(uri)

    fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }
}
