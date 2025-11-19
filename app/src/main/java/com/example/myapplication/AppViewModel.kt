package com.example.myapplication


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // Database Setup
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "ecommerce-db"
    ).build()
    private val cartDao = db.cartDao()

    // --- Product State ---
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    // Search State [cite: 28]
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Filtered Products Logic
    val filteredProducts = combine(_products, _searchQuery) { products, query ->
        if (query.isBlank()) products else products.filter {
            it.title.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isLoading: StateFlow<Boolean> = _isLoading

    // --- Cart State [cite: 64] ---
    val cartItems: StateFlow<List<CartItem>> = cartDao.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartTotal = cartItems.map { list ->
        list.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _products.value = RetrofitInstance.api.getAllProducts()
            } catch (e: Exception) {
                // Handle Error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // Cart Actions [cite: 59, 61, 62, 63]
    fun addToCart(product: Product) {
        viewModelScope.launch {
            cartDao.addToCart(
                CartItem(product.id, product.title, product.price, product.image, 1)
            )
        }
    }

    fun removeFromCart(item: CartItem) {
        viewModelScope.launch { cartDao.removeFromCart(item) }
    }

    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch { cartDao.updateQuantity(item.id, item.quantity + 1) }
    }

    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                cartDao.updateQuantity(item.id, item.quantity - 1)
            } else {
                cartDao.removeFromCart(item)
            }
        }
    }

    // Helper to get single product for detail screen
    suspend fun getProductById(id: Int): Product? {
        return _products.value.find { it.id == id }
        // In real app, you might fetch from API again if not in list
    }
}