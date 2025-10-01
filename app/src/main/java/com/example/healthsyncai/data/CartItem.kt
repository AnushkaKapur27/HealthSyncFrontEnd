package com.example.healthsyncai.data

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val id: Int,
    val name: String,
    val type: CartItemType = CartItemType.LAB_TEST,
    val price: Double? = null,
    val doctorName: String? = null,
    val specialty: String? = null,
    val appointmentDate: String? = null,
    val appointmentTime: String? = null
)

@Serializable
enum class CartItemType {
    LAB_TEST,
    APPOINTMENT
}