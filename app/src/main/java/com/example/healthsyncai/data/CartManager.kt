package com.example.healthsyncai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.cartDataStore by preferencesDataStore(name = "cart_prefs")

object CartManager {
    private val CART_KEY = stringPreferencesKey("cart_items")

    suspend fun saveCart(context: Context, cart: List<CartItem>) {
        val json = Json.encodeToString(cart)
        withContext(Dispatchers.IO) {
            context.cartDataStore.edit { prefs ->
                prefs[CART_KEY] = json
            }
        }
    }

    fun getCart(context: Context): Flow<List<CartItem>> {
        return context.cartDataStore.data.map { prefs ->
            prefs[CART_KEY]?.let { Json.decodeFromString(it) } ?: emptyList()
        }
    }

    suspend fun clearCart(context: Context) {
        withContext(Dispatchers.IO) {
            context.cartDataStore.edit { prefs ->
                prefs.remove(CART_KEY)
            }
        }
    }
}
