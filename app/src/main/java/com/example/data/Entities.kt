package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconKey: String,
    val imageKey: String,
    val subtitle: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val pricePkr: Long,
    val originalPricePkr: Long,
    val categoryName: String,
    val imageKey: String,
    val rating: Float,
    val reviewCount: Int,
    val stock: Int,
    val brand: String,
    val badge: String = "",
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isBestOffer: Boolean = false,
    val isNewArrival: Boolean = false,
    val affiliateUrl: String = "",
    val sellerName: String = "ARL MART Official",
    val affiliateClicks: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val discountPercent: Int
        get() = if (originalPricePkr > pricePkr && originalPricePkr > 0) {
            (((originalPricePkr - pricePkr) * 100.0) / originalPricePkr).toInt()
        } else 0
}

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val ctaText: String,
    val targetCategory: String,
    val imageKey: String,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderCode: String,
    val userEmail: String,
    val customerName: String,
    val customerPhone: String,
    val shippingAddress: String,
    val city: String,
    val paymentMethod: String,
    val itemsSummary: String,
    val itemCount: Int,
    val totalPkr: Long,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val userEmail: String,
    val subject: String,
    val message: String,
    val status: String = "Open",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "affiliate_clicks")
data class AffiliateClickEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productTitle: String,
    val sellerName: String,
    val affiliateUrl: String,
    val clickedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val city: String = "Lahore",
    val address: String = "",
    val passwordSalt: String,
    val passwordHash: String,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
