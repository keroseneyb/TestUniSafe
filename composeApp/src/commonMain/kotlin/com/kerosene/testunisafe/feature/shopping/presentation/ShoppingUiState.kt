package com.kerosene.testunisafe.feature.shopping.presentation

import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList

sealed interface ShoppingDialogState {
    data object CreateList : ShoppingDialogState
    data class AddItem(val listId: Int) : ShoppingDialogState
    data class EditItem(val listId: Int, val item: ShoppingItem) : ShoppingDialogState
}

sealed interface ShoppingContentState {
    fun lists(): List<ShoppingList> = emptyList()
    fun update(newLists: List<ShoppingList>): ShoppingContentState =
        if (newLists.isEmpty()) Empty else Success(newLists)

    data object Loading : ShoppingContentState
    data class Success(val lists: List<ShoppingList>) : ShoppingContentState {
        override fun lists() = lists
    }
    data class Error(val message: String) : ShoppingContentState
    data object Empty : ShoppingContentState
}

data class ShoppingUiState(
    val contentState: ShoppingContentState = ShoppingContentState.Loading,
    val registrationCode: String? = null,
    val expandedListIds: Set<Int> = emptySet(),
    val activeDialog: ShoppingDialogState? = null,
    val snackbarMessage: String? = null,
    val draggedItemId: Int? = null,
    val dragOffset: Float = 0f
) {
    val shoppingLists: List<ShoppingList> get() = contentState.lists()

    fun updateLists(newLists: List<ShoppingList>) = copy(
        contentState = contentState.update(newLists)
    )

    fun modifyLists(transform: (List<ShoppingList>) -> List<ShoppingList>) =
        updateLists(transform(shoppingLists))

    fun updateItemInLists(listId: Int, transform: (ShoppingList) -> ShoppingList) =
        modifyLists { lists ->
            lists.map { if (it.id == listId) transform(it) else it }
        }
}

fun List<ShoppingList>.findListByItemId(itemId: Int) = find { list -> list.items.any { it.id == itemId } }
