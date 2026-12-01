package com.bharatlagad.productlistapp.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharatlagad.productlistapp.domain.model.CartSummary
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.usecase.cart.AddProductToCartUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.DecrementCartItemUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.IncrementCartItemUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.ObserveCartUseCase
import com.bharatlagad.productlistapp.domain.usecase.cart.RemoveCartItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class CartViewModel @Inject constructor(
    observeCart: ObserveCartUseCase,
    private val addProduct: AddProductToCartUseCase,
    private val incrementItem: IncrementCartItemUseCase,
    private val decrementItem: DecrementCartItemUseCase,
    private val removeItem: RemoveCartItemUseCase
) : ViewModel() {
    val cart: StateFlow<CartSummary> = observeCart()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartSummary())

    fun add(product: Product) = viewModelScope.launch { addProduct(product) }
    fun increment(productId: Int) = viewModelScope.launch { incrementItem(productId) }
    fun decrement(productId: Int) = viewModelScope.launch { decrementItem(productId) }
    fun remove(productId: Int) = viewModelScope.launch { removeItem(productId) }
}
