package com.example.kopiqueapps.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kopiqueapps.core.MenuItem
import com.example.kopiqueapps.core.Order
import com.example.kopiqueapps.core.data.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _menuList = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuList: StateFlow<List<MenuItem>> = _menuList

    private val _orderList = MutableStateFlow<List<Order>>(emptyList())
    val orderList: StateFlow<List<Order>> = _orderList

    init {
        loadMenus()
        loadOrders()
    }

    private fun loadMenus() {
        _menuList.value = menuRepository.getDummyMenus()
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _orderList.value = menuRepository.getAllOrders()
        }
    }

    fun updateOrderStatus(order: Order, newStatus: String) {

        viewModelScope.launch {
            val updatedOrder = order.copy(status = newStatus)
            menuRepository.updateOrder(updatedOrder)

            loadOrders()
        }
    }
}