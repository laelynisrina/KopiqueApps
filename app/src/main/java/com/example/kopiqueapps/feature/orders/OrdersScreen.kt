package com.example.kopiqueapps.feature.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.kopiqueapps.ui.theme.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.MenuData
import com.example.kopiqueapps.core.Order
import com.example.kopiqueapps.core.OrderManager
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(onBack: () -> Unit) {
    val orders = OrderManager.orders

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pesanan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        if (orders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(Color(0xFFFFF8F0)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Belum ada pesanan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("Pesanan kamu akan muncul di sini", fontSize = 14.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(Color(0xFFFFF8F0)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    OrderCard(order = order)
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.id, fontSize = 13.sp, color = Color.Gray)
                    Text(order.customerName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                val statusColor = when (order.status) {
                    "Selesai" -> Color(0xFF4CAF50)
                    "Diproses" -> Orange
                    else -> Purple
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = order.status,
                        fontSize = 12.sp,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(12.dp))

            // Items list — quantity sekarang di customization
            order.items.forEach { cartItem ->
                val qty = cartItem.customization.quantity
                val itemPrice = MenuData.getPriceWithSize(cartItem.menuItem.price, cartItem.customization.size)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${cartItem.menuItem.name} x$qty",
                            fontSize = 14.sp,
                            color = Color(0xFF444444)
                        )
                        // Detail kustomisasi
                        val iceText = if (cartItem.customization.temp == "Ice") " • ${cartItem.customization.ice}" else ""
                        Text(
                            "${cartItem.customization.temp} • ${cartItem.customization.size} • ${cartItem.customization.sugar}$iceText",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        MenuData.formatPrice(itemPrice * qty),
                        fontSize = 14.sp,
                        color = Color(0xFF444444)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.paymentMethod, fontSize = 13.sp, color = Color.Gray)
                    Text(order.date, fontSize = 12.sp, color = Color.Gray)
                }
                Text(
                    MenuData.formatPrice(order.totalPrice),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Purple
                )
            }
        }
    }
}