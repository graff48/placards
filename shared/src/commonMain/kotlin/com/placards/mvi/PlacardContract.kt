package com.placards.mvi

import com.placards.domain.HouseholdItem

/**
 * MVI Contract for Placard component.
 * Defines the unidirectional data flow: Intent -> Reducer -> State -> View
 */
object PlacardContract {

    /**
     * Represents the UI state of a Placard
     */
    sealed class State {
        data object Loading : State()
        data class Content(
            val item: HouseholdItem,
            val isFavorite: Boolean = false
        ) : State()
        data class Error(val message: String) : State()
    }

    /**
     * User intents/actions that can be performed on a Placard
     */
    sealed class Intent {
        data class LoadItem(val itemId: String) : Intent()
        data object ToggleFavorite : Intent()
        data object ContactSeller : Intent()
        data object ShareItem : Intent()
        data object Retry : Intent()
    }

    /**
     * Side effects that should be handled by the UI layer
     */
    sealed class Effect {
        data class NavigateToContact(val sellerId: String) : Effect()
        data class ShareItem(val item: HouseholdItem) : Effect()
        data class ShowError(val message: String) : Effect()
        data object FavoriteAdded : Effect()
        data object FavoriteRemoved : Effect()
    }
}
