package com.example.healthsyncai.data.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentPickerScreen(
    viewModel: MedicalHistoryViewModel,
    onDone: () -> Unit
) {
    val context = LocalContext.current

    fun copyUriToAppStorage(uri: Uri, type: FileType): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val ext = if (type == FileType.PDF) ".pdf" else ".jpg"
        val outFile = File(context.filesDir, "file_${System.currentTimeMillis()}$ext")
        inputStream.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        return outFile
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val file = copyUriToAppStorage(it, FileType.PDF)
            file?.let { f -> viewModel.addFile(f, FileType.PDF) }
            onDone()
        }
    }

    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val file = copyUriToAppStorage(it, FileType.IMAGE)
            file?.let { f -> viewModel.addFile(f, FileType.IMAGE) }
            onDone()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Upload Document") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = { pdfLauncher.launch(arrayOf("application/pdf")) }) {
                Text("Pick PDF")
            }

            Button(onClick = { imageLauncher.launch(arrayOf("image/*")) }) {
                Text("Pick Image")
            }
        }
    }
}
