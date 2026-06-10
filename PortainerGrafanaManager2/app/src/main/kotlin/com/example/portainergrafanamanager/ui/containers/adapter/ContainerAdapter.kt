package com.example.portainergrafanamanager.ui.containers.adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.portainergrafanamanager.data.model.ContainerResponse
import com.example.portainergrafanamanager.ui.containers.ContainerItem
import com.example.portainergrafanamanager.ui.theme.PortainerManagerTheme

class ContainerAdapter(
    private val onStart: (String) -> Unit,
    private val onStop: (String) -> Unit,
    private val onRestart: (String) -> Unit,
    private val onLogs: (String) -> Unit
) : ListAdapter<ContainerResponse, ContainerAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ComposeView(parent.context))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val container = getItem(position)
        holder.composeView.setContent {
            PortainerManagerTheme {
                ContainerItem(
                    container = container,
                    onStart = { onStart(container.id) },
                    onStop = { onStop(container.id) },
                    onRestart = { onRestart(container.id) },
                    onLogs = { onLogs(container.id) }
                )
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<ContainerResponse>() {
            override fun areItemsTheSame(oldItem: ContainerResponse, newItem: ContainerResponse): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: ContainerResponse, newItem: ContainerResponse): Boolean {
                return oldItem == newItem
            }
        }
    }
}