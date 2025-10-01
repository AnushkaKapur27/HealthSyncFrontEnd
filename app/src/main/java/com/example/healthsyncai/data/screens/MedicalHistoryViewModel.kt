package com.example.healthsyncai.data.screens

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsyncai.data.DocumentDatastore
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.io.File

enum class FileType { PDF, IMAGE }
data class UploadedFile(val filePath: String, val type: FileType)

class MedicalHistoryViewModel(context: Context) : ViewModel() {

    private val datastore = DocumentDatastore(context)
    val uploadedFiles = mutableStateListOf<UploadedFile>()
    private val appContext = context.applicationContext

    init {
        viewModelScope.launch {
            datastore.uploadedFilesFlow.collect { paths ->
                uploadedFiles.clear()
                paths.forEach { path ->
                    val file = File(path)
                    if (file.exists()) {
                        uploadedFiles.add(
                            UploadedFile(
                                filePath = path,
                                type = inferType(path)
                            )
                        )
                    }
                }
            }
        }
    }

    fun addFile(file: File, type: FileType) {
        uploadedFiles.add(UploadedFile(file.absolutePath, type))
        viewModelScope.launch { datastore.saveFile(file.absolutePath) }
    }

    // New method: Remove file at specific index
    fun removeFileAt(index: Int) {
        if (index >= 0 && index < uploadedFiles.size) {
            val fileToRemove = uploadedFiles[index]
            uploadedFiles.removeAt(index)

            // Remove from datastore and delete physical file
            viewModelScope.launch {
                datastore.removeFile(fileToRemove.filePath)

                // Optional: Delete the physical file from storage
                try {
                    val file = File(fileToRemove.filePath)
                    if (file.exists()) {
                        file.delete()
                    }
                } catch (e: Exception) {
                    // Handle file deletion error if needed
                    e.printStackTrace()
                }
            }
        }
    }

    // New method: Remove multiple files by indices
    fun removeFilesAt(indices: List<Int>) {
        // Sort indices in descending order to avoid index shifting issues
        val sortedIndices = indices.sortedDescending()

        sortedIndices.forEach { index ->
            removeFileAt(index)
        }
    }

    // New method: Remove specific file by path
    fun removeFile(filePath: String) {
        val index = uploadedFiles.indexOfFirst { it.filePath == filePath }
        if (index != -1) {
            removeFileAt(index)
        }
    }

    fun clearAll() {
        // Delete all physical files before clearing the list
        uploadedFiles.forEach { uploadedFile ->
            try {
                val file = File(uploadedFile.filePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        uploadedFiles.clear()
        viewModelScope.launch { datastore.clearFiles() }
    }

    // New method: Get file count
    fun getFileCount(): Int = uploadedFiles.size

    // New method: Check if a file exists
    fun hasFile(filePath: String): Boolean {
        return uploadedFiles.any { it.filePath == filePath }
    }

    private fun inferType(path: String) =
        if (path.endsWith(".pdf")) FileType.PDF else FileType.IMAGE
}