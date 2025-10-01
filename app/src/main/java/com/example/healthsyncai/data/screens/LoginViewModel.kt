package com.example.healthsyncai.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.AuthPrefs
import com.example.healthsyncai.data.AuthRepository
import com.example.healthsyncai.data.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository // inject with Hilt
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onEmailChanged(newEmail: String) {
        _uiState.value = _uiState.value.copy(email = newEmail)
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.value = _uiState.value.copy(password = newPassword)
    }

    fun signIn(context: Context, onResult: (Boolean, String?) -> Unit) {
        val current = _uiState.value

        viewModelScope.launch {
            try {
                val response = repository.signIn(current.email, current.password)
                if (response != null) {
                    AuthPrefs.saveToken(context, response.access_token)
                    onResult(true, response.access_token)
                } else {
                    onResult(false, "Invalid credentials or server error")
                }
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }
}
