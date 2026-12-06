package com.example.lab7.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.lab7.presentation.connection.ConnectionRoute
import com.example.lab7.presentation.dashboard.DashboardRoute
import com.example.lab7.presentation.history.HistoryRoute
import com.example.lab7.presentation.root.RootEvent
import com.example.lab7.presentation.root.RootViewModel
import com.example.lab7.presentation.rules.RulesRoute
import com.example.lab7.presentation.sensors.SensorsRoute
import com.example.lab7.presentation.settings.SettingsRoute
import org.koin.compose.viewmodel.koinViewModel

/** Каркас застосунку: верхня панель, нижня навігація і один snackbar для всіх повідомлень. */
@Composable
fun AppRoot(rootViewModel: RootViewModel = koinViewModel()) {
    var destination by rememberSaveable { mutableStateOf(Destination.DASHBOARD) }
    var previous by rememberSaveable { mutableStateOf(Destination.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(rootViewModel) {
        rootViewModel.events.collect { event ->
            when (event) {
                is RootEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }

    fun open(target: Destination) {
        if (target == destination) return
        previous = destination
        destination = target
    }

    BackHandler(enabled = destination == Destination.SETTINGS) { destination = previous }

    Scaffold(
        topBar = {
            AppTopBar(destination, onBack = { destination = previous }, onOpenSettings = { open(Destination.SETTINGS) })
        },
        bottomBar = {
            if (destination.inBottomBar) AppBottomBar(destination, onSelect = ::open)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (destination) {
                Destination.DASHBOARD -> DashboardRoute(snackbarHostState, onOpenSettings = { open(Destination.SETTINGS) })
                Destination.HISTORY -> HistoryRoute(snackbarHostState)
                Destination.RULES -> RulesRoute(snackbarHostState)
                Destination.CONNECTION -> ConnectionRoute(snackbarHostState)
                Destination.SENSORS -> SensorsRoute()
                Destination.SETTINGS -> SettingsRoute(snackbarHostState)
            }
        }
    }
}
