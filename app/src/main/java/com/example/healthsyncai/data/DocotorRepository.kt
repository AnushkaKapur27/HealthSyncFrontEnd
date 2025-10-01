package com.example.healthsyncai.data

class DoctorRepository(/*private val api: ApiService*/) {

    suspend fun getDoctors(): List<Doctor> {
        //return api.getDoctors()
        // ✅ Temporary dummy doctors
        return listOf(
            Doctor(1, "Dr. Ananya Sharma", "Cardiologist", 800.0, "ananya@hospital.com", "9876543210", "Delhi", 4.7, true),
            Doctor(2, "Dr. Rohan Mehta", "Dermatologist", 600.0, "rohan@hospital.com", "9876501234", "Mumbai", 4.3, false),
            Doctor(3, "Dr. Priya Iyer", "Pediatrician", 500.0, "priya@hospital.com", "9988776655", "Bangalore", 4.8, true),
            Doctor(4, "Dr. Karan Kapoor", "Orthopedic", 1000.0, "karan@hospital.com", "9876123456", "Chennai", 4.5, true),
            Doctor(5, "Dr. Aryan Sharma", "Neurologist", 1000.0, "aryan@hospital.com", "9975687429", "Bangalore", 4.6, true),
            Doctor(6, "Dr. Shweta Agarwal", "Orthopedic", 500.0, "shweta@hospital.com", "9578624310", "Chennai", 4.4, true),
        )
    }
}
