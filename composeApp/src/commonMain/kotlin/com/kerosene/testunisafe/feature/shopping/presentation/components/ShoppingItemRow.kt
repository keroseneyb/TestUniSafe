package com.kerosene.testunisafe.feature.shopping.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextDecoration
import com.kerosene.testunisafe.designsystem.ui.AppDimens
import com.kerosene.testunisafe.designsystem.ui.AppText
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.shoppingDeleteAction
import testunisafe.composeapp.generated.resources.shoppingItemCountPrefix

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ShoppingItemRow(
    item: ShoppingItem,
    onCrossOff: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false,
    dragOffset: Float = 0f,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.7f }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.small, vertical = AppDimens.extraSmall)
            .graphicsLayer {
                translationY = dragOffset
                scaleX = if (isDragging) 1.05f else 1f
                scaleY = if (isDragging) 1.05f else 1f
                shadowElevation = if (isDragging) 8f else 0f
                alpha = if (isDragging) 0.9f else 1f
            },
        backgroundContent = {
            val isSwipingToEndToStart =
                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val progress = if (isSwipingToEndToStart) dismissState.progress else 0f

            val backgroundColor = lerp(
                Color.Transparent,
                MaterialTheme.colorScheme.errorContainer,
                progress
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(backgroundColor),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (progress > 0.01f) {
                    Text(
                        modifier = Modifier
                            .padding(end = AppDimens.medium)
                            .graphicsLayer {
                                alpha = progress
                                scaleX = 0.8f + (progress * 0.2f)
                                scaleY = 0.8f + (progress * 0.2f)
                                translationX = (1f - progress) * 100f
                            },
                        text = stringResource(Res.string.shoppingDeleteAction),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        enableDismissFromStartToEnd = false
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = AppDimens.extraSmall
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppDimens.small, horizontal = AppDimens.medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isCrossed,
                        onCheckedChange = { onCrossOff() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(modifier = Modifier.width(AppDimens.small))
                    Column {
                        AppText(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (item.isCrossed)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (item.isCrossed) TextDecoration.LineThrough else TextDecoration.None
                        )
                        AppText(
                            text = "${stringResource(Res.string.shoppingItemCountPrefix)} ${item.count}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }

                TextButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(horizontal = AppDimens.small)
                ) {
                    Text(
                        text = "Изм.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
