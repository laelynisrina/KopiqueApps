package com.example.kopiqueapps.feature.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kopiqueapps.core.*
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(menuId: Int, onBack: () -> Unit, onCartClick: () -> Unit) {
    val context = LocalContext.current
    val menu = MenuData.findById(menuId) ?: return
    var selectedTemp by remember { mutableStateOf("Hot") }
    var selectedSize by remember { mutableStateOf("Regular") }
    var selectedSugar by remember { mutableStateOf("Normal Sugar") }
    var selectedIce by remember { mutableStateOf("Normal Ice") }
    var qty by remember { mutableIntStateOf(1) }
    var showSnackbar by remember { mutableStateOf(false) }
    var isFav by remember { mutableStateOf(FavoriteManager.isFavorite(menu.id)) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableFloatStateOf(5f) }
    var reviewComment by remember { mutableStateOf("") }
    val reviews = remember { mutableStateListOf(*ReviewData.getByMenuId(menuId).toTypedArray()) }
    val finalPrice = MenuData.getPriceWithSize(menu.price, selectedSize) * qty

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(menu.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { FavoriteManager.toggle(menu.id); isFav = FavoriteManager.isFavorite(menu.id) }) {
                        Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isFav) Color.Red else Color.White)
                    }
                    IconButton(onClick = onCartClick) {
                        BadgedBox(badge = { if (CartManager.totalItems > 0) Badge { Text(CartManager.totalItems.toString()) } }) {
                            Icon(Icons.Default.ShoppingCart, null)
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F0)).verticalScroll(rememberScrollState())) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(menu.bgColor)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = menu.drawableRes),
                        contentDescription = "Gambar ${menu.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(menu.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2C1A0E), modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically) { Text("⭐", fontSize = 14.sp); Text(menu.rating.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                    }
                    Text(MenuData.formatPrice(MenuData.getPriceWithSize(menu.price, selectedSize)), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Orange)
                    if (selectedSize == "Large") Text("*Termasuk tambahan +Rp5.000 untuk Large", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFEDE7FF)) {
                        Text(menu.category, fontSize = 12.sp, color = Purple, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(menu.description, fontSize = 14.sp, color = Color(0xFF666666), lineHeight = 22.sp, textAlign = TextAlign.Justify)
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Suhu", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OptionChip("🔥 Hot", selectedTemp == "Hot") { selectedTemp = "Hot"; selectedIce = "Normal Ice" }
                        OptionChip("🧊 Ice", selectedTemp == "Ice") { selectedTemp = "Ice" }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Ukuran", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OptionChip("Regular (0)", selectedSize == "Regular") { selectedSize = "Regular" }
                        OptionChip("Large (+5K)", selectedSize == "Large") { selectedSize = "Large" }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Tingkat Gula", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip("Normal Sugar", selectedSugar == "Normal Sugar") { selectedSugar = "Normal Sugar" }
                        OptionChip("Less Sugar", selectedSugar == "Less Sugar") { selectedSugar = "Less Sugar" }
                        OptionChip("No Sugar", selectedSugar == "No Sugar") { selectedSugar = "No Sugar" }
                    }

                    if (selectedTemp == "Ice") {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Tingkat Es", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OptionChip("Normal Ice", selectedIce == "Normal Ice") { selectedIce = "Normal Ice" }
                            OptionChip("Less Ice", selectedIce == "Less Ice") { selectedIce = "Less Ice" }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Jumlah", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        IconButton(onClick = { if (qty > 1) qty-- }, modifier = Modifier.size(40.dp).background(if (qty > 1) Purple else Color.LightGray, RoundedCornerShape(10.dp))) {
                            Icon(Icons.Default.Remove, null, tint = Color.White)
                        }
                        Text(qty.toString(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                        IconButton(onClick = { qty++ }, modifier = Modifier.size(40.dp).background(Purple, RoundedCornerShape(10.dp))) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total", fontSize = 12.sp, color = Color.Gray)
                            Text(MenuData.formatPrice(finalPrice), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7FF))) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Ringkasan Pesanan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Purple)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${menu.name} x$qty  |  $selectedTemp  |  $selectedSize  |  $selectedSugar${if (selectedTemp == "Ice") "  |  $selectedIce" else ""}", fontSize = 12.sp, color = Color(0xFF444444))
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            CartManager.addItem(menu, OrderCustomization(selectedTemp, selectedSize, selectedSugar, if (selectedTemp == "Ice") selectedIce else "-", qty))
                            showSnackbar = true
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) { Text("🛒 Tambah ke Keranjang  •  ${MenuData.formatPrice(finalPrice)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White) }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/6281234567890?text=Halo+Kopique,+saya+ingin+reservasi+tempat"))) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF25D366)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF25D366))
                    ) { Text("💬 Chat Admin (Reservasi / Bantuan)", fontSize = 14.sp) }

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐ Ulasan (${reviews.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showReviewDialog = true }) { Text("+ Tulis Ulasan", color = Purple, fontWeight = FontWeight.Bold) }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (reviews.isEmpty()) {
                        Text("Belum ada ulasan. Jadilah yang pertama!", fontSize = 13.sp, color = Color.Gray)
                    } else {
                        reviews.forEach { review ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(review.username, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(review.date, fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row { repeat(review.rating.toInt()) { Text("⭐", fontSize = 13.sp) } }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(review.comment, fontSize = 13.sp, color = Color(0xFF444444))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            if (showSnackbar) {
                LaunchedEffect(showSnackbar) { delay(2000); showSnackbar = false }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Snackbar(modifier = Modifier.padding(16.dp), containerColor = Color(0xFF4CAF50)) {
                        Text("✓ ${menu.name} ditambahkan ke keranjang!", color = Color.White)
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        Dialog(onDismissRequest = { showReviewDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Tulis Ulasan", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Rating", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..5).forEach { star ->
                            Text(if (star <= reviewRating.toInt()) "⭐" else "☆", fontSize = 28.sp, modifier = Modifier.clickable { reviewRating = star.toFloat() })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = reviewComment, onValueChange = { reviewComment = it },
                        label = { Text("Komentar") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple),
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (reviewComment.isNotBlank()) {
                                val review = Review(menuId, "laely", reviewRating, reviewComment, SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()))
                                ReviewData.addReview(review)
                                reviews.add(0, review)
                                reviewComment = ""
                                reviewRating = 5f
                                showReviewDialog = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple),
                        enabled = reviewComment.isNotBlank()
                    ) { Text("Kirim Ulasan", fontWeight = FontWeight.Bold, color = Color.White) }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { showReviewDialog = false }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Batal") }
                }
            }
        }
    }
}

@Composable
fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) Purple else Color.White)
            .border(1.5.dp, if (selected) Purple else Color(0xFFDDDDDD), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) Color.White else Color(0xFF555555))
    }
}