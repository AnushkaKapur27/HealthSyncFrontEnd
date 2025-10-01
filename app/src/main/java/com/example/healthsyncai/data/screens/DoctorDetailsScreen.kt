package com.example.healthsyncai.data.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.healthsyncai.data.Doctor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Testimonial(
    val patientName: String,
    val rating: Int,
    val comment: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDetailsScreen(
    doctor: Doctor,
    onBackClick: () -> Unit,
    onBookAppointment: (Doctor) -> Unit
) {
    // Dummy testimonials - same for all doctors as requested
    val testimonials = remember {
        listOf(
            Testimonial(
                patientName = "Rajesh Kumar",
                rating = 5,
                comment = "Excellent doctor with great bedside manner. Very thorough in diagnosis and treatment."
            ),
            Testimonial(
                patientName = "Priya Sharma",
                rating = 4,
                comment = "Professional and knowledgeable. Took time to explain my condition clearly."
            ),
            Testimonial(
                patientName = "Amit Patel",
                rating = 5,
                comment = "Highly recommended! Quick appointment booking and effective treatment."
            ),
            Testimonial(
                patientName = "Sneha Reddy",
                rating = 4,
                comment = "Very patient and understanding. Made me feel comfortable during consultation."
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doctor Details") },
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
            // Doctor Profile Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Doctor Avatar",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = doctor.full_name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = doctor.specialty,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                doctor.rating?.let { rating ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Rating",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = " $rating",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Doctor Information Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Information",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        doctor.consultation_fee?.let { fee ->
                            InfoRow(label = "Consultation Fee", value = "₹$fee")
                        }

                        doctor.location?.let { location ->
                            InfoRow(label = "Location", value = location)
                        }

                        doctor.email?.let { email ->
                            InfoRow(label = "Email", value = email)
                        }

                        doctor.phone?.let { phone ->
                            InfoRow(label = "Phone", value = phone)
                        }

                        InfoRow(
                            label = "Availability",
                            value = if (doctor.is_available) "Available" else "Not Available"
                        )
                    }
                }
            }

            // Testimonials Section
            item {
                Text(
                    text = "Patient Testimonials",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(testimonials) { testimonial ->
                TestimonialCard(testimonial = testimonial)
            }

            // Book Appointment Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onBookAppointment(doctor) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = doctor.is_available
                ) {
                    Text(
                        text = if (doctor.is_available) "Book Appointment" else "Not Available",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(2f)
        )
    }
}

@Composable
fun TestimonialCard(testimonial: Testimonial) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = testimonial.patientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(testimonial.rating) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = testimonial.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}