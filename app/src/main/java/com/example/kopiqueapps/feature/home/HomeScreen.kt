package com.example.kopiqueapps.feature.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.*
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple

@Composable
fun HomeScreen(
    onMenuClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onPromoClick: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F0)), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(Purple)) {
                Column(modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp, top = 16.dp)) {
                    Text("Halo, ${SessionManager.getUsername().split(" ").firstOrNull() ?: ""} 👋", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
                    Text("Kopique ☕", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Mau minum apa hari ini?", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Kopique+Coffee+Shop"))) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text("📍 Lokasi", fontSize = 12.sp) }
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/6281234567890?text=Halo+Admin+Kopique"))) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text("💬 Chat Admin", fontSize = 12.sp) }
                    }
                }
                Row(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    IconButton(onClick = onCartClick) {
                        BadgedBox(badge = { if (CartManager.totalItems > 0) Badge { Text(CartManager.totalItems.toString()) } }) {
                            Icon(Icons.Default.ShoppingCart, null, tint = Color.White)
                        }
                    }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.ExitToApp, null, tint = Color.White) }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { onPromoClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Orange)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🎉 Promo Spesial!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Diskon hingga 25%! Tap untuk lihat semua promo.", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item { MenuSection("🔥 Populer", MenuData.popularMenus, onMenuClick) }
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { MenuSection("🏆 Best Seller", MenuData.bestSeller, onMenuClick) }
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { MenuSection("☕ Coffee", MenuData.coffeeMenu, onMenuClick) }
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { MenuSection("🍵 Non Coffee", MenuData.nonCoffeeMenu, onMenuClick) }
    }
}

@Composable
fun MenuSection(title: String, items: List<MenuItem>, onItemClick: (Int) -> Unit) {
    Column {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C1A0E), modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { item -> MenuCard(item, onItemClick) }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun MenuCard(item: MenuItem, onItemClick: (Int) -> Unit) {
    var isFav by remember { mutableStateOf(FavoriteManager.isFavorite(item.id)) }
    Card(
        modifier = Modifier.width(155.dp).clickable { onItemClick(item.id) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Kontainer atas untuk menampung gambar kopi asli dan tombol favorit di atasnya
            Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                Image(
                    painter = painterResource(id = item.drawableRes),
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )

                IconButton(
                    onClick = { FavoriteManager.toggle(item.id); isFav = FavoriteManager.isFavorite(item.id) },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(36.dp)
                ) {
                    Icon(
                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null,
                        tint = if (isFav) Color.Red else Color.White, modifier = Modifier.size(20.dp)
                    )
                }

                if (item.isPopular) {
                    Surface(modifier = Modifier.align(Alignment.TopStart).padding(6.dp), shape = RoundedCornerShape(8.dp), color = Color(0xFFFFD700)) {
                        Text("HOT", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2C1A0E), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            // Kontainer bawah untuk teks info kopi dan tombol beli
            Column(modifier = Modifier.padding(10.dp)) {
                Text(item.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C1A0E), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(MenuData.formatPrice(item.price), fontSize = 12.sp, color = Orange, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("⭐", fontSize = 10.sp)
                    Text(item.rating.toString(), fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onItemClick(item.id) },
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("Pesan", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}