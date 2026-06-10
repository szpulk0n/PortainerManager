package com.example.portainergrafanamanager.ui.logs

import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portainergrafanamanager.data.repository.PortainerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

sealed class LogsUiState {
    object Loading : LogsUiState()
    data class Success(val logs: String) : LogsUiState()
    data class Error(val message: String) : LogsUiState()
}

@HiltViewModel
class LogsViewModel @Inject constructor(
    private val repository: PortainerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LogsUiState>(LogsUiState.Loading)
    val uiState: StateFlow<LogsUiState> = _uiState.asStateFlow()

    private val _saveStatus = MutableStateFlow<String?>(null)
    val saveStatus: StateFlow<String?> = _saveStatus.asStateFlow()

    fun loadLogs(containerId: String) {
        viewModelScope.launch {
            _uiState.value = LogsUiState.Loading
            try {
                val logs = repository.getContainerLogs(containerId)
                // Reverse lines to show newest first
                val reversedLogs = logs.lines().asReversed().joinToString("\n")
                _uiState.value = LogsUiState.Success(reversedLogs)
            } catch (e: Exception) {
                _uiState.value = LogsUiState.Error(e.message ?: "Failed to fetch logs")
            }
        }
    }

    fun saveLogsToFile(containerId: String, logs: String) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val timestamp = "${now.year}${now.monthNumber}${now.dayOfMonth}_${now.hour}${now.minute}${now.second}"
                val fileName = "logs_${containerId}_$timestamp.txt"
                val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(directory, fileName)
                
                FileOutputStream(file).use { 
                    it.write(logs.toByteArray())
                }
                _saveStatus.value = "Zapisano w: ${file.absolutePath}"
            } catch (e: Exception) {
                _saveStatus.value = "Błąd zapisu: ${e.message}"
            }
        }
    }
    
    fun clearSaveStatus() {
        _saveStatus.value = null
    }
}