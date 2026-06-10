package com.example.portainergrafanamanager.ui.containers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.portainergrafanamanager.data.model.ContainerResponse
import com.example.portainergrafanamanager.ui.components.ErrorView
import com.example.portainergrafanamanager.ui.containers.adapter.ContainerAdapter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContainersScreen(
    viewModel: ContainersViewModel,
    onShowLogs: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Remember the adapter to avoid re-creation
    val adapter = remember {
        ContainerAdapter(
            onStart = { viewModel.startContainer(it) },
            onStop = { viewModel.stopContainer(it) },
            onRestart = { viewModel.restartContainer(it) },
            onLogs = { onShowLogs(it) }
        )
    }

    PullToRefreshBox(
        isRefreshing = uiState is ContainersUiState.Loading,
        onRefresh = { viewModel.loadContainers() },
        modifier = Modifier.fillMaxSize()
    ) {
        when (val state = uiState) {
            is ContainersUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is ContainersUiState.Success -> {
                AndroidView(
                    factory = { context ->
                        RecyclerView(context).apply {
                            layoutManager = LinearLayoutManager(context)
                            this.adapter = adapter
                        }
                    },
                    update = { recyclerView ->
                        adapter.submitList(state.containers)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            is ContainersUiState.Error -> {
                ErrorView(
                    message = state.message,
                    onRetry = { viewModel.loadContainers() }
                )
            }
        }
    }
}

@Composable
fun ContainerItem(
    container: ContainerResponse,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onLogs: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = container.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(text = container.status, style = MaterialTheme.typography.bodySmall)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLogs) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Logs",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val statusColor = if (container.state == "running") Color.Green else Color.Red
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(statusColor, shape = MaterialTheme.shapes.small)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onStart,
                    enabled = container.state != "running",
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Start", style = MaterialTheme.typography.labelSmall)
                }

                OutlinedButton(
                    onClick = onStop,
                    enabled = container.state == "running",
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Stop", style = MaterialTheme.typography.labelSmall)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Restart", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}