// com/example/healthsyncai/data/screens/CartViewModel.kt
package com.example.healthsyncai.data.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.CartItem
import com.example.healthsyncai.data.CartManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext

    val cart = CartManager.getCart(appContext)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addItem(item: CartItem) {
        viewModelScope.launch {
            val updated = cart.value.toMutableList().apply { add(item) }
            CartManager.saveCart(appContext, updated)
        }
    }

    fun removeItem(item: CartItem) {
        viewModelScope.launch {
            val updated = cart.value.toMutableList().apply { removeIf { it.id == item.id } }
            CartManager.saveCart(appContext, updated)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            CartManager.clearCart(appContext)
        }
    }
}
