package com.example.kopiqueapps.core.data

import com.example.kopiqueapps.core.MenuItem
import com.example.kopiqueapps.core.Order
import com.example.kopiqueapps.core.MenuData
import com.example.kopiqueapps.core.OrderManager
import javax.inject.Inject

class MenuRepositoryImpl @Inject constructor() : MenuRepository {

    override fun getDummyMenus(): List<MenuItem> {
        return MenuData.allMenus
    }

    override fun getAllOrders(): List<Order> {
        return OrderManager.orders
    }

    override fun updateOrder(updatedOrder: Order) {
        val index = OrderManager.orders.indexOfFirst { it.id == updatedOrder.id }
        if (index != -1) {
        }
    }
}