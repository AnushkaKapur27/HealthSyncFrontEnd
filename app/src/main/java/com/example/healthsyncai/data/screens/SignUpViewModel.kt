package com.example.healthsyncai.data.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.AuthPrefs
import com.example.healthsyncai.data.AuthRepository
import com.example.healthsyncai.data.LoginUiState
import com.example.healthsyncai.data.SignUpUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SignUpViewModel(
    private val repository: AuthRepository // inject with Hilt
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignUpUIState())
    val uiState: StateFlow<SignUpUIState> = _uiState

    fun onNameChanged(newName: String) {
        _uiState.value = _uiState.value.copy(name = newName)
    }

    fun onEmailChanged(newEmail: String) {
        _uiState.value = _uiState.value.copy(email = newEmail)
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.value = _uiState.value.copy(password = newPassword)
    }

    fun onConfirmPasswordChanged(newPassword: String) {
        _uiState.value = _uiState.value.copy(confirmedPass = newPassword)
    }

    fun signUp(context: Context, onResult: (Boolean, String?) -> Unit) {
        val current = _uiState.value

        if (current.password != current.confirmedPass) {
            _uiState.value = current.copy(errorMessage = "Passwords do not match")
            onResult(false, "Passwords do not match")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val created = repository.signUp(current.name, current.email, current.password, current.role)
                if (!created) {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Sign up failed")
                    onResult(false, "Sign up failed")
                } else {
                    // 🔁 Immediately sign in to get token
                    val tokenResp = repository.signIn(current.email, current.password)
                    if (tokenResp != null) {
                        AuthPrefs.saveToken(context, tokenResp.access_token) // ✅ save token
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onResult(true, null)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Auto login failed")
                        onResult(false, "Auto login failed")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message ?: "Something went wrong")
                onResult(false, e.message ?: "Something went wrong")
            }
        }
    }

    fun onRoleChanged(newRole: String) {
        _uiState.value = _uiState.value.copy(role = newRole)
    }

}