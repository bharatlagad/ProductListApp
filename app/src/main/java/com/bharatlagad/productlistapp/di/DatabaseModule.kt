package com.bharatlagad.productlistapp.di

import android.content.Context
import androidx.room.Room
import com.bharatlagad.productlistapp.data.local.CartDao
import com.bharatlagad.productlistapp.data.local.ProductDao
import com.bharatlagad.productlistapp.data.local.ProductDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideProductDatabase(@ApplicationContext context: Context): ProductDatabase =
        Room.databaseBuilder(context, ProductDatabase::class.java, "products.db")
            .addMigrations(ProductDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideProductDao(database: ProductDatabase): ProductDao = database.productDao()

    @Provides
    fun provideCartDao(database: ProductDatabase): CartDao = database.cartDao()
}
