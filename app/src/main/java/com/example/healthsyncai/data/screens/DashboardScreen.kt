import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.layout.FlowRowScopeInstance.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*   // ✅ Import all filled icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.healthsyncai.data.AuthPrefs
import androidx.compose.animation.core.*
import androidx.compose.foundation.lazy.LazyColumn
import kotlinx.coroutines.isActive


@Composable
fun DashboardScreen(
    onLogout: () -> Unit,
    onLabClicked: () -> Unit,
    onCartClicked: () -> Unit,
    onMedicalHistoryClicked: () -> Unit,
    onChatClicked: () -> Unit
) {
    var placeholderMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Good Morning!", style = MaterialTheme.typography.titleLarge)
                    Text("How can we help you today?", style = MaterialTheme.typography.bodyMedium)
                }
                Box {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cart button
                        IconButton(onClick = { onCartClicked() }) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        // Profile button
                        IconButton(onClick = { expanded = true }) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = {
                                expanded = false
                                AuthPrefs.clearToken(context)
                                onLogout()
                            }
                        )
                    }
                }

            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Heart rate + Health score
            InfoCardsMarquee()

            Text("Health Services", style = MaterialTheme.typography.titleMedium)

            if (placeholderMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = placeholderMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Service items with placeholders
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    ServiceItem(
                        title = "Online Consultation",
                        description = "Chat with verified doctors",
                        icon = Icons.Default.Call, // 🎥 video icon exists
                        color = Color(0xFF42A5F5),
                        onClick = onChatClicked
                    )
                }

                item {
                    ServiceItem(
                        title = "Book Medicines",
                        description = "Order medicines online",
                        icon = Icons.Default.Menu, // ✅ Replaced Medication
                        color = Color(0xFF66BB6A)
                    ) { placeholderMessage = "Book Medicines clicked!" }
                }

                item {
                    ServiceItem(
                        title = "Lab Tests",
                        description = "Book diagnostic tests",
                        icon = Icons.Default.AddCircle, // ✅ works
                        color = Color(0xFFAB47BC),
                        onClick = onLabClicked
                    )
                }

                item {
                    ServiceItem(
                        title = "Health Records",
                        description = "View your medical history",
                        icon = Icons.Default.Create, // ✅ replaced HealthAndSafety
                        color = Color(0xFFFFA726),
                        onClick = onMedicalHistoryClicked
                    )
                }
            }

        }
    }
}

@Composable
fun InfoCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color) {
    Card(
        modifier = Modifier
            .width(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun ServiceItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = MutableInteractionSource(),
                indication = null
            ) { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(28.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}




@Composable
fun InfoCardsMarquee() {
    // Infinite transition
    val infiniteTransition = rememberInfiniteTransition(label = "marquee")

    // Animate offset back and forth
    val offsetX by infiniteTransition.animateFloat(
        initialValue = 150f,          // start (no shift)
        targetValue = -150f,        // how far left to scroll
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse   // 👈 ping-pong effect
        ),
        label = "offsetAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Row(
            modifier = Modifier
                .offset(x = offsetX.dp)   // apply animation here
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InfoCard(
                title = "Heart Rate",
                value = "72 BPM",
                icon = Icons.Default.Favorite,
                iconTint = Color.Red
            )
            InfoCard(
                title = "Health Score",
                value = "85/100",
                icon = Icons.Default.FavoriteBorder,
                iconTint = Color(0xFF4CAF50)
            )
        }
    }
}


