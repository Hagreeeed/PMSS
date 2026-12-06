package com.example.lab7.presentation.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.lab7.presentation.common.components.EmptyState
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.rules.components.RuleEditorCard
import com.example.lab7.presentation.rules.components.RuleItem
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RulesRoute(snackbarHostState: SnackbarHostState, viewModel: RulesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RulesEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    RulesScreen(state, viewModel::onAction)
}

@Composable
fun RulesScreen(state: RulesState, onAction: (RulesAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Дія виконується один раз, коли умова стає істинною. Лампа горить, поки умова виконується.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (state.rules.isEmpty()) item { EmptyState("Правил ще немає") }
        items(state.rules, key = { it.id }) { rule ->
            RuleItem(
                rule = rule,
                active = rule.id in state.activeIds,
                onToggle = { onAction(RulesAction.Toggle(rule)) },
                onDelete = { onAction(RulesAction.Delete(rule)) },
            )
        }
        item { RuleEditorCard(state, onAction) }
    }
}

@Preview(heightDp = 900)
@Composable
private fun RulesScreenPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RulesScreen(RulesState(rules = PreviewData.rules, activeIds = setOf(1L)), onAction = {})
        }
    }
}
