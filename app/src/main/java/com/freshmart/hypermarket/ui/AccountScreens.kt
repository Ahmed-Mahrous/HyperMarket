package com.freshmart.hypermarket.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.freshmart.hypermarket.data.Order
import com.freshmart.hypermarket.data.Pricing
import com.freshmart.hypermarket.ui.theme.Forest
import com.freshmart.hypermarket.ui.theme.Muted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onOpenOrder: (String) -> Unit
) {
    if (orders.isEmpty()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("No orders yet", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text("Your FreshMart deliveries will show up here.", color = Muted)
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOrder(order.id) },
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(order.id, fontWeight = FontWeight.Bold)
                        Text(order.status, color = Forest, fontWeight = FontWeight.SemiBold)
                    }
                    Text(formatTime(order.createdAtMillis), color = Muted)
                    Spacer(Modifier.height(6.dp))
                    Text("${order.items.sumOf { it.quantity }} items · ${Pricing.format(order.total)}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(order: Order, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(order.id) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(order.status, color = Forest, fontWeight = FontWeight.Bold)
                Text(formatTime(order.createdAtMillis), color = Muted)
                Spacer(Modifier.height(12.dp))
                Text("Deliver to", fontWeight = FontWeight.Bold)
                Text(order.delivery.fullName)
                Text(order.delivery.phone, color = Muted)
                Text(order.delivery.address)
                if (order.delivery.notes.isNotBlank()) Text("Note: ${order.delivery.notes}", color = Muted)
                Text(order.delivery.paymentMethod, color = Muted)
                Spacer(Modifier.height(12.dp))
                Text("Items", fontWeight = FontWeight.Bold)
            }
            items(order.items) { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${item.quantity} × ${item.product.name}")
                    Text(Pricing.format(item.lineTotal))
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                SummaryRow("Subtotal", Pricing.format(order.subtotal))
                SummaryRow("Delivery", if (order.deliveryFee == 0.0) "Free" else Pricing.format(order.deliveryFee))
                SummaryRow("Total", Pricing.format(order.total), bold = true)
            }
        }
    }
}

@Composable
fun AccountScreen(
    favoriteCount: Int,
    orderCount: Int,
    onOpenFavorites: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("FreshMart Hypermarket", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Neighborhood grocery, delivered fast.", color = Muted)
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenFavorites)) {
            Column(Modifier.padding(16.dp)) {
                Text("Favorites", fontWeight = FontWeight.Bold)
                Text("$favoriteCount saved products", color = Muted)
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Orders", fontWeight = FontWeight.Bold)
                Text("$orderCount placed on this device", color = Muted)
            }
        }
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Store info", fontWeight = FontWeight.Bold)
                Text("Open daily 8:00 AM – 11:00 PM")
                Text("Delivery in 45–60 minutes")
                Text("Free delivery over $25")
                Text("Support: help@freshmart.local", color = Muted)
            }
        }
    }
}

private fun formatTime(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
