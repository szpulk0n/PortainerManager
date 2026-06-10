package com.example.portainergrafanamanager.ui.containers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portainergrafanamanager.data.model.ContainerResponse
import com.example.portainergrafanamanager.data.repository.PortainerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ContainersUiState {
    object Loading : ContainersUiState()
    data class Success(val containers: List<ContainerResponse>) : ContainersUiState()
    data class Error(val message: String) : ContainersUiState()
}

@HiltViewModel
class ContainersViewModel @Inject constructor(
    private val repository: PortainerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ContainersUiState>(ContainersUiState.Loading)
    val uiState: StateFlow<ContainersUiState> = _uiState.asStateFlow()

    init {
        loadContainers()
    }

    fun loadContainers() {
        viewModelScope.launch {
            _uiState.value = ContainersUiState.Loading
            try {
                val containers = repository.getContainers()
                _uiState.value = ContainersUiState.Success(containers)
            } catch (e: Exception) {
                _uiState.value = ContainersUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun startContainer(id: String) {
        viewModelScope.launch {
            try {
                repository.startContainer(id)
                loadContainers()
            } catch (e: Exception) {
                _uiState.value = ContainersUiState.Error("Start failed: ${e.message}")
            }
        }
    }

    fun stopContainer(id: String) {
        viewModelScope.launch {
            try {
                repository.stopContainer(id)
                loadContainers()
            } catch (e: Exception) {
                _uiState.value = ContainersUiState.Error("Stop failed: ${e.message}")
            }
        }
    }

    fun restartContainer(id: String) {
        viewModelScope.launch {
            try {
                repository.restartContainer(id)
                loadContainers()
            } catch (e: Exception) {
                _uiState.value = ContainersUiState.Error("Restart failed: ${e.message}")
            }
        }
    }
}