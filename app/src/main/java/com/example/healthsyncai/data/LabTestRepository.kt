package com.example.healthsyncai.data

class LabTestRepository(
    private val api: ApiService
) {
    suspend fun getLabTests(): List<LabTestResponse> {
        return api.getAllLabTests()
    }
}
