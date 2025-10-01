package com.example.healthsyncai.navigation

import DashboardScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.healthsyncai.data.AuthPrefs
import com.example.healthsyncai.data.AuthRepository
import com.example.healthsyncai.data.CartItem
import com.example.healthsyncai.data.CartItemType
import com.example.healthsyncai.data.Doctor
import com.example.healthsyncai.data.DoctorRepository
import com.example.healthsyncai.data.LabTestRepository
import com.example.healthsyncai.data.RetrofitInstance
import com.example.healthsyncai.data.screens.AppointmentBookingScreen
import com.example.healthsyncai.data.screens.BookingSuccessScreen
import com.example.healthsyncai.data.screens.CartScreen
import com.example.healthsyncai.data.screens.CartViewModel
import com.example.healthsyncai.data.screens.ChatScreen
import com.example.healthsyncai.data.screens.DoctorDetailsScreen
import com.example.healthsyncai.data.screens.DoctorsScreen
import com.example.healthsyncai.data.screens.DoctorsViewModel
import com.example.healthsyncai.data.screens.DocumentPickerScreen
import com.example.healthsyncai.data.screens.LabTestScreen
import com.example.healthsyncai.data.screens.LabTestViewModel
import com.example.healthsyncai.data.screens.MedicalHistoryScreen
import com.example.healthsyncai.data.screens.MedicalHistoryViewModel
import com.example.healthsyncai.data.screens.SignUpViewModel
import com.example.healthsyncai.ui.screens.LoginScreen
import com.example.healthsyncai.ui.screens.LoginViewModel
import com.example.healthsyncai.ui.screens.SignUpScreen
import java.time.LocalDate

@Composable
fun AppNavGraph(navController: NavHostController) {

    val context = LocalContext.current
    val token = AuthPrefs.getToken(context)
    val startDest = if (token.isNullOrEmpty()) "login" else "dashboard"

    val cartViewModel: CartViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CartViewModel(context)
            }
        }
    )

    val medicalHistoryViewModel: MedicalHistoryViewModel = viewModel(
        factory = viewModelFactory {
            initializer { MedicalHistoryViewModel(context) }
        }
    )

    // Create a shared DoctorsViewModel to pass doctor data between screens
    val doctorsViewModel: DoctorsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val repository = DoctorRepository()
                DoctorsViewModel(repository)
            }
        }
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    NavHost(
        navController = navController,
        startDestination = startDest
    ) {
        composable("login") {
            val loginViewModel: LoginViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val repository = AuthRepository(RetrofitInstance.create(context))
                        LoginViewModel(repository)
                    }
                }
            )

            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate("signup")
                }
            )
        }

        composable("signup") {
            val signUpViewModel: SignUpViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val repository = AuthRepository(RetrofitInstance.create(context))
                        SignUpViewModel(repository)
                    }
                }
            )
            SignUpScreen(
                viewModel = signUpViewModel ,
                onSignupClick = {
                    navController.navigate("dashboard") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("dashboard"){
            DashboardScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                },
                onLabClicked = {
                    navController.navigate("labs")
                },
                onCartClicked = {
                    navController.navigate("cart")
                },
                onMedicalHistoryClicked = {
                    navController.navigate("history")
                },
                onChatClicked = {
                    navController.navigate("chat")
                }
            )
        }

        composable("labs"){
            val labTestViewModel: LabTestViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val repository = LabTestRepository(RetrofitInstance.create(context))
                        LabTestViewModel(repository)
                    }
                }
            )

            LabTestScreen(
                viewModel = labTestViewModel,
                cartViewModel = cartViewModel,
                onCartClick = {navController.navigate("cart")}
            )
        }

        composable("cart"){
            CartScreen(
                cartViewModel = cartViewModel,
                onBack = {navController.popBackStack()}
            )
        }

        composable("history"){
            MedicalHistoryScreen(
                viewModel = medicalHistoryViewModel
            )
        }

        composable("doc_pick"){
            DocumentPickerScreen(
                viewModel = medicalHistoryViewModel,
                onDone = {navController.popBackStack()}
            )
        }

        composable("chat"){
            ChatScreen(
                onNavigateToDoctors = {navController.navigate("doctors")}
            )
        }

        composable("doctors"){
            DoctorsScreen(
                viewModel = doctorsViewModel,
                onDoctorClick = { doctor ->
                    navController.navigate("doctor_details/${doctor.id}")
                }
            )
        }

        composable(
            "doctor_details/{doctorId}",
            arguments = listOf(navArgument("doctorId") { type = NavType.IntType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getInt("doctorId") ?: return@composable

            // Find the doctor from the shared ViewModel
            val doctor = doctorsViewModel.doctors.value.find { it.id == doctorId }

            if (doctor != null) {
                DoctorDetailsScreen(
                    doctor = doctor,
                    onBackClick = { navController.popBackStack() },
                    onBookAppointment = { selectedDoctor ->
                        navController.navigate("book_appointment/${selectedDoctor.id}")
                    }
                )
            } else {
                // Handle case where doctor is not found
                // You could show an error screen or navigate back
                navController.popBackStack()
            }
        }

        composable(
            "book_appointment/{doctorId}",
            arguments = listOf(navArgument("doctorId") { type = NavType.IntType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getInt("doctorId") ?: return@composable

            // Find the doctor from the shared ViewModel
            val doctor = doctorsViewModel.doctors.value.find { it.id == doctorId }

            if (doctor != null) {
                AppointmentBookingScreen(
                    doctor = doctor,
                    cartViewModel = cartViewModel,
                    onBackClick = { navController.popBackStack() },
                    onAppointmentAdded = { selectedDoctor, date, time ->
                        // Add to cart AND show your existing success screen
                        // You can navigate to your existing success screen here
                        // For example:
                        navController.navigate("booking_success") {
                            popUpTo("doctors") { inclusive = false }
                        }
                        // Or if you want to go back to doctors with a success message:
                        // navController.navigate("doctors") {
                        //     popUpTo("doctors") { inclusive = true }
                        // }
                    }
                )
            } else {
                // Handle case where doctor is not found
                navController.popBackStack()
            }
        }

        composable("booking_success"){
            BookingSuccessScreen(
                onCartClicked = {navController.navigate("cart")}
            )
        }
    }
}