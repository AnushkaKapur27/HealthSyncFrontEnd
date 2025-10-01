package com.example.healthsyncai.data

class AuthRepository(
    private val api: ApiService
) {

    suspend fun signUp(name: String, email: String, password: String, role: String): Boolean {
        return try {
            api.signUp(SignUpRequest(name, email, password,role))
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun signIn(email: String, password: String): SignInResponse? {
        return try {
            api.signIn(email, password)
        } catch (e: Exception) {
            null
        }
    }
}
