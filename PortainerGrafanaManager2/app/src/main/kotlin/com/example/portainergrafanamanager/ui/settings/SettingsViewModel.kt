package com.example.portainergrafanamanager.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.portainergrafanamanager.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _portainerUrl = MutableStateFlow("")
    val portainerUrl: StateFlow<String> = _portainerUrl.asStateFlow()

    private val _portainerApiKey = MutableStateFlow("")
    val portainerApiKey: StateFlow<String> = _portainerApiKey.asStateFlow()

    private val _environmentId = MutableStateFlow("")
    val environmentId: StateFlow<String> = _environmentId.asStateFlow()

    private val _urlError = MutableStateFlow<String?>(null)
    val urlError: StateFlow<String?> = _urlError.asStateFlow()

    private val _idError = MutableStateFlow<String?>(null)
    val idError: StateFlow<String?> = _idError.asStateFlow()

    init {
        viewModelScope.launch {
            _portainerUrl.value = repository.portainerUrl.first()
            _portainerApiKey.value = repository.portainerApiKey.first()
            _environmentId.value = repository.environmentId.first()
            validateAll()
        }
    }

    fun onPortainerUrlChange(value: String) {
        _portainerUrl.value = value
        validateUrl(value)
    }

    fun onPortainerApiKeyChange(value: String) {
        _portainerApiKey.value = value
    }

    fun onEnvironmentIdChange(value: String) {
        _environmentId.value = value
        validateId(value)
    }

    private fun validateUrl(url: String) {
        _urlError.value = when {
            url.isBlank() -> "URL nie może być pusty"
            !url.startsWith("http://") && !url.startsWith("https://") -> "URL musi zaczynać się od http:// lub https://"
            else -> null
        }
    }

    private fun validateId(id: String) {
        _idError.value = when {
            id.isBlank() -> "ID nie może być puste"
            id.toIntOrNull() == null -> "ID musi być liczbą"
            else -> null
        }
    }

    private fun validateAll() {
        validateUrl(_portainerUrl.value)
        validateId(_environmentId.value)
    }

    val canSave: StateFlow<Boolean> = combine(_urlError, _idError) { urlErr, idErr ->
        urlErr == null && idErr == null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun saveSettings(onSuccess: () -> Unit) {
        if (_urlError.value != null || _idError.value != null) return

        viewModelScope.launch {
            repository.saveSettings(
                _portainerUrl.value.trim().removeSuffix("/"),
                _portainerApiKey.value.trim(),
                _environmentId.value.trim()
            )
            onSuccess()
        }
    }
}
