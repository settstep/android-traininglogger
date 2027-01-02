package com.settekorn.traininglogger.viewmodel

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.settekorn.traininglogger.data.DataExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class ExportViewModel(
    private val exporter: DataExporter,
    private val contentResolver: ContentResolver
) : ViewModel() {

    // One-time message for the user interface
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    fun showNoFilePicker() {
        _message.value = "Keine App zum Speichern von Dateien gefunden."
    }

    fun export(uri: Uri) {
        viewModelScope.launch {
            _message.value = try {
                // Read everything first, then open the file
                val json = exporter.createJson()
                withContext(Dispatchers.IO) {
                    // "wt" truncates an existing, longer file
                    val stream = contentResolver.openOutputStream(uri, "wt")
                        ?: throw IOException("No output stream for export file")
                    stream.bufferedWriter().use { it.write(json) }
                }
                "Daten exportiert"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ExportViewModel", "Export failed", e)
                "Export fehlgeschlagen. Die Datei ist möglicherweise unvollständig."
            }
        }
    }
}

class ExportViewModelFactory(
    private val exporter: DataExporter,
    private val contentResolver: ContentResolver
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T =
        ExportViewModel(exporter, contentResolver) as T
}
