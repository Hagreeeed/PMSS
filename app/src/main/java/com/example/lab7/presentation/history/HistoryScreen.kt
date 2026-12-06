package com.example.lab7.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7.domain.usecase.history.HistorySummary
import com.example.lab7.presentation.common.components.EmptyState
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.history.components.EventItem
import com.example.lab7.presentation.history.components.HistoryStatsRow
import com.example.lab7.presentation.history.components.LuxHistoryChart
import com.example.lab7.presentation.history.components.RangeSelector
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HistoryRoute(snackbarHostState: SnackbarHostState, viewModel: HistoryViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HistoryEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    HistoryScreen(state, viewModel::onAction)
}

@Composable
fun HistoryScreen(state: HistoryState, onAction: (HistoryAction) -> Unit) {
    val summary = state.summary
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        item { HistoryStatsRow(summary) }
        item {
            SectionCard("Освітленість після фільтра, лк", icon = Icons.Outlined.ShowChart) {
                RangeSelector(state.range, onSelect = { onAction(HistoryAction.SelectRange(it)) })
                if (summary.measurements.size < 2) EmptyState("Для графіка потрібні щонайменше два вимірювання")
                else LuxHistoryChart(summary.measurements)
            }
        }
        item { Text("Події", style = MaterialTheme.typography.titleLarge) }
        if (summary.events.isEmpty()) item { EmptyState("Подій ще немає") }
        items(summary.events, key = { it.id }) { EventItem(it) }
    }
}

@Preview(heightDp = 900)
@Composable
private fun HistoryScreenPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistoryScreen(
                HistoryState(summary = HistorySummary(PreviewData.readings, PreviewData.events, 160f, 585f, 420f), loading = false),
                onAction = {},
            )
        }
    }
}

@Preview
@Composable
private fun HistoryScreenEmptyPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) { HistoryScreen(HistoryState(loading = false), onAction = {}) }
    }
}
