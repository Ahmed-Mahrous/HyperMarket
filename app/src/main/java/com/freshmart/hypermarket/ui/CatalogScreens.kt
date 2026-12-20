package com.freshmart.hypermarket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freshmart.hypermarket.data.Catalog
import com.freshmart.hypermarket.data.Pricing
import com.freshmart.hypermarket.data.Product
import com.freshmart.hypermarket.data.StoreUiState
import com.freshmart.hypermarket.ui.theme.Forest
import com.freshmart.hypermarket.ui.theme.Muted
import com.freshmart.hypermarket.ui.theme.Sale

@Composable
fun CategoriesScreen(
    state: StoreUiState,
    onOpenCategory: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(Catalog.categories, key = { it.id }) { category ->
            val count = Catalog.products.count { it.categoryId == category.id }
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(category.tint))
                    .clickable { onOpenCategory(category.id) }
                    .padding(18.dp)
            ) {
                Text(category.emoji, fontSize = 34.sp)
                Spacer(Modifier.height(18.dp))
                Text(category.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("$count items", color = Muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ProductGridScreen(
    title: String,
    products: List<Product>,
    state: StoreUiState,
    onOpenProduct: (String) -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    if (products.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nothing here yet.", color = Muted)
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                quantity = state.cart[product.id] ?: 0,
                favorite = product.id in state.favorites,
                onOpen = { onOpenProduct(product.id) },
                onAdd = { onAdd(product.id) },
                onRemove = { onRemove(product.id) },
                onToggleFavorite = { onToggleFavorite(product.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    quantity: Int,
    favorite: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val category = Catalog.categoryById(product.categoryId)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (favorite) Sale else Forest
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color(category?.tint ?: 0xFFE8EFE8)),
                contentAlignment = Alignment.Center
            ) {
                Text(product.emoji, fontSize = 92.sp)
            }
            Column(Modifier.padding(20.dp)) {
                Text(category?.name ?: "", color = Forest, fontWeight = FontWeight.SemiBold)
                Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(product.unit, color = Muted)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Pricing.format(product.price), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Forest)
                    product.originalPrice?.let {
                        Spacer(Modifier.size(10.dp))
                        Text(Pricing.format(it), color = Muted, textDecoration = TextDecoration.LineThrough)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(product.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityControl(quantity = quantity, onAdd = onAdd, onRemove = onRemove)
                    Button(onClick = onAdd, enabled = product.inStock) {
                        Text(if (quantity == 0) "Add to cart" else "Add another")
                    }
                }
            }
        }
    }
}
