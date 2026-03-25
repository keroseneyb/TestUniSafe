package com.kerosene.testunisafe.feature.shopping.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.domain.usecase.AddItemToListUseCase
import com.kerosene.testunisafe.domain.usecase.CreateShoppingListUseCase
import com.kerosene.testunisafe.domain.usecase.CrossItOffUseCase
import com.kerosene.testunisafe.domain.usecase.GetAllShoppingListsUseCase
import com.kerosene.testunisafe.domain.usecase.MoveItemUseCase
import com.kerosene.testunisafe.domain.usecase.RemoveItemFromListUseCase
import com.kerosene.testunisafe.domain.usecase.RemoveShoppingListUseCase
import com.kerosene.testunisafe.domain.usecase.UpdateItemInListUseCase
import com.kerosene.testunisafe.utils.performAction
import com.kerosene.testunisafe.utils.performOptimisticAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShoppingViewModel(
    private val getAllShoppingListsUseCase: GetAllShoppingListsUseCase,
    private val createShoppingListUseCase: CreateShoppingListUseCase,
    private val removeShoppingListUseCase: RemoveShoppingListUseCase,
    private val addItemToListUseCase: AddItemToListUseCase,
    private val removeItemFromListUseCase: RemoveItemFromListUseCase,
    private val updateItemInListUseCase: UpdateItemInListUseCase,
    private val moveItemUseCase: MoveItemUseCase,
    private val crossItOffUseCase: CrossItOffUseCase,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShoppingUiState())
    val uiState: StateFlow<ShoppingUiState> = _uiState.asStateFlow()

    init {
        loadLists()
        startPolling()
        observeRegistrationCode()
    }

    private fun observeRegistrationCode() {
        viewModelScope.launch {
            sessionManager.registrationCode.collect { code ->
                updateState { copy(registrationCode = code) }
            }
        }
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                delay(1500)
                loadListsSilent()
            }
        }
    }

    private fun loadListsSilent() = viewModelScope.launch {
        getAllShoppingListsUseCase().onSuccess { lists ->
            updateState { updateLists(lists) }
        }
    }

    fun onEvent(event: ShoppingUiEvent) {
        when (event) {
            is ShoppingUiEvent.LoadLists -> loadLists()
            is ShoppingUiEvent.CreateList -> createList(event.name)
            is ShoppingUiEvent.DeleteList -> deleteList(event.id)
            is ShoppingUiEvent.AddItem -> addItem(event.listId, event.name, event.count)
            is ShoppingUiEvent.UpdateItem -> updateItem(
                event.listId,
                event.itemId,
                event.name,
                event.count
            )

            is ShoppingUiEvent.ToggleItemExpand -> toggleExpand(event.listId)
            is ShoppingUiEvent.RemoveItem -> removeItem(event.listId, event.itemId)
            is ShoppingUiEvent.MoveItem -> moveItem(event.id, event.toId)
            is ShoppingUiEvent.CrossItOff -> crossItem(event.id)
            is ShoppingUiEvent.ShowDialog -> updateState { copy(activeDialog = event.state) }
            is ShoppingUiEvent.DismissError -> loadLists()
            is ShoppingUiEvent.ShowSnackbar -> updateState { copy(snackbarMessage = event.message) }
            is ShoppingUiEvent.DismissSnackbar -> updateState { copy(snackbarMessage = null) }
            is ShoppingUiEvent.DragStart -> updateState {
                copy(
                    draggedItemId = event.itemId,
                    dragOffset = 0f
                )
            }

            is ShoppingUiEvent.Drag -> handleDrag(event.delta)
            is ShoppingUiEvent.DragEnd -> updateState {
                copy(
                    draggedItemId = null,
                    dragOffset = 0f
                )
            }
        }
    }

    private fun handleDrag(delta: Float) {
        val current = uiState.value
        val itemId = current.draggedItemId ?: return
        val newOffset = current.dragOffset + delta
        val threshold = 100f

        updateState { copy(dragOffset = newOffset) }

        if (kotlin.math.abs(newOffset) > threshold) {
            val list = current.shoppingLists.findListByItemId(itemId) ?: return
            val currentIndex = list.items.indexOfFirst { it.id == itemId }

            if (newOffset > threshold && currentIndex < list.items.size - 1) {
                onEvent(ShoppingUiEvent.MoveItem(itemId, list.items[currentIndex + 1].id))
                updateState { copy(dragOffset = dragOffset - threshold) }
            } else if (newOffset < -threshold && currentIndex > 0) {
                onEvent(ShoppingUiEvent.MoveItem(itemId, list.items[currentIndex - 1].id))
                updateState { copy(dragOffset = dragOffset + threshold) }
            }
        }
    }

    private fun loadLists() = viewModelScope.launch {
        updateState { copy(contentState = ShoppingContentState.Loading) }
        getAllShoppingListsUseCase()
            .onSuccess { lists -> updateState { updateLists(lists) } }
            .onFailure { error ->
                updateState {
                    copy(
                        contentState = ShoppingContentState.Error(
                            error.message ?: "Unknown error"
                        )
                    )
                }
            }
    }

    private fun createList(name: String) = performAction {
        createShoppingListUseCase(name).onSuccess {
            updateState { copy(activeDialog = null) }
            loadLists()
        }
    }

    private fun deleteList(id: Int) = performOptimisticAction(
        update = { modifyLists { lists -> lists.filter { it.id != id } } },
        action = { removeShoppingListUseCase(id) }
    )

    private fun addItem(listId: Int, name: String, count: Int) = performAction {
        addItemToListUseCase(listId, name, count).onSuccess {
            updateState { copy(activeDialog = null) }
            loadLists()
        }
    }

    private fun updateItem(listId: Int, itemId: Int, name: String, count: Int) = performAction {
        updateItemInListUseCase(listId, itemId, name, count).onSuccess {
            updateState { copy(activeDialog = null) }
            loadLists()
        }
    }

    private fun removeItem(listId: Int, itemId: Int) = performOptimisticAction(
        update = {
            updateItemInLists(listId) { list ->
                list.copy(items = list.items.filter { it.id != itemId })
            }
        },
        action = { removeItemFromListUseCase(listId, itemId) }
    )

    private fun moveItem(id: Int, toId: Int) = performOptimisticAction(
        update = {
            val listId =
                shoppingLists.findListByItemId(id)?.id ?: return@performOptimisticAction this
            updateItemInLists(listId) { currentList ->
                val fromIndex = currentList.items.indexOfFirst { it.id == id }
                val toIndex = currentList.items.indexOfFirst { it.id == toId }
                if (fromIndex != -1 && toIndex != -1) {
                    val items = currentList.items.toMutableList()
                    items.add(toIndex, items.removeAt(fromIndex))
                    currentList.copy(items = items)
                } else currentList
            }
        },
        action = { moveItemUseCase(id, toId) }
    )

    private fun crossItem(id: Int) = performOptimisticAction(
        update = {
            val listId =
                shoppingLists.findListByItemId(id)?.id ?: return@performOptimisticAction this
            updateItemInLists(listId) { currentList ->
                currentList.copy(items = currentList.items.map {
                    if (it.id == id) it.copy(isCrossed = !it.isCrossed) else it
                })
            }
        },
        action = { crossItOffUseCase(id) },
        onAfterError = { loadLists() }
    )

    private fun toggleExpand(listId: Int) = updateState {
        copy(expandedListIds = if (expandedListIds.contains(listId)) expandedListIds - listId else expandedListIds + listId)
    }

    private fun updateState(update: ShoppingUiState.() -> ShoppingUiState) {
        _uiState.update { it.update() }
    }

    private fun performAction(action: suspend () -> Result<*>) =
        performAction(_uiState, { copy(snackbarMessage = it) }, action)

    private fun performOptimisticAction(
        update: ShoppingUiState.() -> ShoppingUiState,
        action: suspend () -> Result<*>,
        onAfterError: (() -> Unit)? = null,
    ) = performOptimisticAction(
        _uiState,
        update,
        { err, prev -> prev.copy(snackbarMessage = err) },
        action,
        onAfterError
    )
}
