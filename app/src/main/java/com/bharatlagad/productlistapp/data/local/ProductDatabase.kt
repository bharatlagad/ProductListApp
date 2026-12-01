package com.bharatlagad.productlistapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ProductEntity::class, CartItemEntity::class], version = 2, exportSchema = false)
abstract class ProductDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `cart_items` (
                        `productId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `imageUrl` TEXT NOT NULL,
                        `unitPrice` REAL NOT NULL,
                        `quantity` INTEGER NOT NULL,
                        PRIMARY KEY(`productId`)
                    )""".trimIndent()
                )
            }
        }
    }
}
