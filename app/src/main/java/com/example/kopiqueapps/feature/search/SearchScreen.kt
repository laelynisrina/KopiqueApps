package com.example.kopiqueapps.feature.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.MenuData
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple

@Composable
fun SearchScreen(onMenuClick: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { if (query.isBlank()) MenuData.allMenus else MenuData.search(query) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F0))) {
        Box(modifier = Modifier.fillMaxWidth().background(Purple).padding(horizontal = 16.dp, vertical = 16.dp).padding(top = 8.dp)) {
            Text("🔍 Cari Menu", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Cari cappuccino, matcha, affogato...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Purple) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("${results.size} menu ditemukan", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(results) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onMenuClick(item.id) },
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(item.bgColor)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = "Gambar ${item.name}",
                                modifier = Modifier
                                    .size(72.dp),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(item.category, fontSize = 12.sp, color = Purple)
                            Text(item.description, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(MenuData.formatPrice(item.price), color = Orange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("⭐ ${item.rating}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}