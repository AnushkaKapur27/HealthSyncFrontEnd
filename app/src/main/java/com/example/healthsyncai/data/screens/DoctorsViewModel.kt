package com.example.healthsyncai.data.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.DoctorRepository
import com.example.healthsyncai.data.Doctor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DoctorsViewModel(
    private val repository: DoctorRepository
) : ViewModel() {

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun fetchDoctors() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _doctors.value = repository.getDoctors()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _loading.value = false
            }
        }
    }
}
