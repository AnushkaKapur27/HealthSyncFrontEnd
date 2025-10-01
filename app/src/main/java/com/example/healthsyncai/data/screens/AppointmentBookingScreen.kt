package com.example.healthsyncai.data.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthsyncai.data.CartItem
import com.example.healthsyncai.data.CartItemType
import com.example.healthsyncai.data.Doctor
import com.example.healthsyncai.data.screens.CartViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

data class TimeSlot(
    val time: String,
    val isAvailable: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentBookingScreen(
    doctor: Doctor,
    cartViewModel: CartViewModel,
    onBackClick: () -> Unit,
    onAppointmentAdded: (Doctor, LocalDate, String) -> Unit
) {
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedTimeSlot by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Generate available time slots
    val timeSlots = remember {
        listOf(
            TimeSlot("09:00 AM", true),
            TimeSlot("09:30 AM", true),
            TimeSlot("10:00 AM", false), // unavailable slot
            TimeSlot("10:30 AM", true),
            TimeSlot("11:00 AM", true),
            TimeSlot("11:30 AM", true),
            TimeSlot("02:00 PM", true),
            TimeSlot("02:30 PM", true),
            TimeSlot("03:00 PM", true),
            TimeSlot("03:30 PM", false), // unavailable slot
            TimeSlot("04:00 PM", true),
            TimeSlot("04:30 PM", true),
            TimeSlot("05:00 PM", true),
            TimeSlot("05:30 PM", true)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Doctor Info Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Appointment with",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = doctor.full_name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = doctor.specialty,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            doctor.consultation_fee?.let { fee ->
                                Text(
                                    text = "Fee: ₹$fee",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Date Selection Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Select Date",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Calendar"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedDate?.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                                    ?: "Select Date"
                            )
                        }
                    }
                }
            }

            // Time Slot Selection Section
            if (selectedDate != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Select Time Slot",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.height(200.dp) // Fixed height to prevent infinite height
                            ) {
                                items(timeSlots) { timeSlot ->
                                    TimeSlotCard(
                                        timeSlot = timeSlot,
                                        isSelected = selectedTimeSlot == timeSlot.time,
                                        onTimeSlotClick = { time ->
                                            if (timeSlot.isAvailable) {
                                                selectedTimeSlot = time
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Booking Summary and Confirm Button
            if (selectedDate != null && selectedTimeSlot != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Booking Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Date: ${selectedDate?.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Time: $selectedTimeSlot",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Doctor: ${doctor.full_name}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            doctor.consultation_fee?.let { fee ->
                                Text(
                                    text = "Fee: ₹$fee",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            selectedDate?.let { date ->
                                selectedTimeSlot?.let { time ->
                                    // Create CartItem for appointment
                                    val appointmentCartItem = CartItem(
                                        id = System.currentTimeMillis().toInt(), // Generate unique ID
                                        name = "Appointment with ${doctor.full_name}",
                                        type = CartItemType.APPOINTMENT,
                                        price = doctor.consultation_fee,
                                        doctorName = doctor.full_name,
                                        specialty = doctor.specialty,
                                        appointmentDate = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                                        appointmentTime = time
                                    )

                                    // Add to cart
                                    cartViewModel.addItem(appointmentCartItem)

                                    // Navigate to your existing success screen
                                    onAppointmentAdded(doctor, date, time)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Add to Cart",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDateSelected = { date ->
                selectedDate = date
                selectedTimeSlot = null // Reset time slot when date changes
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun TimeSlotCard(
    timeSlot: TimeSlot,
    isSelected: Boolean,
    onTimeSlotClick: (String) -> Unit
) {
    val backgroundColor = when {
        !timeSlot.isAvailable -> MaterialTheme.colorScheme.surfaceVariant
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }

    val contentColor = when {
        !timeSlot.isAvailable -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        onClick = if (timeSlot.isAvailable) {
            { onTimeSlotClick(timeSlot.time) }
        } else {
            { }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = timeSlot.time,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = LocalDate.ofEpochDay(millis / (24 * 60 * 60 * 1000))
                        onDateSelected(date)
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}