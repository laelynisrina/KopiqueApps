package com.example.kopiqueapps.core

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val CART = "cart"
    const val ORDERS = "orders"
    const val SEARCH = "search"
    const val FAVORITE = "favorite"
    const val PROMO = "promo"
    const val ADMIN = "admin"
    const val DETAIL = "detail/{menuId}"
    fun detail(menuId: Int) = "detail/$menuId"
}