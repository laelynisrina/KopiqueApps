package com.example.kopiqueapps.feature.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.*
import com.example.kopiqueapps.ui.theme.Orange
import com.example.kopiqueapps.ui.theme.Purple
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.platform.LocalContext
import com.example.kopiqueapps.core.OrderManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onLogout: () -> Unit) {

    var selectedTab by remember { mutableStateOf(0) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFFF8F0))
        ) {

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Purple,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Purple
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kelola Pesanan", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Kelola Menu", fontWeight = FontWeight.Bold) }
                )
            }


            if (selectedTab == 0) {
                AdminOrderList()
            } else {
                AdminMenuList()
            }
        }
    }
}

@Composable
fun AdminOrderList() {
    val orders = OrderManager.orders
    val context = LocalContext.current

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada pesanan masuk", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(order.id, fontSize = 12.sp, color = Color.Gray)
                                Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (order.status == "Selesai") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                            ) {
                                Text(
                                    text = order.status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = if (order.status == "Selesai") Color(0xFF2E7D32) else Orange,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Tombol Aksi untuk Admin
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            if (order.status != "Diproses" && order.status != "Selesai") {
                                Button(
                                    onClick = {
                                        val contex = null
                                        OrderManager.updateOrderStatus(order.id, "Diproses", context)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Orange),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Proses")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            if (order.status != "Selesai") {
                                Button(
                                    onClick = {
                                        val contex = null
                                        OrderManager.updateOrderStatus(order.id, "Selesai", context)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Selesai")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMenuList() {
    val allMenus = MenuData.allMenus
    var showEditDialog by remember { mutableStateOf(false) }
    var menuToEdit by remember { mutableStateOf<MenuItem?>(null) }
    var refreshTrigger by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(allMenus) { menu ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(menu.emoji, fontSize = 30.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(menu.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(MenuData.formatPrice(menu.price), color = Color.Gray)
                    }
                    IconButton(onClick = {
                        menuToEdit = menu
                        showEditDialog = true
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Purple)
                    }
                }
            }
        }
    }

    if (showEditDialog && menuToEdit != null) {
        var tempName by remember { mutableStateOf(menuToEdit!!.name) }
        var tempPrice by remember { mutableStateOf(menuToEdit!!.price.toString()) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Detail Menu", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Nama Menu") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tempPrice,
                        onValueChange = { tempPrice = it },
                        label = { Text("Harga (Rp)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Memanggil fungsi update di DataModel
                        MenuData.updateMenu(menuToEdit!!.id, tempName, tempPrice.toIntOrNull() ?: menuToEdit!!.price)
                        showEditDialog = false
                        refreshTrigger = !refreshTrigger
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                ) {
                    Text("Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        )
    }
}