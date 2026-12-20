package com.freshmart.hypermarket.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freshmart.hypermarket.data.CartItem
import com.freshmart.hypermarket.data.Catalog
import com.freshmart.hypermarket.data.DeliveryDetails
import com.freshmart.hypermarket.data.Pricing
import com.freshmart.hypermarket.ui.theme.Forest
import com.freshmart.hypermarket.ui.theme.Muted

@Composable
fun CartScreen(
    items: List<CartItem>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onDelete: (String) -> Unit,
    onCheckout: () -> Unit
) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🛒", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Text("Your cart is empty", fontWeight = FontWeight.Bold)
                Text("Add groceries from Home or Categories.", color = Muted)
            }
        }
        return
    }

    val subtotal = Pricing.subtotal(items)
    val fee = Pricing.deliveryFee(subtotal)
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.product.id }) { item ->
                val tint = Catalog.categoryById(item.product.categoryId)?.tint ?: 0xFFE8EFE8
                Card(shape = RoundedCornerShape(18.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(tint)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.product.emoji, fontSize = 26.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.product.name, fontWeight = FontWeight.SemiBold)
                            Text(item.product.unit, color = Muted, fontSize = 12.sp)
                            Text(Pricing.format(item.lineTotal), color = Forest, fontWeight = FontWeight.Bold)
                        }
                        QuantityControl(
                            quantity = item.quantity,
                            onAdd = { onAdd(item.product.id) },
                            onRemove = { onRemove(item.product.id) }
                        )
                        IconButton(onClick = { onDelete(item.product.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove item")
                        }
                    }
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            SummaryRow("Subtotal", Pricing.format(subtotal))
            SummaryRow("Delivery", if (fee == 0.0) "Free" else Pricing.format(fee))
            if (fee > 0) {
                Text(
                    "Add ${Pricing.format(Pricing.FREE_DELIVERY_THRESHOLD - subtotal)} more for free delivery",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            SummaryRow("Total", Pricing.format(Pricing.total(subtotal)), bold = true)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth()) {
                Text("Checkout")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    items: List<CartItem>,
    onBack: () -> Unit,
    onPlaceOrder: (DeliveryDetails) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Cash on delivery") }
    val subtotal = Pricing.subtotal(items)
    val canPlace = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank() && items.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Delivery details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(name, { name = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Delivery address") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(notes, { notes = it }, label = { Text("Notes for the rider") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            Text("Payment", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Cash on delivery", "Card on delivery").forEach { method ->
                    FilterChip(
                        selected = payment == method,
                        onClick = { payment = method },
                        label = { Text(method) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            SummaryRow("Items", "${items.sumOf { it.quantity }}")
            SummaryRow("Subtotal", Pricing.format(subtotal))
            SummaryRow("Delivery", Pricing.format(Pricing.deliveryFee(subtotal)).let { if (Pricing.deliveryFee(subtotal) == 0.0) "Free" else it })
            SummaryRow("Total", Pricing.format(Pricing.total(subtotal)), bold = true)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onPlaceOrder(
                        DeliveryDetails(
                            fullName = name.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            notes = notes.trim(),
                            paymentMethod = payment
                        )
                    )
                },
                enabled = canPlace,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Place order")
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium, color = if (bold) Forest else Color.Unspecified)
    }
}
