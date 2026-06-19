package com.example.kopiqueapps.feature.cart

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext // Penting untuk Context
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kopiqueapps.core.CartItem
import com.example.kopiqueapps.core.CartManager
import com.example.kopiqueapps.core.MenuData
import com.example.kopiqueapps.core.Order
import com.example.kopiqueapps.core.OrderManager
import com.example.kopiqueapps.core.PromoData
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(onBack: () -> Unit, onOrderSuccess: () -> Unit) {
    val context = LocalContext.current

    var cartItems by remember { mutableStateOf(CartManager.cartItems) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showPaymentDetailDialog by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }

    var promoCodeInput by remember { mutableStateOf("") }
    var promoErrorMessage by remember { mutableStateOf("") }

    fun refresh() { cartItems = CartManager.cartItems.toList() }

    fun submitOrder() {
        OrderManager.addOrder(
            Order(
                id = "ORD-${System.currentTimeMillis()}",
                items = CartManager.cartItems.toList(),
                totalPrice = CartManager.finalTotalPrice,
                paymentMethod = selectedPayment,
                status = if (selectedPayment == "💵 Cash") "Menunggu Konfirmasi" else "Menunggu Pembayaran",
                date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date()),
                customerName = customerName,
                promoCode = CartManager.activePromo?.code ?: "",
                discount = CartManager.discountAmount
            ),
            context
        )
        CartManager.clearCart()
        showCheckoutDialog = false
        showPaymentDetailDialog = false
        onOrderSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang Belanja", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(shadowElevation = 8.dp, color = Color.White) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Pembayaran", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(MenuData.formatPrice(CartManager.finalTotalPrice), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showCheckoutDialog = true },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                        ) {
                            Text("Checkout Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(Color(0xFFFFF8F0)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Keranjang masih kosong", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("Yuk tambahkan menu favoritmu!", fontSize = 14.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(Color(0xFFFFF8F0)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(cartItems) { index, cartItem ->
                    CartItemCard(
                        cartItem = cartItem,
                        onIncrease = { CartManager.increaseQuantity(index); refresh() },
                        onDecrease = { CartManager.decreaseQuantity(index); refresh() },
                        onDelete = { CartManager.removeItem(index); refresh(); if(CartManager.cartItems.isEmpty()) CartManager.clearCart() }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Punya kode voucher?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C1A0E))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = promoCodeInput,
                                    onValueChange = { promoCodeInput = it; promoErrorMessage = "" },
                                    placeholder = { Text("Contoh: WELCOME20", fontSize = 13.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple)
                                )
                                Button(
                                    onClick = {
                                        val foundPromo = PromoData.findByCode(promoCodeInput)
                                        if (foundPromo != null) {
                                            CartManager.activePromo = foundPromo
                                            promoErrorMessage = "Voucher '${foundPromo.title}' berhasil diterapkan!"
                                        } else {
                                            CartManager.activePromo = null
                                            promoErrorMessage = "Kode voucher tidak ditemukan / tidak aktif"
                                        }
                                        refresh()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                                ) {
                                    Text("Pakai", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (promoErrorMessage.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = promoErrorMessage,
                                    fontSize = 11.sp,
                                    color = if (CartManager.activePromo != null) Color(0xFF4CAF50) else Color.Red,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutDialog) {
        Dialog(onDismissRequest = { showCheckoutDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                LazyColumn(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("Checkout", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Nama Pemesan") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Metode Pembayaran", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    item {
                        val methods = listOf("💵 Cash", "🏦 Transfer Bank", "💳 QRIS")
                        methods.forEach { method ->
                            val isSelected = selectedPayment == method
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Purple else Color(0xFFE0E0E0),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedPayment = method },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFEDE7FF) else Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = method,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Purple else Color.Black
                                    )
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPayment = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = Purple)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Harga", fontSize = 14.sp, color = Color.Gray)
                            Text(MenuData.formatPrice(CartManager.totalPrice), fontSize = 14.sp, color = Color.Gray)
                        }

                        if (CartManager.activePromo != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Diskon (${CartManager.activePromo?.discountPercent}%)", fontSize = 14.sp, color = Color.Red)
                                Text("-${MenuData.formatPrice(CartManager.discountAmount)}", fontSize = 14.sp, color = Color.Red)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Bayar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(MenuData.formatPrice(CartManager.finalTotalPrice), fontWeight = FontWeight.ExtraBold, color = Purple, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (customerName.isNotBlank() && selectedPayment.isNotEmpty()) {
                                    if (selectedPayment == "💵 Cash") {
                                        submitOrder()
                                    } else {
                                        showPaymentDetailDialog = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple),
                            enabled = customerName.isNotBlank() && selectedPayment.isNotEmpty()
                        ) {
                            Text(
                                text = if (selectedPayment == "💵 Cash") "Konfirmasi Pesanan" else "Lanjut ke Pembayaran",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { showCheckoutDialog = false },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple)
                        ) { Text("Batal") }
                    }
                }
            }
        }
    }

    if (showPaymentDetailDialog) {
        Dialog(onDismissRequest = { showPaymentDetailDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Selesaikan Pembayaran", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Purple)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Tagihan: ${MenuData.formatPrice(CartManager.finalTotalPrice)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Orange)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (selectedPayment == "💳 QRIS") {
                        Text("Silakan Scan QRIS Kopique di Bawah Ini:", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier.size(160.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔳\n[QRIS MOCK]", fontSize = 20.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Bisa menggunakan DANA, OVO, GoPay, atau LinkAja", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)

                    } else if (selectedPayment == "🏦 Transfer Bank") {
                        Text("Silakan Transfer ke Rekening Resmi Kopique:", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Bank Mandiri (Kopique Apps)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("123-000456-7890", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                                }
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = Purple, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pesanan diproses otomatis setelah transfer diverifikasi.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { submitOrder() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) {
                        Text("Saya Sudah Bayar", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showPaymentDetailDialog = false },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray)
                    ) { Text("Kembali") }
                }
            }
        }
    }
}

@Composable
fun CartItemCard(cartItem: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit, onDelete: () -> Unit) {
    val itemPrice = MenuData.getPriceWithSize(cartItem.menuItem.price, cartItem.customization.size)

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = cartItem.menuItem.drawableRes),
                    contentDescription = cartItem.menuItem.name,
                    modifier = Modifier.size(70.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(cartItem.menuItem.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(MenuData.formatPrice(itemPrice), color = Orange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF3EEFF)) {
                val iceInfo = if (cartItem.customization.temp == "Ice") " • ${cartItem.customization.ice}" else ""
                Text(
                    "${cartItem.customization.temp} • ${cartItem.customization.size} • ${cartItem.customization.sugar}$iceInfo",
                    fontSize = 11.sp,
                    color = Purple,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier.size(34.dp).background(Purple, RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurang", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text(
                    cartItem.customization.quantity.toString(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier.size(34.dp).background(Purple, RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    MenuData.formatPrice(itemPrice * cartItem.customization.quantity),
                    fontWeight = FontWeight.ExtraBold,
                    color = Purple,
                    fontSize = 15.sp
                )
            }
        }
    }
}