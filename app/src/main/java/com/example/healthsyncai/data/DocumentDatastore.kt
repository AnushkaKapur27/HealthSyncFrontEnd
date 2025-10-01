package com.example.healthsyncai.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DocumentDatastore(context: Context) {

    private val Context.dataStore by preferencesDataStore(name = "medical_history")
    private val ds = context.dataStore

    private val FILES_KEY = stringSetPreferencesKey("uploaded_files")

    // Stores absolute paths of files in app storage
    val uploadedFilesFlow: Flow<Set<String>> = ds.data.map { prefs ->
        prefs[FILES_KEY] ?: emptySet()
    }

    suspend fun saveFile(filePath: String) {
        ds.edit { prefs ->
            val current = prefs[FILES_KEY] ?: emptySet()
            prefs[FILES_KEY] = current + filePath
        }
    }

    // New method: Remove a specific file from the datastore
    suspend fun removeFile(filePath: String) {
        ds.edit { prefs ->
            val current = prefs[FILES_KEY] ?: emptySet()
            prefs[FILES_KEY] = current - filePath // Remove the specific file path
        }
    }

    // New method: Remove multiple files at once
    suspend fun removeFiles(filePaths: Set<String>) {
        ds.edit { prefs ->
            val current = prefs[FILES_KEY] ?: emptySet()
            prefs[FILES_KEY] = current - filePaths // Remove all specified file paths
        }
    }

    // New method: Check if a file exists in the datastore
    suspend fun hasFile(filePath: String): Boolean {
        var exists = false
        ds.data.map { prefs ->
            val current = prefs[FILES_KEY] ?: emptySet()
            exists = current.contains(filePath)
        }
        return exists
    }

    // New method: Get count of stored files
    suspend fun getFileCount(): Int {
        var count = 0
        ds.data.map { prefs ->
            val current = prefs[FILES_KEY] ?: emptySet()
            count = current.size
        }
        return count
    }

    suspend fun clearFiles() {
        ds.edit { prefs ->
            prefs[FILES_KEY] = emptySet()
        }
    }
}