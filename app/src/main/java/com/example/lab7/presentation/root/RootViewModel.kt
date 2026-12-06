package com.example.lab7.presentation.root

import androidx.lifecycle.viewModelScope
import com.example.lab7.domain.usecase.system.ObserveSystemErrorsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RootViewModel(
    observeErrors: ObserveSystemErrorsUseCase,
    observeState: ObserveSystemStateUseCase,
    private val errorMapper: ErrorMessageMapper,
) : MviViewModel<RootState, RootAction, RootEvent>(RootState()) {

    init {
        viewModelScope.launch {
            observeErrors().collect { error -> sendEvent(RootEvent.ShowMessage(errorMapper.map(error))) }
        }
        viewModelScope.launch {
            observeState().map { it.running }.distinctUntilChanged().collect { running -> setState { copy(running = running) } }
        }
    }

    override fun onAction(action: RootAction) = Unit
}
