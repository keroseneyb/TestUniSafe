package com.kerosene.testunisafe.feature.shopping.presentation

import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList

sealed interface ShoppingDialogState {
    data object CreateList : ShoppingDialogState
    data class AddItem(val listId: Int) : ShoppingDialogState
    data class EditItem(val listId: Int, val item: ShoppingItem) : ShoppingDialogState
}

sealed interface ShoppingContentState {
    data object Loading : ShoppingContentState
    data class Success(val lists: List<ShoppingList>) : ShoppingContentState
    data class Error(val message: String) : ShoppingContentState
    data object Empty : ShoppingContentState
}

data class ShoppingUiState(
    val contentState: ShoppingContentState = ShoppingContentState.Loading,
    val registrationCode: String? = null,
    val expandedListIds: Set<Int> = emptySet(),
    val activeDialog: ShoppingDialogState? = null,
    val snackbarMessage: String? = null
) {
    val shoppingLists: List<ShoppingList> 
        get() = (contentState as? ShoppingContentState.Success)?.lists ?: emptyList()
}
