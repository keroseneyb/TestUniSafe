package com.kerosene.testunisafe.feature.shopping.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.kerosene.testunisafe.designsystem.ui.AppDimens
import com.kerosene.testunisafe.designsystem.ui.AppErrorBlock
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList
import com.kerosene.testunisafe.feature.shopping.presentation.components.AddItemDialog
import com.kerosene.testunisafe.feature.shopping.presentation.components.CreateListDialog
import com.kerosene.testunisafe.feature.shopping.presentation.components.EditItemDialog
import com.kerosene.testunisafe.feature.shopping.presentation.components.ShoppingItemRow
import com.kerosene.testunisafe.feature.shopping.presentation.components.ShoppingListCard
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.shoppingCodeCopied
import testunisafe.composeapp.generated.resources.shoppingCodePrefix
import testunisafe.composeapp.generated.resources.shoppingCreateListFab
import testunisafe.composeapp.generated.resources.shoppingTitle

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    viewModel: ShoppingViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val onEvent = viewModel::onEvent
    val snackbarHostState = remember { SnackbarHostState() }
    val codeCopiedMessage = stringResource(Res.string.shoppingCodeCopied)

    SnackbarHandler(
        message = uiState.snackbarMessage,
        snackbarHostState = snackbarHostState,
        onDismiss = { onEvent(ShoppingUiEvent.DismissSnackbar) }
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.shoppingTitle)) },
                actions = {
                    RegistrationCodeAction(
                        code = uiState.registrationCode,
                        onCopy = { code ->
                            onEvent(ShoppingUiEvent.ShowSnackbar(codeCopiedMessage))
                        }
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEvent(ShoppingUiEvent.ShowDialog(ShoppingDialogState.CreateList)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                text = { Text(stringResource(Res.string.shoppingCreateListFab)) },
                icon = {}
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = uiState.contentState) {
                is ShoppingContentState.Loading -> {
                    LoadingContent()
                }

                is ShoppingContentState.Error -> {
                    ErrorContent(
                        message = state.message,
                        onRetry = { onEvent(ShoppingUiEvent.LoadLists) }
                    )
                }

                is ShoppingContentState.Empty -> {
                    ShoppingListsContent(
                        lists = emptyList(),
                        expandedListIds = uiState.expandedListIds,
                        draggedItemId = uiState.draggedItemId,
                        dragOffset = uiState.dragOffset,
                        onEvent = onEvent
                    )
                }

                is ShoppingContentState.Success -> {
                    ShoppingListsContent(
                        lists = state.lists,
                        expandedListIds = uiState.expandedListIds,
                        draggedItemId = uiState.draggedItemId,
                        dragOffset = uiState.dragOffset,
                        onEvent = onEvent
                    )
                }
            }
        }
    }

    ShoppingDialogs(
        activeDialog = uiState.activeDialog,
        onEvent = onEvent
    )
}

@Composable
private fun SnackbarHandler(
    message: String?,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit,
) {
    if (message == null) return

    LaunchedEffect(message) {
        snackbarHostState.showSnackbar(message)
        onDismiss()
    }
}

@Composable
private fun RegistrationCodeAction(
    code: String?,
    onCopy: (String) -> Unit,
) {
    if (code == null) return

    val clipboardManager = LocalClipboardManager.current

    Surface(
        onClick = {
            clipboardManager.setText(AnnotatedString(code))
            onCopy(code)
        },
        shape = RoundedCornerShape(AppDimens.medium),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.padding(end = AppDimens.small)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppDimens.small, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.shoppingCodePrefix),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = code,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AppErrorBlock(
            message = message,
            onRetry = onRetry
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShoppingListsContent(
    lists: List<ShoppingList>,
    expandedListIds: Set<Int>,
    draggedItemId: Int?,
    dragOffset: Float,
    onEvent: (ShoppingUiEvent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(lists, key = { it.id }) { shoppingList ->
            ShoppingListCard(
                shoppingList = shoppingList,
                isExpanded = expandedListIds.contains(shoppingList.id),
                onToggleExpand = { onEvent(ShoppingUiEvent.ToggleItemExpand(shoppingList.id)) },
                onDelete = { onEvent(ShoppingUiEvent.DeleteList(shoppingList.id)) },
                onAddItem = {
                    onEvent(
                        ShoppingUiEvent.ShowDialog(
                            ShoppingDialogState.AddItem(
                                shoppingList.id
                            )
                        )
                    )
                },
                modifier = Modifier.padding(bottom = AppDimens.extraSmall)
            ) {
                ShoppingItemsList(
                    shoppingList = shoppingList,
                    draggedItemId = draggedItemId,
                    dragOffset = dragOffset,
                    onEvent = onEvent
                )
            }
        }
    }
}

@Composable
private fun ShoppingItemsList(
    shoppingList: ShoppingList,
    draggedItemId: Int?,
    dragOffset: Float,
    onEvent: (ShoppingUiEvent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        shoppingList.items.forEachIndexed { index, item ->
            key(item.id) {
                DraggableShoppingItem(
                    item = item,
                    listId = shoppingList.id,
                    isDragging = draggedItemId == item.id,
                    dragOffset = dragOffset,
                    onEvent = onEvent
                )
            }
        }
    }
}

@Composable
private fun DraggableShoppingItem(
    item: com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem,
    listId: Int,
    isDragging: Boolean,
    dragOffset: Float,
    onEvent: (ShoppingUiEvent) -> Unit,
) {
    ShoppingItemRow(
        item = item,
        onCrossOff = { onEvent(ShoppingUiEvent.CrossItOff(item.id)) },
        onDelete = { onEvent(ShoppingUiEvent.RemoveItem(listId, item.id)) },
        onEdit = {
            onEvent(
                ShoppingUiEvent.ShowDialog(
                    ShoppingDialogState.EditItem(
                        listId,
                        item
                    )
                )
            )
        },
        isDragging = isDragging,
        dragOffset = if (isDragging) dragOffset else 0f,
        modifier = Modifier
            .zIndex(if (isDragging) 1f else 0f)
            .pointerInput(item.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onEvent(ShoppingUiEvent.DragStart(item.id)) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onEvent(ShoppingUiEvent.Drag(dragAmount.y))
                    },
                    onDragEnd = { onEvent(ShoppingUiEvent.DragEnd) },
                    onDragCancel = { onEvent(ShoppingUiEvent.DragEnd) }
                )
            }
    )
}

@Composable
private fun ShoppingDialogs(
    activeDialog: ShoppingDialogState?,
    onEvent: (ShoppingUiEvent) -> Unit,
) {
    when (activeDialog) {
        is ShoppingDialogState.CreateList -> {
            CreateListDialog(
                onDismiss = { onEvent(ShoppingUiEvent.ShowDialog(null)) },
                onConfirm = { name -> onEvent(ShoppingUiEvent.CreateList(name)) }
            )
        }

        is ShoppingDialogState.AddItem -> {
            AddItemDialog(
                onDismiss = { onEvent(ShoppingUiEvent.ShowDialog(null)) },
                onConfirm = { name, count ->
                    onEvent(ShoppingUiEvent.AddItem(activeDialog.listId, name, count))
                }
            )
        }

        is ShoppingDialogState.EditItem -> {
            EditItemDialog(
                item = activeDialog.item,
                onDismiss = { onEvent(ShoppingUiEvent.ShowDialog(null)) },
                onConfirm = { name, count ->
                    onEvent(
                        ShoppingUiEvent.UpdateItem(
                            activeDialog.listId,
                            activeDialog.item.id,
                            name,
                            count
                        )
                    )
                }
            )
        }

        null -> Unit
    }
}
