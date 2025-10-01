package com.example.healthsyncai.data

data class Doctor(
    val id: Int,
    val full_name: String,
    val specialty: String,
    val consultation_fee: Double?,
    val email: String?,
    val phone: String?,
    val location: String?,
    val rating: Double?,
    val is_available: Boolean
)