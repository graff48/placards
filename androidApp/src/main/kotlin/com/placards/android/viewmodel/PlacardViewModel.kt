package com.placards.android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.placards.domain.SampleData
import com.placards.mvi.PlacardContract.Effect
import com.placards.mvi.PlacardContract.Intent
import com.placards.mvi.PlacardContract.State
import com.placards.mvi.PlacardReducer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel implementing the MVI pattern for Placard.
 *
 * Flow: Intent -> ViewModel -> Reducer -> State -> UI
 *       UI observes State and emits Intents
 *       Effects are one-shot events (navigation, toasts, etc.)
 */
class PlacardViewModel(
    private val initialItemId: String
) : ViewModel() {

    private val reducer = PlacardReducer()

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effects = Channel<Effect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        // Load initial item
        processIntent(Intent.LoadItem(initialItemId))
    }

    class Factory(private val itemId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlacardViewModel(itemId) as T
        }
    }

    /**
     * Process user intent and update state accordingly.
     * This is the single entry point for all user actions.
     */
    fun processIntent(intent: Intent) {
        viewModelScope.launch {
            when (intent) {
                is Intent.LoadItem -> handleLoadItem(intent.itemId)
                is Intent.Retry -> handleRetry()
                else -> {
                    // Use reducer for synchronous state transitions
                    val result = reducer.reduce(_state.value, intent)
                    _state.value = result.state
                    result.effects.forEach { effect ->
                        _effects.send(effect)
                    }
                }
            }
        }
    }

    private suspend fun handleLoadItem(itemId: String) {
        _state.value = State.Loading

        // Simulate network delay
        delay(500)

        // Find item (in real app, this would be a repository call)
        val item = SampleData.sampleItems.find { it.id == itemId }

        _state.value = if (item != null) {
            State.Content(item = item, isFavorite = false)
        } else {
            State.Error("Item not found")
        }
    }

    private suspend fun handleRetry() {
        val currentState = _state.value
        if (currentState is State.Error) {
            handleLoadItem(initialItemId)
        }
    }
}
