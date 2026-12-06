package com.example.lab7.presentation.dashboard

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
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.dashboard.components.ConnectionStatusCard
import com.example.lab7.presentation.dashboard.components.LampControlCard
import com.example.lab7.presentation.dashboard.components.LatestReadingsCard
import com.example.lab7.presentation.dashboard.components.LightHeroCard
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardRoute(
    snackbarHostState: SnackbarHostState,
    onOpenSettings: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DashboardEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    DashboardScreen(state, viewModel::onAction, onOpenSettings)
}

@Composable
fun DashboardScreen(state: DashboardState, onAction: (DashboardAction) -> Unit, onOpenSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LightHeroCard(state.system, onOpenSettings)
        LampControlCard(state.system, onAction)
        ConnectionStatusCard(state.system.cloud, state.blePhase, onAction)
        LatestReadingsCard(state.latest)
    }
}

@Preview(name = "Норма", heightDp = 1100)
@Composable
private fun DashboardScreenNormalPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                DashboardState(PreviewData.normal, BlePhase.CONNECTED, PreviewData.readings.takeLast(5).reversed()),
                onAction = {}, onOpenSettings = {},
            )
        }
    }
}

@Preview(name = "Критичний стан, темна тема", heightDp = 1100, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardScreenCriticalPreview() {
    LightTrackerTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(DashboardState(PreviewData.critical, BlePhase.DISCONNECTED), onAction = {}, onOpenSettings = {})
        }
    }
}
