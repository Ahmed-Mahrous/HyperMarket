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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freshmart.hypermarket.data.Catalog
import com.freshmart.hypermarket.data.Product
import com.freshmart.hypermarket.data.StoreUiState
import com.freshmart.hypermarket.ui.theme.Forest
import com.freshmart.hypermarket.ui.theme.ForestDark
import com.freshmart.hypermarket.ui.theme.Gold
import com.freshmart.hypermarket.ui.theme.Muted

@Composable
fun HomeScreen(
    state: StoreUiState,
    products: List<Product>,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (String?) -> Unit,
    onOpenProduct: (String) -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSeeDeals: () -> Unit
) {
    val searching = state.query.isNotBlank() || state.selectedCategoryId != null
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Good morning", color = Muted, fontSize = 14.sp)
                Text("Shop FreshMart today", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search milk, bread, fruit...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }
        }
        if (!searching) {
            item(span = { GridItemSpan(2) }) {
                PromoBanner(onSeeDeals)
            }
            item(span = { GridItemSpan(2) }) {
                Column {
                    SectionTitle("Shop by category")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(Catalog.categories) { category ->
                            CategoryChip(
                                emoji = category.emoji,
                                label = category.name,
                                selected = false,
                                onClick = { onCategoryClick(category.id) }
                            )
                        }
                    }
                }
            }
            item(span = { GridItemSpan(2) }) {
                SectionTitle("Weekly deals", "See all", onSeeDeals)
            }
            items(Catalog.products.filter { it.deal }.take(4), key = { "deal-${it.id}" }) { product ->
                ProductCard(
                    product = product,
                    quantity = state.cart[product.id] ?: 0,
                    favorite = product.id in state.favorites,
                    onOpen = { onOpenProduct(product.id) },
                    onAdd = { onAdd(product.id) },
                    onRemove = { onRemove(product.id) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item(span = { GridItemSpan(2) }) {
                SectionTitle("Popular this week")
            }
            items(Catalog.products.filter { it.featured }, key = { "feat-${it.id}" }) { product ->
                ProductCard(
                    product = product,
                    quantity = state.cart[product.id] ?: 0,
                    favorite = product.id in state.favorites,
                    onOpen = { onOpenProduct(product.id) },
                    onAdd = { onAdd(product.id) },
                    onRemove = { onRemove(product.id) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        } else {
            item(span = { GridItemSpan(2) }) {
                val categoryName = state.selectedCategoryId?.let { Catalog.categoryById(it)?.name }
                SectionTitle(
                    title = when {
                        state.query.isNotBlank() -> "Results for \"${state.query}\""
                        categoryName != null -> categoryName
                        else -> "Products"
                    },
                    action = "Clear",
                    onAction = {
                        onQueryChange("")
                        onCategoryClick(null)
                    }
                )
            }
            if (products.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        "No products match that search.",
                        modifier = Modifier.padding(24.dp),
                        color = Muted
                    )
                }
            } else {
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        quantity = state.cart[product.id] ?: 0,
                        favorite = product.id in state.favorites,
                        onOpen = { onOpenProduct(product.id) },
                        onAdd = { onAdd(product.id) },
                        onRemove = { onRemove(product.id) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoBanner(onSeeDeals: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Forest, ForestDark)))
            .clickable(onClick = onSeeDeals)
            .padding(20.dp)
    ) {
        Column {
            Text("WEEKEND MARKET", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text("Fresh deals up to 25% off", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Free delivery on orders over $25", color = Color(0xFFD7EDE3))
            Spacer(Modifier.height(12.dp))
            Text(
                "Shop deals",
                color = ForestDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Gold)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        Text("🥑", fontSize = 54.sp, modifier = Modifier.align(Alignment.BottomEnd))
    }
}
