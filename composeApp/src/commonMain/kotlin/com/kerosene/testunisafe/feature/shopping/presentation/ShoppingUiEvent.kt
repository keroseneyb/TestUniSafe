package com.kerosene.testunisafe.feature.shopping.presentation

sealed class ShoppingUiEvent {
    data object LoadLists : ShoppingUiEvent()
    data class CreateList(val name: String) : ShoppingUiEvent()
    data class DeleteList(val id: Int) : ShoppingUiEvent()
    data class AddItem(val listId: Int, val name: String, val count: Int) : ShoppingUiEvent()
    data class UpdateItem(val listId: Int, val itemId: Int, val name: String, val count: Int) : ShoppingUiEvent()
    data class ToggleItemExpand(val listId: Int) : ShoppingUiEvent()
    data class RemoveItem(val listId: Int, val itemId: Int) : ShoppingUiEvent()
    data class MoveItem(val id: Int, val toId: Int) : ShoppingUiEvent()
    data class CrossItOff(val id: Int) : ShoppingUiEvent()
    data class ShowDialog(val state: ShoppingDialogState?) : ShoppingUiEvent()
    data object DismissError : ShoppingUiEvent()
    data class ShowSnackbar(val message: String) : ShoppingUiEvent()
    data object DismissSnackbar : ShoppingUiEvent()
    data class DragStart(val itemId: Int) : ShoppingUiEvent()
    data class Drag(val delta: Float) : ShoppingUiEvent()
    data object DragEnd : ShoppingUiEvent()
}
