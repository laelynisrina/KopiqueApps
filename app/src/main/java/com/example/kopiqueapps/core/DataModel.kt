package com.example.kopiqueapps.core

import android.content.Context
import com.example.kopiqueapps.R
import androidx.compose.runtime.mutableStateListOf
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class User(val username: String, val password: String, val role: String, val name: String)

data class Promo(val id: String, val title: String, val description: String, val discountPercent: Int, val code: String, val bgColor: Long, val isActive: Boolean = true)

data class Review(val menuId: Int, val username: String, val rating: Float, val comment: String, val date: String)

data class MenuItem(
    val id: Int,
    var name: String,
    var price: Int,
    val rating: Double,
    val description: String,
    val category: String,
    val drawableRes: Int,
    val bgColor: Long,
    val emoji: String,
    var isPopular: Boolean = false
)

data class OrderCustomization(
    val temp: String = "Hot", val size: String = "Regular",
    val sugar: String = "Normal Sugar", val ice: String = "Normal Ice", val quantity: Int = 1
)

data class CartItem(val menuItem: MenuItem, val customization: OrderCustomization = OrderCustomization())

data class Order(
    val id: String, val items: List<CartItem>, val totalPrice: Int,
    val paymentMethod: String, var status: String, val date: String,
    val customerName: String, val promoCode: String = "", val discount: Int = 0
)

object UserData {
    val users = listOf(
        User("admin", "admin123", "admin", "Admin Kopique"),
        User("customer", "1234", "customer", "Pelanggan Setia"),
        User("laely", "laely123", "customer", "Laely Nisrina"),
        User("fidela", "fidela123", "customer", "Fidela Novelia"),
        User("nazwa", "nazwa123", "customer", "Nazwa Nur Aisyiyah")
    )
    fun login(username: String, password: String) = users.find { it.username == username && it.password == password }
}

object PromoData {
    val promos = mutableListOf(
        Promo("P1", "Welcome Discount", "Diskon 20% untuk pelanggan baru!", 20, "WELCOME20", 0xFF7C4DFF, true),
        Promo("P2", "Happy Hour", "Diskon 15% setiap hari 14.00-16.00", 15, "HAPPYHOUR", 0xFFFF6B35, true),
        Promo("P3", "Weekend Vibes", "Diskon 10% setiap Sabtu & Minggu", 10, "WEEKEND10", 0xFF4CAF50, true),
        Promo("P4", "Kopique Lovers", "Diskon 25% khusus member setia", 25, "LOVERS25", 0xFFE91E63, true),
    )
    fun findByCode(code: String) = promos.find { it.code == code.uppercase() && it.isActive }
}

object ReviewData {
    val reviews = mutableListOf(
        Review(1, "laely", 5f, "Caramel Latte-nya enak banget! Karamelnya pas, tidak terlalu manis.", "10 Mei 2026"),
        Review(1, "fidela", 4f, "Recommended! Aroma karamelnya bikin nagih.", "11 Mei 2026"),
        Review(3, "nazwa", 5f, "Espresso-nya strong banget, cocok buat nemenin kerja!", "12 Mei 2026"),
        Review(7, "laely", 5f, "Matcha Latte paling enak yang pernah aku coba!", "10 Mei 2026"),
        Review(11, "fidela", 4f, "Dalgona Coffee-nya creamy dan instagramable!", "11 Mei 2026"),
    )
    fun getByMenuId(menuId: Int) = reviews.filter { it.menuId == menuId }
    fun addReview(review: Review) { reviews.add(0, review) }
}

object MenuData {
    val allMenus = listOf(
        MenuItem(1, "Caramel Latte", 25000, 4.8, "Perpaduan espresso, susu, dan caramel manis yang sempurna. Minuman favorit dengan rasa manis seimbang dan aroma karamel menggugah selera.", "Best Seller", R.drawable.menu_caramel_latte, 0xFFD4845A, "☕", true),
        MenuItem(2, "Vanilla Frappe", 28000, 4.7, "Blended vanilla dengan whipped cream lembut. Minuman dingin yang menyegarkan dengan cita rasa vanilla creamy.", "Best Seller", R.drawable.menu_vanilla_frappe, 0xFFB8D4E8, "🥤", true),
        MenuItem(3, "Espresso", 18000, 4.5, "Kopi hitam pekat dengan rasa strong. Shot espresso murni dengan crema sempurna, cocok untuk pencinta kopi sejati.", "Coffee", R.drawable.menu_espresso, 0xFF2C1A0E, "☕"),
        MenuItem(4, "Americano", 20000, 4.4, "Espresso dengan air panas, ringan dan bold. Perpaduan sempurna antara kekuatan espresso dan kesegaran air panas.", "Coffee", R.drawable.menu_americano, 0xFF4A3728, "☕"),
        MenuItem(5, "Cappuccino", 22000, 4.6, "Espresso dengan foam susu yang creamy. Kombinasi klasik antara espresso kuat dan foam susu lembut.", "Coffee", R.drawable.menu_cappuccino, 0xFFC8A882, "☕", true),
        MenuItem(6, "Cafe Latte", 23000, 4.5, "Espresso lembut dengan steamed milk. Pilihan sempurna untuk yang suka kopi tidak terlalu kuat.", "Coffee", R.drawable.menu_cafe_latte, 0xFFA67C52, "☕"),
        MenuItem(11, "Dalgona Coffee", 26000, 4.7, "Kopi whipped yang viral! Busa kopi tebal di atas susu dingin yang bikin foto makin aesthetic.", "Coffee", R.drawable.menu_dalgona, 0xFF7A5C3C, "☕", true),
        MenuItem(12, "Brown Sugar Latte", 27000, 4.6, "Latte dengan sirup gula merah asli yang memberi rasa karamel alami. Tampilan layered yang cantik!", "Coffee", R.drawable.menu_brown_sugar, 0xFF6B4226, "☕", true),
        MenuItem(13, "Affogato", 30000, 4.8, "Es krim vanilla premium yang ditenggelamkan dalam shot espresso panas. Perpaduan panas-dingin yang bikin nagih!", "Coffee", R.drawable.menu_affogato, 0xFF3C2415, "🍨", true),
        MenuItem(7, "Matcha Latte", 24000, 4.6, "Matcha premium asal Jepang dicampur susu segar. Rasa earthy yang khas dan warna hijau yang cantik.", "Non Coffee", R.drawable.menu_matcha, 0xFF6B8F71, "🍵", true),
        MenuItem(8, "Taro Latte", 24000, 4.5, "Minuman berwarna ungu cantik dengan cita rasa taro yang manis dan creamy. Instagramable!", "Non Coffee", R.drawable.menu_taro, 0xFF8B5E9A, "🫐"),
        MenuItem(9, "Coklat Panas", 20000, 4.3, "Coklat premium yang hangat dan nyaman, sempurna untuk menemani hari-harimu.", "Non Coffee", R.drawable.menu_coklat, 0xFF5D3A1A, "🍫"),
        MenuItem(10, "Lemon Tea", 18000, 4.2, "Teh segar dengan perasan lemon asli. Menyegarkan dan kaya vitamin C!", "Non Coffee", R.drawable.menu_lemon_tea, 0xFFD4B84A, "🍋"),
        MenuItem(14, "Butterfly Pea Latte", 26000, 4.7, "Minuman ajaib berwarna biru dari bunga telang! Berubah warna jadi ungu saat ditambah lemon. Super unik!", "Non Coffee", R.drawable.menu_butterfly_pea, 0xFF3A4A8C, "🦋", true),
        MenuItem(15, "Strawberry Milk", 23000, 4.5, "Susu segar dengan strawberry asli yang manis segar. Favorit yang cute dan instagramable!", "Non Coffee", R.drawable.menu_strawberry, 0xFFC44569, "🍓", true),
        MenuItem(16, "Oreo Frappe", 27000, 4.6, "Minuman blended dengan biskuit Oreo yang crispy. Creamy, crunchy, dan bikin ketagihan!", "Non Coffee", R.drawable.menu_oreo, 0xFF2D2D2D, "🍪", true),
        MenuItem(17, "Mango Lassi", 24000, 4.4, "Minuman segar ala India dengan mangga harum dan yogurt. Eksotis dan menyegarkan!", "Non Coffee", R.drawable.menu_mango, 0xFFE8A020, "🥭")
    )

    val bestSeller get() = allMenus.filter { it.category == "Best Seller" }
    val coffeeMenu get() = allMenus.filter { it.category == "Coffee" }
    val nonCoffeeMenu get() = allMenus.filter { it.category == "Non Coffee" }
    val popularMenus get() = allMenus.filter { it.isPopular }

    fun findById(id: Int) = allMenus.find { it.id == id }
    fun search(query: String) = allMenus.filter {
        it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
    }
    fun formatPrice(price: Int) = "Rp${String.format("%,d", price).replace(',', '.')}"
    fun getPriceWithSize(base: Int, size: String) = if (size == "Large") base + 5000 else base

    fun updateMenu(id: Int, newName: String, newPrice: Int) {
        val index = allMenus.indexOfFirst { it.id == id }
        if (index != -1) {

            val menu = allMenus[index]

        }
    }
}

object CartManager {
    private val _items = mutableListOf<CartItem>()
    val cartItems: List<CartItem> get() = _items.toList()
    val totalItems: Int get() = _items.sumOf { it.customization.quantity }
    var activePromo: Promo? = null
    val totalPrice: Int get() = _items.sumOf { MenuData.getPriceWithSize(it.menuItem.price, it.customization.size) * it.customization.quantity }
    val discountAmount: Int get() {
        val promo = activePromo ?: return 0
        return (totalPrice * promo.discountPercent) / 100
    }
    val finalTotalPrice: Int get() = totalPrice - discountAmount
    fun addItem(item: MenuItem, custom: OrderCustomization) { _items.add(CartItem(item, custom)) }
    fun removeItem(index: Int) { if (index in _items.indices) _items.removeAt(index) }
    fun increaseQuantity(index: Int) {
        if (index in _items.indices) {
            val it = _items[index]
            _items[index] = it.copy(customization = it.customization.copy(quantity = it.customization.quantity + 1))
        }
    }
    fun decreaseQuantity(index: Int) {
        if (index in _items.indices) {
            val it = _items[index]
            if (it.customization.quantity > 1) _items[index] = it.copy(customization = it.customization.copy(quantity = it.customization.quantity - 1))
            else _items.removeAt(index)
        }
    }
    fun clearCart() {
        _items.clear()
        activePromo = null
    }
}

object OrderManager {
    private val _orders = mutableStateListOf<Order>()
    val orders: List<Order> get() = _orders

    fun addOrder(order: Order, context: Context) {
        _orders.add(0, order)
        saveToLocalStorage(context)
    }

    fun saveToLocalStorage(context: Context) {
        val sharedPreferences = context.getSharedPreferences("kopique_prefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(orders)
        sharedPreferences.edit().putString("saved_orders", json).apply()
    }

    fun loadFromLocalStorage(context: Context) {
        val sharedPreferences = context.getSharedPreferences("kopique_prefs", Context.MODE_PRIVATE)
        val json = sharedPreferences.getString("saved_orders", null)
        if (json != null) {
            val type = object : TypeToken<List<Order>>() {}.type
            val savedList: List<Order> = Gson().fromJson(json, type)
            _orders.clear()
            _orders.addAll(savedList)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, context: Context) {
        val index = _orders.indexOfFirst { it.id == orderId }
        if (index != -1) {
            val oldOrder = _orders[index]
            _orders[index] = oldOrder.copy(status = newStatus)
            saveToLocalStorage(context)
        }
    }
}


object FavoriteManager {
    fun loadFavorites(context: Context) {

        val saved = PreferenceManager
            .getFavorites(context)

        _favorites.clear()

        _favorites.addAll(
            saved.map { it.toInt() }
        )
    }
    private val _favorites = mutableSetOf<Int>()
    fun toggle(menuId: Int) { if (_favorites.contains(menuId)) _favorites.remove(menuId) else _favorites.add(menuId) }
    fun isFavorite(menuId: Int) = _favorites.contains(menuId)
    val favorites: List<MenuItem> get() = MenuData.allMenus.filter { _favorites.contains(it.id) }
}

