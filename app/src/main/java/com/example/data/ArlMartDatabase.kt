package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        BannerEntity::class,
        CartItemEntity::class,
        WishlistItemEntity::class,
        OrderEntity::class,
        ReviewEntity::class,
        NotificationEntity::class,
        SupportTicketEntity::class,
        AffiliateClickEntity::class,
        UserAccountEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ArlMartDatabase : RoomDatabase() {
    abstract fun arlMartDao(): ArlMartDao

    companion object {
        @Volatile
        private var INSTANCE: ArlMartDatabase? = null

        fun getInstance(context: Context): ArlMartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArlMartDatabase::class.java,
                    "arl_mart.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
