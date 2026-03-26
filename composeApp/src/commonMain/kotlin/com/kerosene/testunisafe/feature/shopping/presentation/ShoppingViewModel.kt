package com.kerosene.testunisafe.feature.shopping.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList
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
import kotlinx.coroutines.Job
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

    private var pollingJob: Job? = null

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
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(2000)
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
            is ShoppingUiEvent.MoveItemUp -> moveItemInList(event.listId, event.itemId, isUp = true)
            is ShoppingUiEvent.MoveItemDown -> moveItemInList(
                event.listId,
                event.itemId,
                isUp = false
            )

            is ShoppingUiEvent.CrossItOff -> crossItem(event.id)
            is ShoppingUiEvent.ShowDialog -> updateState { copy(activeDialog = event.state) }
            is ShoppingUiEvent.DismissError -> loadLists()
            is ShoppingUiEvent.ShowSnackbar -> updateState { copy(snackbarMessage = event.message) }
            is ShoppingUiEvent.DismissSnackbar -> updateState { copy(snackbarMessage = null) }
        }
    }

    private fun moveItemInList(listId: Int, itemId: Int, isUp: Boolean) {
        val list = uiState.value.shoppingLists.find { it.id == listId } ?: return
        val items = list.items.toMutableList()
        val index = items.indexOfFirst { it.id == itemId }
        val targetIndex = if (isUp) index - 1 else index + 1

        if (targetIndex in items.indices) {
            val targetId = items[targetIndex].id

            items.add(targetIndex, items.removeAt(index))
            updateState { updateItemInLists(listId) { it.copy(items = items) } }

            viewModelScope.launch {
                pollingJob?.cancel()
                moveItemUseCase(itemId, targetId).onFailure { loadLists() }
                delay(1000)
                startPolling()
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
                            error.message ?: UNKNOWN_ERROR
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
        update = {
            val newLists = shoppingLists.filter { it.id != id }
            updateLists(newLists)
        },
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

    private fun crossItem(id: Int) {
        val list = uiState.value.shoppingLists.find { l -> l.items.any { it.id == id } } ?: return
        val item = list.items.find { it.id == id } ?: return

        if (item.isCrossed) return

        performOptimisticAction(
            update = {
                updateItemInLists(list.id) { currentList ->
                    currentList.copy(items = currentList.items.map {
                        if (it.id == id) it.copy(isCrossed = true) else it
                    })
                }
            },
            action = {
                pollingJob?.cancel()
                val result = crossItOffUseCase(id)
                delay(1000)
                startPolling()
                result
            },
            onAfterError = { loadLists() }
        )
    }

    private fun toggleExpand(listId: Int) = updateState {
        copy(expandedListIds = if (expandedListIds.contains(listId)) expandedListIds - listId else expandedListIds + listId)
    }

    private fun updateState(update: ShoppingUiState.() -> ShoppingUiState) {
        _uiState.update { it.update() }
    }

    private fun ShoppingUiState.updateLists(newLists: List<ShoppingList>): ShoppingUiState {
        val newState =
            if (newLists.isEmpty()) ShoppingContentState.Empty else ShoppingContentState.Success(
                newLists
            )
        return copy(contentState = newState)
    }

    private fun ShoppingUiState.updateItemInLists(
        listId: Int,
        transform: (ShoppingList) -> ShoppingList,
    ): ShoppingUiState {
        val currentLists = shoppingLists
        val newLists = currentLists.map { if (it.id == listId) transform(it) else it }
        return updateLists(newLists)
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

    companion object {
        private const val UNKNOWN_ERROR = "Unknown error"
    }
}
