package com.kerosene.testunisafe.feature.shopping.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.shoppingAddItemTitle
import testunisafe.composeapp.generated.resources.shoppingBtnAdd
import testunisafe.composeapp.generated.resources.shoppingBtnCancel
import testunisafe.composeapp.generated.resources.shoppingBtnCreate
import testunisafe.composeapp.generated.resources.shoppingBtnSave
import testunisafe.composeapp.generated.resources.shoppingCreateListLabel
import testunisafe.composeapp.generated.resources.shoppingCreateListTitle
import testunisafe.composeapp.generated.resources.shoppingEditItemTitle
import testunisafe.composeapp.generated.resources.shoppingItemCountLabel
import testunisafe.composeapp.generated.resources.shoppingItemNameLabel

@Composable
fun CreateListDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.shoppingCreateListTitle)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.shoppingCreateListLabel)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name) },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(Res.string.shoppingBtnCreate))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.shoppingBtnCancel))
            }
        }
    )
}

@Composable
fun AddItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.shoppingAddItemTitle)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.shoppingItemNameLabel)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = count,
                    onValueChange = { if (it.all { char -> char.isDigit() }) count = it },
                    label = { Text(stringResource(Res.string.shoppingItemCountLabel)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, count.toIntOrNull() ?: 1)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(Res.string.shoppingBtnAdd))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.shoppingBtnCancel))
            }
        }
    )
}

@Composable
fun EditItemDialog(
    item: ShoppingItem,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit,
) {
    var name by remember { mutableStateOf(item.name) }
    var count by remember { mutableStateOf(item.count.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.shoppingEditItemTitle)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.shoppingItemNameLabel)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = count,
                    onValueChange = { if (it.all { char -> char.isDigit() }) count = it },
                    label = { Text(stringResource(Res.string.shoppingItemCountLabel)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, count.toIntOrNull() ?: 1)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(Res.string.shoppingBtnSave))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.shoppingBtnCancel))
            }
        }
    )
}
