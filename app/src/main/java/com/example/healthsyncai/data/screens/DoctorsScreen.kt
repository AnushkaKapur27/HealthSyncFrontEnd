package com.example.healthsyncai.data.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthsyncai.data.Doctor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsScreen(
    viewModel: DoctorsViewModel = viewModel(),
    onDoctorClick: (Doctor) -> Unit
) {
    val doctors by viewModel.doctors.collectAsState()
    val loading by viewModel.loading.collectAsState()

    // State for specialization filter
    var selectedSpecialization by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchDoctors()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Available Doctors") }) }
    ) { padding ->
        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            doctors.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No doctors found.")
                }
            }
            else -> {
                // Collect unique specializations dynamically
                val specializations = doctors.map { it.specialty }.distinct()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(12.dp)
                ) {
                    // Filter Dropdown
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box {
                            OutlinedButton(onClick = { expanded = true }) {
                                Text(selectedSpecialization ?: "Filter by Specialization")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                // Clear filter
                                DropdownMenuItem(
                                    text = { Text("All Specializations") },
                                    onClick = {
                                        selectedSpecialization = null
                                        expanded = false
                                    }
                                )
                                HorizontalDivider()

                                // Add dynamic options
                                specializations.forEach { spec ->
                                    DropdownMenuItem(
                                        text = { Text(spec) },
                                        onClick = {
                                            selectedSpecialization = spec
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedSpecialization != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = { selectedSpecialization = null }) {
                                Text("Clear Filter")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Apply filter
                    val filteredDoctors = if (selectedSpecialization != null) {
                        doctors.filter { it.specialty == selectedSpecialization }
                    } else {
                        doctors
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredDoctors) { doctor ->
                            DoctorCard(
                                doctor = doctor,
                                onDoctorClick = onDoctorClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorCard(
    doctor: Doctor,
    onDoctorClick: (Doctor) -> Unit
) {
    // State to track if card is expanded
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Always visible part - Only name, specialty, and fee
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doctor.full_name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = doctor.specialty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    doctor.consultation_fee?.let { fee ->
                        Text(
                            text = "₹$fee",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Avatar on right
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Doctor Avatar",
                    modifier = Modifier
                        .size(48.dp)
                        .padding(start = 12.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Expanded section with View Doctor button
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onDoctorClick(doctor) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("View Doctor")
                }
            }
        }
    }
}