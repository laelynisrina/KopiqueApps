package com.example.kopiqueapps.feature.favorite

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.MenuData
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple
import com.example.kopiqueapps.core.FavoriteManager

@Composable
fun FavoriteScreen(onMenuClick: (Int) -> Unit) {
    var refreshKey by remember { mutableIntStateOf(0) }
    val favorites = remember(refreshKey) { FavoriteManager.favorites }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F0))) {
        Box(modifier = Modifier.fillMaxWidth().background(Purple).padding(horizontal = 16.dp, vertical = 16.dp).padding(top = 8.dp)) {
            Text("❤️ Menu Favorit", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🤍", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Belum ada favorit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("Tap ❤️ di menu untuk menambahkan", fontSize = 14.sp, color = Color.Gray)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            Text("${favorites.size} menu favorit", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(favorites) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onMenuClick(item.id) },
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = "Gambar ${item.name}",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(item.category, fontSize = 12.sp, color = Purple)
                                Text(MenuData.formatPrice(item.price), color = Orange, fontWeight = FontWeight.Bold)
                                Text("⭐ ${item.rating}", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { FavoriteManager.toggle(item.id); refreshKey++ }) {
                                Icon(Icons.Default.Favorite, null, tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}