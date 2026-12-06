package com.example.lab7.presentation.connection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.connection.components.BleHubCard
import com.example.lab7.presentation.connection.components.BleTerminalCard
import com.example.lab7.presentation.connection.components.CloudSyncCard
import com.example.lab7.presentation.connection.components.SystemLogCard
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ConnectionRoute(snackbarHostState: SnackbarHostState, viewModel: ConnectionViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ConnectionEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    ConnectionScreen(state, viewModel::onAction)
}

@Composable
fun ConnectionScreen(state: ConnectionState, onAction: (ConnectionAction) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BleHubCard(state.ble, onAction)
        BleTerminalCard(state.ble.logs)
        CloudSyncCard(state.cloud, state.hubUrl, state.mode, state.remoteStatus, onSyncNow = { onAction(ConnectionAction.SyncNow) })
        SystemLogCard(state.log)
    }
}

@Preview(heightDp = 1200)
@Composable
private fun ConnectionScreenPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ConnectionScreen(
                ConnectionState(ble = PreviewData.ble, cloud = PreviewData.normal.cloud, hubUrl = "http://127.0.0.1:8787/", log = PreviewData.normal.log),
                onAction = {},
            )
        }
    }
}
