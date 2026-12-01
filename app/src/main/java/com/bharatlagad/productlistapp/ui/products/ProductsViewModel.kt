package com.bharatlagad.productlistapp.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isFromCache: Boolean = false
)

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val getProducts: GetProductsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, isFromCache = false)
            try {
                val result = getProducts()
                _uiState.value = ProductsUiState(
                    products = result.products,
                    isLoading = false,
                    errorMessage = result.message,
                    isFromCache = result.isFromCache
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.value = ProductsUiState(
                    isLoading = false,
                    errorMessage = error.message ?: "Something went wrong. Please try again."
                )
            }
        }
    }
}
