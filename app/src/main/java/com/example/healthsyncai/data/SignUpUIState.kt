package com.example.healthsyncai.data

data class SignUpUIState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmedPass: String = "",
    val role: String = "Patient",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
