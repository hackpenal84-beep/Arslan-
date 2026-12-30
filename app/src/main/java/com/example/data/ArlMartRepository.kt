package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

private val Context.sessionDataStore by preferencesDataStore(name = "arl_mart_session")

data class SessionState(
    val userEmail: String? = null,
    val userName: String? = null,
    val isAdmin: Boolean = false,
    val darkModeOverride: Boolean = false
)

class ArlMartRepository(
    private val context: Context,
    private val dao: ArlMartDao
) {
    private val keyEmail = stringPreferencesKey("session_email")
    private val keyName = stringPreferencesKey("session_name")
    private val keyIsAdmin = booleanPreferencesKey("session_is_admin")
    private val keyDarkMode = booleanPreferencesKey("pref_dark_mode")

    val sessionFlow: Flow<SessionState> = context.sessionDataStore.data.map { prefs ->
        SessionState(
            userEmail = prefs[keyEmail],
            userName = prefs[keyName],
            isAdmin = prefs[keyIsAdmin] ?: false,
            darkModeOverride = prefs[keyDarkMode] ?: false
        )
    }

    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val banners: Flow<List<BannerEntity>> = dao.observeBanners()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val wishlistItems: Flow<List<WishlistItemEntity>> = dao.observeWishlistItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val supportTickets: Flow<List<SupportTicketEntity>> = dao.observeSupportTickets()
    val affiliateClicks: Flow<List<AffiliateClickEntity>> = dao.observeAffiliateClicks()
    val accounts: Flow<List<UserAccountEntity>> = dao.observeAccounts()

    fun observeReviews(productId: Int): Flow<List<ReviewEntity>> =
        dao.observeReviewsForProduct(productId)

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.categoryCount() == 0) {
            dao.insertCategories(SeedData.categories)
        }
        if (dao.bannerCount() == 0) {
            dao.insertBanners(SeedData.banners)
        }
        if (dao.productCount() == 0) {
            dao.insertProducts(SeedData.products)
            // Seed realistic initial reviews for the first product
            val allProducts = dao.observeProducts().first()
            val sampleReviews = allProducts.take(4).flatMap { product ->
                listOf(
                    ReviewEntity(
                        productId = product.id,
                        authorName = "Hamza Tariq · Lahore",
                        rating = 5,
                        comment = "Genuine packaging and super fast delivery. Looks even better in hand — worth every rupee."
                    ),
                    ReviewEntity(
                        productId = product.id,
                        authorName = "Ayesha Siddiqui · Karachi",
                        rating = 5,
                        comment = "ARL MART quality is unmatched. Clean unboxing experience and responsive customer care."
                    )
                )
            }
            dao.insertReviews(sampleReviews)
        }
        if (dao.notificationCount() == 0) {
            dao.insertNotifications(SeedData.notifications)
        }
        // Seed Owner Admin account securely with SHA-256 salted hash
        if (dao.findAccountByEmail("arslan@arlmart.pk") == null) {
            val salt = PasswordHasher.generateSalt()
            dao.insertAccount(
                UserAccountEntity(
                    fullName = "Arslan Malik",
                    email = "arslan@arlmart.pk",
                    phone = "+92 300 0000000",
                    city = "Lahore",
                    address = "ARL MART Headquarters, Gulberg III, Lahore",
                    passwordSalt = salt,
                    passwordHash = PasswordHasher.hash("ARL2026", salt),
                    isAdmin = true
                )
            )
        }
    }

    // Cart
    suspend fun addToCart(productId: Int, quantityDelta: Int = 1) {
        val existing = dao.getCartItem(productId)
        val newQty = (existing?.quantity ?: 0) + quantityDelta
        if (newQty <= 0) {
            dao.removeCartItem(productId)
        } else {
            dao.upsertCartItem(CartItemEntity(productId = productId, quantity = newQty))
        }
    }

    suspend fun setCartQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) dao.removeCartItem(productId)
        else dao.upsertCartItem(CartItemEntity(productId = productId, quantity = quantity))
    }

    suspend fun removeFromCart(productId: Int) = dao.removeCartItem(productId)
    suspend fun clearCart() = dao.clearCart()

    // Wishlist
    suspend fun toggleWishlist(productId: Int): Boolean {
        return if (dao.isWishlisted(productId) > 0) {
            dao.removeFromWishlist(productId)
            false
        } else {
            dao.addToWishlist(WishlistItemEntity(productId = productId))
            true
        }
    }

    // Orders
    suspend fun placeOrder(
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        shippingAddress: String,
        city: String,
        paymentMethod: String,
        itemsSummary: String,
        itemCount: Int,
        totalPkr: Long,
        clearCartAfter: Boolean
    ): OrderEntity {
        val code = "ARL-${(100000..999999).random()}"
        val order = OrderEntity(
            orderCode = code,
            userEmail = customerEmail.ifBlank { "guest@arlmart.pk" },
            customerName = customerName,
            customerPhone = customerPhone,
            shippingAddress = shippingAddress,
            city = city,
            paymentMethod = paymentMethod,
            itemsSummary = itemsSummary,
            itemCount = itemCount,
            totalPkr = totalPkr,
            status = "Confirmed"
        )
        dao.insertOrder(order)
        dao.insertNotification(
            NotificationEntity(
                title = "Order $code Confirmed",
                body = "Thank you for shopping at ARL MART. Total: ${formatPkr(totalPkr)} ($paymentMethod)."
            )
        )
        if (clearCartAfter) dao.clearCart()
        return order
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) =
        dao.updateOrderStatus(orderId, status)

    // Reviews
    suspend fun addReview(productId: Int, authorName: String, rating: Int, comment: String) {
        dao.insertReview(
            ReviewEntity(
                productId = productId,
                authorName = authorName.ifBlank { "Verified Buyer" },
                rating = rating.coerceIn(1, 5),
                comment = comment.trim()
            )
        )
        val reviews = dao.getReviewsForProductOnce(productId)
        if (reviews.isNotEmpty()) {
            val avg = reviews.map { it.rating }.average().toFloat()
            dao.updateProductRating(productId, avg, reviews.size)
        }
    }

    // Affiliate Tracking
    suspend fun trackAffiliateClick(product: ProductEntity) {
        val url = product.affiliateUrl.trim()
        if (url.isBlank()) return
        dao.incrementAffiliateClicks(product.id)
        dao.insertAffiliateClick(
            AffiliateClickEntity(
                productId = product.id,
                productTitle = product.title,
                sellerName = product.sellerName.ifBlank { "Partner Seller" },
                affiliateUrl = url
            )
        )
    }

    // Support & Notifications
    suspend fun submitSupportTicket(
        userName: String,
        userEmail: String,
        subject: String,
        message: String
    ) {
        dao.insertSupportTicket(
            SupportTicketEntity(
                userName = userName.ifBlank { "Guest Shopper" },
                userEmail = userEmail.ifBlank { "guest@arlmart.pk" },
                subject = subject.trim(),
                message = message.trim()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Support Ticket Received",
                body = "Arslan Malik's support desk received: \"$subject\". We will respond shortly."
            )
        )
    }

    suspend fun updateTicketStatus(ticketId: Int, status: String) =
        dao.updateTicketStatus(ticketId, status)

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    // Admin CRUD
    suspend fun saveProduct(product: ProductEntity): Long = dao.insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)

    suspend fun saveCategory(category: CategoryEntity) = dao.insertCategory(category)
    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    suspend fun saveBanner(banner: BannerEntity) = dao.insertBanner(banner)
    suspend fun updateBanner(banner: BannerEntity) = dao.updateBanner(banner)
    suspend fun deleteBanner(banner: BannerEntity) = dao.deleteBanner(banner)

    // Copy photo selected via Android zero-permission Photo Picker into app internal storage
    suspend fun savePickedImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val dest = File(dir, "img_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            "file://${dest.absolutePath}"
        }.getOrNull()
    }

    // Local Accounts (Signup, Login, Admin Login)
    suspend fun signUp(
        fullName: String,
        email: String,
        phone: String,
        city: String,
        address: String,
        password: String
    ): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        if (dao.findAccountByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val salt = PasswordHasher.generateSalt()
        val account = UserAccountEntity(
            fullName = fullName.trim().ifBlank { "ARL Shopper" },
            email = cleanEmail,
            phone = phone.trim(),
            city = city.trim().ifBlank { "Lahore" },
            address = address.trim(),
            passwordSalt = salt,
            passwordHash = PasswordHasher.hash(password, salt),
            isAdmin = false
        )
        dao.insertAccount(account)
        setSession(account)
        return Result.success(account)
    }

    suspend fun login(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val account = dao.findAccountByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Account not found. Please sign up first."))
        if (!PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        setSession(account)
        return Result.success(account)
    }

    suspend fun adminLogin(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val account = dao.findAccountByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Admin account not found."))
        if (!account.isAdmin) {
            return Result.failure(IllegalArgumentException("This account does not have Admin privileges."))
        }
        if (!PasswordHasher.verify(password, account.passwordSalt, account.passwordHash)) {
            return Result.failure(IllegalArgumentException("Invalid admin credentials."))
        }
        setSession(account)
        return Result.success(account)
    }

    suspend fun logout() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(keyEmail)
            prefs.remove(keyName)
            prefs[keyIsAdmin] = false
        }
    }

    suspend fun toggleDarkMode() {
        context.sessionDataStore.edit { prefs ->
            val current = prefs[keyDarkMode] ?: false
            prefs[keyDarkMode] = !current
        }
    }

    suspend fun updateAccountProfile(account: UserAccountEntity) {
        dao.updateAccount(account)
        setSession(account)
    }

    private suspend fun setSession(account: UserAccountEntity) {
        context.sessionDataStore.edit { prefs ->
            prefs[keyEmail] = account.email
            prefs[keyName] = account.fullName
            prefs[keyIsAdmin] = account.isAdmin
        }
    }

    companion object {
        fun formatPkr(amount: Long): String {
            val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
            return "Rs. $formatted"
        }
    }
}
