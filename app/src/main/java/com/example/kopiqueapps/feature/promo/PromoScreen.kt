package com.example.kopiqueapps.feature.promo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.PromoData
import com.example.kopiqueapps.ui.theme.Purple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoScreen(onBack: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Promo & Diskon", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Purple, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("🎉 Promo Aktif", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2C1A0E))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Salin kode promo dan gunakan saat checkout!", fontSize = 13.sp, color = Color.Gray)
            }
            items(PromoData.promos.filter { it.isActive }) { promo ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(promo.bgColor)), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(promo.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.25f)) {
                                Text("DISKON ${promo.discountPercent}%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(promo.description, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.2f)) {
                                Text(promo.code, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                            }
                            IconButton(onClick = { clipboard.setText(AnnotatedString(promo.code)); copiedCode = promo.code }) {
                                Icon(Icons.Default.ContentCopy, null, tint = Color.White)
                            }
                        }
                        if (copiedCode == promo.code) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("✓ Kode disalin! Pakai saat checkout.", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}