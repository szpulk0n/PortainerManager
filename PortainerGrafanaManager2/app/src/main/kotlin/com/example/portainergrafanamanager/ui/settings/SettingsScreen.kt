package com.example.portainergrafanamanager.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSaved: () -> Unit
) {
    val portainerUrl by viewModel.portainerUrl.collectAsState()
    val portainerApiKey by viewModel.portainerApiKey.collectAsState()
    val environmentId by viewModel.environmentId.collectAsState()
    val urlError by viewModel.urlError.collectAsState()
    val idError by viewModel.idError.collectAsState()
    val canSave by viewModel.canSave.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ustawienia", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = portainerUrl,
            onValueChange = { viewModel.onPortainerUrlChange(it) },
            label = { Text("Portainer URL") },
            isError = urlError != null,
            supportingText = { urlError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = environmentId,
            onValueChange = { viewModel.onEnvironmentIdChange(it) },
            label = { Text("Environment ID") },
            isError = idError != null,
            supportingText = { idError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = portainerApiKey,
            onValueChange = { viewModel.onPortainerApiKeyChange(it) },
            label = { Text("Portainer API Key") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.saveSettings(onSaved) },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zapisz")
        }
    }
}
