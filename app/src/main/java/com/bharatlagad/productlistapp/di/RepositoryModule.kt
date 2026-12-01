package com.bharatlagad.productlistapp.di

import com.bharatlagad.productlistapp.data.ProductRepositoryImpl
import com.bharatlagad.productlistapp.data.cart.CartRepositoryImpl
import com.bharatlagad.productlistapp.domain.repository.CartRepository
import com.bharatlagad.productlistapp.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProductRepository(repository: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(repository: CartRepositoryImpl): CartRepository
}
