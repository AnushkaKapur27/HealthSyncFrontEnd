package com.example.healthsyncai.data.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthsyncai.data.CartItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabTestScreen(
    viewModel: LabTestViewModel = viewModel(),
    cartViewModel: CartViewModel,
    onCartClick: () -> Unit
) {
    val labTests by viewModel.labTests.collectAsState()
    val cart by cartViewModel.cart.collectAsState()

    LaunchedEffect(Unit) { viewModel.fetchLabTests() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Available Lab Tests") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onCartClick() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            items(labTests) { test ->
                val inCart = cart.any { it.id == test.id }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            text = test.test_name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        IconButton(
                            onClick = {
                                val item = CartItem(test.id, test.test_name)
                                if (inCart) cartViewModel.removeItem(item)
                                else cartViewModel.addItem(item)
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (inCart) Color.Red else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = if (inCart) Icons.Default.Delete else Icons.Default.AddCircle,
                                contentDescription = if (inCart) "Remove" else "Add"
                            )
                        }
                    }
                }
            }
        }
    }
}
