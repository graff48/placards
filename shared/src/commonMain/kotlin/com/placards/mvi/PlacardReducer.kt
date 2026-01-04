package com.placards.mvi

import com.placards.mvi.PlacardContract.State
import com.placards.mvi.PlacardContract.Intent
import com.placards.mvi.PlacardContract.Effect

/**
 * Pure function that reduces intents into new states.
 * This is the core of the MVI pattern - predictable state transitions.
 */
class PlacardReducer {

    data class ReduceResult(
        val state: State,
        val effects: List<Effect> = emptyList()
    )

    fun reduce(currentState: State, intent: Intent): ReduceResult {
        return when (intent) {
            is Intent.LoadItem -> reduceLoadItem(intent)
            is Intent.ToggleFavorite -> reduceToggleFavorite(currentState)
            is Intent.ContactSeller -> reduceContactSeller(currentState)
            is Intent.ShareItem -> reduceShareItem(currentState)
            is Intent.Retry -> reduceRetry(currentState)
        }
    }

    private fun reduceLoadItem(intent: Intent.LoadItem): ReduceResult {
        // In a real app, this would trigger an async load
        // For now, return loading state
        return ReduceResult(State.Loading)
    }

    private fun reduceToggleFavorite(currentState: State): ReduceResult {
        return when (currentState) {
            is State.Content -> {
                val newFavoriteState = !currentState.isFavorite
                val effect = if (newFavoriteState) Effect.FavoriteAdded else Effect.FavoriteRemoved
                ReduceResult(
                    state = currentState.copy(isFavorite = newFavoriteState),
                    effects = listOf(effect)
                )
            }
            else -> ReduceResult(currentState)
        }
    }

    private fun reduceContactSeller(currentState: State): ReduceResult {
        return when (currentState) {
            is State.Content -> ReduceResult(
                state = currentState,
                effects = listOf(Effect.NavigateToContact(currentState.item.seller.id))
            )
            else -> ReduceResult(currentState)
        }
    }

    private fun reduceShareItem(currentState: State): ReduceResult {
        return when (currentState) {
            is State.Content -> ReduceResult(
                state = currentState,
                effects = listOf(Effect.ShareItem(currentState.item))
            )
            else -> ReduceResult(currentState)
        }
    }

    private fun reduceRetry(currentState: State): ReduceResult {
        return when (currentState) {
            is State.Error -> ReduceResult(State.Loading)
            else -> ReduceResult(currentState)
        }
    }
}
