package com.example.healthsyncai.data.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.LabTestRepository
import com.example.healthsyncai.data.LabTestResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LabTestViewModel(
    private val repository: LabTestRepository
) : ViewModel() {

    private val _labTests = MutableStateFlow<List<LabTestResponse>>(emptyList())
    val labTests: StateFlow<List<LabTestResponse>> = _labTests

    fun fetchLabTests() {
        viewModelScope.launch {
            try {
                _labTests.value = repository.getLabTests()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
