package com.bharatlagad.productlistapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import com.bharatlagad.productlistapp.ui.products.ProductsApp
import com.bharatlagad.productlistapp.ui.products.ProductsViewModel
import com.bharatlagad.productlistapp.ui.cart.CartViewModel
import com.bharatlagad.productlistapp.ui.theme.ProductListAppTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val productsViewModel = ViewModelProvider(this)[ProductsViewModel::class.java]
        val cartViewModel = ViewModelProvider(this)[CartViewModel::class.java]
        setContent {
            ProductListAppTheme {
                ProductsApp(productsViewModel, cartViewModel)
            }
        }
    }
}
