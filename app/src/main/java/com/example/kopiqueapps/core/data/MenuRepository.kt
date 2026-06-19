package com.example.kopiqueapps.core.data

import com.example.kopiqueapps.core.MenuItem
import com.example.kopiqueapps.core.Order
import kotlinx.coroutines.flow.Flow

interface MenuRepository {
    fun getDummyMenus(): List<MenuItem>
    fun getAllOrders(): List<Order>
    fun updateOrder(updatedOrder: Order)
}