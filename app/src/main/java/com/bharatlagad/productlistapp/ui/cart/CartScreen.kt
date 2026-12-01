package com.bharatlagad.productlistapp.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.bharatlagad.productlistapp.domain.model.CartItem
import com.bharatlagad.productlistapp.domain.model.CartSummary
import java.text.NumberFormat
import java.util.Locale

private val CartInk = Color(0xFF18231F)
private val CartMuted = Color(0xFF727B76)
private val CartLeaf = Color(0xFF176B52)
private val CartWarm = Color(0xFFF0E9DC)

@Composable
fun CartScreen(
    summary: CartSummary,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onBrowseProducts: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (summary.isEmpty) {
        Column(
            modifier = modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Your cart is waiting", style = MaterialTheme.typography.headlineSmall, color = CartInk, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Add something you love and it’ll be here.", color = CartMuted)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onBrowseProducts, colors = ButtonDefaults.buttonColors(containerColor = CartLeaf)) {
                Text("Browse products")
            }
        }
        return
    }

    Column(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("${summary.totalUnits} ${if (summary.totalUnits == 1) "item" else "items"}",
                    style = MaterialTheme.typography.titleMedium, color = CartMuted, modifier = Modifier.padding(bottom = 2.dp))
            }
            items(summary.items, key = CartItem::productId) { item ->
                CartItemCard(item, onIncrement, onDecrement, onRemove)
            }
        }
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total units", color = CartMuted)
                    Text(summary.totalUnits.toString(), color = CartInk, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", style = MaterialTheme.typography.titleMedium, color = CartInk, fontWeight = FontWeight.Bold)
                    Text(summary.totalPrice.asCartPrice(), style = MaterialTheme.typography.titleLarge, color = CartInk, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("No checkout or payment in this demo.", style = MaterialTheme.typography.labelSmall, color = CartMuted)
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
            SubcomposeAsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.size(82.dp).clip(RoundedCornerShape(14.dp)).background(CartWarm),
                contentScale = ContentScale.Crop,
                loading = { Box(Modifier.fillMaxSize().background(CartWarm)) },
                error = { Box(Modifier.fillMaxSize().background(CartWarm), contentAlignment = Alignment.Center) { Text("Image", color = CartMuted, style = MaterialTheme.typography.labelSmall) } }
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = CartInk, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(item.unitPrice.asCartPrice(), style = MaterialTheme.typography.bodyMedium, color = CartMuted)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDecrement(item.productId) }, modifier = Modifier.size(36.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("−") }
                    Text(item.quantity.toString(), color = CartInk, fontWeight = FontWeight.SemiBold)
                    OutlinedButton(onClick = { onIncrement(item.productId) }, modifier = Modifier.size(36.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("+") }
                    Spacer(Modifier.weight(1f))
                    Text(item.lineTotal.asCartPrice(), color = CartInk, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                androidx.compose.material3.TextButton(onClick = { onRemove(item.productId) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text("Remove", color = CartLeaf, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun Double.asCartPrice(): String = NumberFormat.getCurrencyInstance(Locale.US).format(this)
