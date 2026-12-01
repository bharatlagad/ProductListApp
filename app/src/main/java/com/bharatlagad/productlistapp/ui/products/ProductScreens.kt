package com.bharatlagad.productlistapp.ui.products

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.bharatlagad.productlistapp.domain.model.Product
import com.bharatlagad.productlistapp.domain.model.ProductReview
import com.bharatlagad.productlistapp.ui.cart.CartScreen
import com.bharatlagad.productlistapp.ui.cart.CartViewModel
import java.text.NumberFormat
import java.util.Locale

private val Canvas = Color(0xFFF7F7F3)
private val Ink = Color(0xFF18231F)
private val Muted = Color(0xFF727B76)
private val Leaf = Color(0xFF176B52)
private val PaleLeaf = Color(0xFFE7F1EC)
private val Warm = Color(0xFFF0E9DC)
private val Star = Color(0xFFE5A83B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsApp(viewModel: ProductsViewModel, cartViewModel: CartViewModel) {
    val state by viewModel.uiState.collectAsState()
    val cart by cartViewModel.cart.collectAsState()
    var selectedProductId by rememberSaveable { mutableIntStateOf(-1) }
    var showingCart by rememberSaveable { mutableStateOf(false) }
    val selectedProduct = state.products.firstOrNull { it.id == selectedProductId }
    BackHandler(enabled = showingCart || selectedProductId != -1) {
        if (showingCart) showingCart = false else selectedProductId = -1
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when { showingCart -> "YOUR CART"; selectedProduct != null -> "PRODUCT DETAILS"; else -> "PRODUCTS" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Leaf,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = when { showingCart -> "The Good Things"; else -> selectedProduct?.title ?: "The Good Things" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (showingCart || selectedProductId != -1) {
                        IconButton(onClick = { if (showingCart) showingCart = false else selectedProductId = -1 }) {
                            Text("‹", fontSize = 34.sp, color = Ink, lineHeight = 34.sp)
                        }
                    }
                },
                actions = {
                    androidx.compose.material3.TextButton(onClick = { showingCart = true; selectedProductId = -1 }) {
                        Text("Cart · ${cart.totalUnits}", color = Leaf, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Canvas)
            )
        }
    ) { innerPadding ->
        if (showingCart) {
            CartScreen(
                summary = cart,
                onIncrement = cartViewModel::increment,
                onDecrement = cartViewModel::decrement,
                onRemove = cartViewModel::remove,
                onBrowseProducts = { showingCart = false },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (selectedProductId != -1 && selectedProduct != null) {
            ProductDetailScreen(
                product = selectedProduct,
                modifier = Modifier.padding(innerPadding),
                onBack = { selectedProductId = -1 },
                onAddToCart = cartViewModel::add
            )
        } else {
            ProductListScreen(
                products = state.products,
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                isFromCache = state.isFromCache,
                onRetry = viewModel::loadProducts,
                onProductClick = { selectedProductId = it.id },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ProductListScreen(
    products: List<Product>,
    isLoading: Boolean,
    errorMessage: String?,
    isFromCache: Boolean,
    onRetry: () -> Unit,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    val categories = remember(products) {
        listOf("All") + products.map(Product::category).filter(String::isNotBlank).distinct().sorted()
    }
    val visibleProducts = remember(products, search, category) {
        products.filter { product ->
            val matchesSearch = search.isBlank() || listOf(
                product.title,
                product.description,
                product.brand.orEmpty(),
                product.category
            ).any { it.contains(search.trim(), ignoreCase = true) }
            val matchesCategory = category == "All" || product.category.equals(category, ignoreCase = true)
            matchesSearch && matchesCategory
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 6.dp,
            bottom = 28.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)) {
                Text(
                    text = "Find something\nyou’ll love.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 37.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Thoughtful picks for everyday living.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search products or brands", color = Muted) },
                leadingIcon = { Text("⌕", fontSize = 24.sp, color = Muted) },
                shape = RoundedCornerShape(18.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFE6E8E3),
                    focusedBorderColor = Leaf
                )
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category.equals(item, ignoreCase = true),
                        onClick = { category = item },
                        label = { Text(if (item == "All") item else item.toDisplayName()) },
                        shape = RoundedCornerShape(50)
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Popular right now", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (isLoading) "Loading" else "${visibleProducts.size} items",
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted
                )
            }
        }

        if (products.isNotEmpty() && errorMessage != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isFromCache) PaleLeaf else Warm
                ) {
                    Text(
                        text = errorMessage,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFromCache) Leaf else Muted
                    )
                }
            }
        }

        if (isLoading && products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadingState(Modifier.fillMaxWidth().padding(vertical = 58.dp))
            }
        } else if (errorMessage != null && products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MessageState(
                    title = "We couldn’t load the collection",
                    message = errorMessage,
                    actionLabel = "Try again",
                    onAction = onRetry
                )
            }
        } else if (visibleProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MessageState(
                    title = if (products.isEmpty()) "No products yet" else "No matches found",
                    message = if (products.isEmpty()) "The collection is empty right now." else "Try another search or category.",
                    actionLabel = if (products.isEmpty()) "Refresh" else null,
                    onAction = if (products.isEmpty()) onRetry else null
                )
            }
        } else {
            items(visibleProducts, key = Product::id) { product ->
                ProductCard(product = product, onClick = { onProductClick(product) })
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.96f)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Warm),
                contentAlignment = Alignment.Center
            ) {
                ProductImage(
                    url = product.thumbnail.takeIf(String::isNotBlank) ?: product.gallery.firstOrNull(),
                    title = product.title,
                    modifier = Modifier.fillMaxSize()
                )
                if (product.discountPercentage > 0) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(9.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.94f)
                    ) {
                        Text(
                            text = "-${product.discountPercentage.toInt()}%",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Leaf,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 14.dp)) {
                Text(
                    text = (product.brand ?: product.category).ifBlank { "Curated find" }.toDisplayName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Leaf,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.discountedPrice.asPrice(),
                        style = MaterialTheme.typography.titleSmall,
                        color = Ink,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.discountPercentage > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = product.price.asPrice(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ProductDetailScreen(
    product: Product,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onAddToCart: (Product) -> Unit
) {
    var photoIndex by rememberSaveable(product.id) { mutableIntStateOf(0) }
    val gallery = product.gallery
    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Warm),
                    contentAlignment = Alignment.Center
                ) {
                    ProductImage(
                        url = gallery.getOrNull(photoIndex),
                        title = product.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                        color = Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (gallery.isEmpty()) "Image unavailable" else "${photoIndex + 1} / ${gallery.size}",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Ink
                        )
                    }
                }
                if (gallery.size > 1) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        gallery.forEachIndexed { index, url ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Warm)
                                    .clickable { photoIndex = index }
                            ) {
                                ProductImage(url, product.title, Modifier.fillMaxSize())
                                if (photoIndex == index) {
                                    Box(Modifier.fillMaxSize().background(Leaf.copy(alpha = 0.16f)))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    InfoPill(product.category.toDisplayName())
                    InfoPill(product.availabilityStatus.ifBlank { if (product.stock > 0) "In stock" else "Out of stock" })
                }
                Text(product.title, style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold)
                Text(
                    text = product.brand?.let { "by $it" } ?: "A thoughtful find",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(product.discountedPrice.asPrice(), style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold)
                    if (product.discountPercentage > 0) {
                        Text(product.price.asPrice(), style = MaterialTheme.typography.bodyMedium, color = Muted, textDecoration = TextDecoration.LineThrough)
                        InfoPill("${product.discountPercentage}% off")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★", color = Star, fontSize = 18.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("${product.rating}  ·  ${product.stock} in stock", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }

        item {
            DetailSection(title = "About this product") {
                Text(product.description.ifBlank { "No description provided." }, style = MaterialTheme.typography.bodyMedium, color = Muted, lineHeight = 23.sp)
                if (product.tags.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.tags.forEach { InfoPill(it.toDisplayName()) }
                    }
                }
            }
        }

        item {
            DetailSection(title = "Product information") {
                DetailRow("Product ID", product.id.toString())
                DetailRow("Brand", product.brand ?: "Not specified")
                DetailRow("Category", product.category.toDisplayName())
                DetailRow("SKU", product.sku.ifBlank { "Not specified" })
                DetailRow("Availability", product.availabilityStatus.ifBlank { if (product.stock > 0) "In stock" else "Out of stock" })
                DetailRow("Stock", product.stock.toString())
                DetailRow("Minimum order", product.minimumOrderQuantity.toString())
                DetailRow("Weight", product.weight.toString())
                product.dimensions?.let {
                    DetailRow("Dimensions (W × H × D)", "${it.width} × ${it.height} × ${it.depth}")
                }
            }
        }

        item {
            DetailSection(title = "Delivery & policies") {
                DetailRow("Shipping", product.shippingInformation.ifBlank { "Not specified" })
                DetailRow("Warranty", product.warrantyInformation.ifBlank { "Not specified" })
                DetailRow("Returns", product.returnPolicy.ifBlank { "Not specified" })
            }
        }

        if (product.reviews.isNotEmpty()) {
            item {
                DetailSection(title = "Customer reviews", subtitle = "${product.reviews.size} reviews") {
                    product.reviews.forEachIndexed { index, review ->
                        ReviewRow(review)
                        if (index != product.reviews.lastIndex) HorizontalDivider(color = Color(0xFFE9ECE7))
                    }
                }
            }
        }

        product.meta?.let { meta ->
            item {
                DetailSection(title = "Product metadata") {
                    DetailRow("Barcode", meta.barcode.ifBlank { "Not available" })
                    DetailRow("Added", meta.createdAt.dateOnly())
                    DetailRow("Last updated", meta.updatedAt.dateOnly())
                    if (meta.qrCode.isNotBlank()) {
                        Text("Product QR code", style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.SemiBold)
                        AsyncImage(
                            model = meta.qrCode,
                            contentDescription = "QR code for ${product.title}",
                            modifier = Modifier.size(118.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAddToCart(product) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Leaf)
                ) {
                    Text("Add to cart · ${product.discountedPrice.asPrice()}", fontWeight = FontWeight.SemiBold)
                }
                androidx.compose.material3.TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to the collection", color = Leaf, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ProductImage(url: String?, title: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Warm), contentAlignment = Alignment.Center) {
        if (url.isNullOrBlank()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("◇", color = Muted, fontSize = 30.sp)
                Text("Image unavailable", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = { ImageFallback("Loading image…") },
                error = { ImageFallback("Image unavailable") }
            )
        }

    }
}

@Composable
private fun ImageFallback(label: String) {
    Column(
        modifier = Modifier.fillMaxSize().background(Warm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("◇", color = Muted, fontSize = 30.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CircularProgressIndicator(color = Leaf, strokeWidth = 3.dp)
        Text("Finding your next favorite…", color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun MessageState(title: String, message: String, actionLabel: String?, onAction: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("○", color = Leaf, fontSize = 34.sp)
        Text(title, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(message, color = Muted, style = MaterialTheme.typography.bodyMedium)
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = Leaf)) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.SemiBold)
                subtitle?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = Muted) }
            }
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.weight(0.85f))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1.15f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun ReviewRow(review: ProductReview) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(review.reviewerName.ifBlank { "Customer" }, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.SemiBold)
            Text("★ ${review.rating}", style = MaterialTheme.typography.labelMedium, color = Star, fontWeight = FontWeight.Bold)
        }
        Text(review.comment, style = MaterialTheme.typography.bodySmall, color = Muted, lineHeight = 19.sp)
        if (review.date.isNotBlank()) Text(review.date.dateOnly(), style = MaterialTheme.typography.labelSmall, color = Muted)
    }
}

@Composable
private fun InfoPill(text: String) {
    Surface(shape = RoundedCornerShape(50), color = PaleLeaf) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Leaf,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun Double.asPrice(): String = NumberFormat.getCurrencyInstance(Locale.US).format(this)

private fun String.toDisplayName(): String =
    replace('-', ' ').replace('_', ' ').split(' ').filter(String::isNotBlank)
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }

private fun String.dateOnly(): String = substringBefore('T').ifBlank { "Not available" }
