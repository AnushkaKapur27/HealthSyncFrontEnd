package com.example.healthsyncai.data.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.ripple.rememberRipple
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalHistoryScreen(
    viewModel: MedicalHistoryViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Track selected files for batch operations
    val selectedFiles = remember { mutableStateListOf<Int>() } // Using indices
    var showDeleteDialog by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    // Function to copy selected file into app storage
    fun copyUriToAppStorage(uri: Uri, type: FileType): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val ext = if (type == FileType.PDF) ".pdf" else ".jpg"
        val outFile = File(context.filesDir, "file_${System.currentTimeMillis()}$ext")
        inputStream.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        return outFile
    }

    // Launcher for picking both PDFs and images
    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val type = when {
                context.contentResolver.getType(it)?.contains("pdf") == true -> FileType.PDF
                else -> FileType.IMAGE
            }
            val file = copyUriToAppStorage(it, type)
            file?.let { f -> viewModel.addFile(f, type) }
        }
    }

    if (submitted) {
        SuccessScreen()
    } else {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Medical History") })
            },
            floatingActionButton = {
                if (selectedFiles.isNotEmpty()) {
                    FloatingActionButton(
                        onClick = { showDeleteDialog = true },
                        containerColor = MaterialTheme.colorScheme.error
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Selected")
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Upload button
                Button(onClick = { filePickerLauncher.launch(arrayOf("application/pdf", "image/*")) }) {
                    Text("Upload")
                }

                // Show selection count and send button if any files are selected
                if (selectedFiles.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${selectedFiles.size} file(s) selected",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = {
                                    // Remove submitted files from the list
                                    scope.launch {
                                        // Remove files in reverse order to maintain indices
                                        selectedFiles.sortedDescending().forEach { index ->
                                            if (index < viewModel.uploadedFiles.size) {
                                                viewModel.removeFileAt(index)
                                            }
                                        }
                                        selectedFiles.clear()
                                        submitted = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Send for Analysis")
                            }
                        }
                    }
                }

                // List of uploaded files
                if (viewModel.uploadedFiles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No documents uploaded yet.\nTap Upload to add files.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = viewModel.uploadedFiles,
                            key = { item -> item.filePath } // Stable key
                        ) { file ->
                            val fileIndex = viewModel.uploadedFiles.indexOf(file)
                            val isSelected = selectedFiles.contains(fileIndex)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = rememberRipple()
                                    ) {
                                        if (isSelected) {
                                            selectedFiles.remove(fileIndex)
                                        } else {
                                            selectedFiles.add(fileIndex)
                                        }
                                    },
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = if (isSelected) 8.dp else 2.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        when (file.type) {
                                            FileType.PDF -> {
                                                Column {
                                                    Text(
                                                        text = "📄 ${File(file.filePath).nameWithoutExtension}",
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = if (isSelected)
                                                            MaterialTheme.colorScheme.onPrimaryContainer
                                                        else
                                                            MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "PDF Document",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (isSelected)
                                                            MaterialTheme.colorScheme.onPrimaryContainer
                                                        else
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            FileType.IMAGE -> {
                                                val bitmap = BitmapFactory.decodeFile(file.filePath)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    bitmap?.let {
                                                        Image(
                                                            bitmap = it.asImageBitmap(),
                                                            contentDescription = "Uploaded Image",
                                                            modifier = Modifier.size(48.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(12.dp))
                                                    }
                                                    Column {
                                                        Text(
                                                            text = "🖼️ ${File(file.filePath).nameWithoutExtension}",
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            color = if (isSelected)
                                                                MaterialTheme.colorScheme.onPrimaryContainer
                                                            else
                                                                MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "Image File",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isSelected)
                                                                MaterialTheme.colorScheme.onPrimaryContainer
                                                            else
                                                                MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                selectedFiles.add(fileIndex)
                                            } else {
                                                selectedFiles.remove(fileIndex)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Delete confirmation dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Files") },
                text = {
                    Text("Are you sure you want to delete ${selectedFiles.size} selected file(s)? This action cannot be undone.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            scope.launch {
                                // Delete selected files (in reverse order to maintain indices)
                                selectedFiles.sortedDescending().forEach { index ->
                                    if (index < viewModel.uploadedFiles.size) {
                                        viewModel.removeFileAt(index)
                                    }
                                }
                                selectedFiles.clear()
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}