package com.kerosene.testunisafe.feature.shopping.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList
import com.kerosene.testunisafe.designsystem.ui.AppText
import com.kerosene.testunisafe.designsystem.ui.AppDimens
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListCard(
    shoppingList: ShoppingList,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit,
    onAddItem: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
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
            .padding(horizontal = AppDimens.small, vertical = AppDimens.extraSmall),
        backgroundContent = {
            val isSwipingToEndToStart = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val progress = if (isSwipingToEndToStart) dismissState.progress else 0f
            
            val backgroundColor = lerp(
                Color.Transparent,
                MaterialTheme.colorScheme.errorContainer,
                progress
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CardDefaults.shape)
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
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = !isExpanded
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = AppDimens.extraSmall
            )
        ) {
            Column(modifier = Modifier.padding(AppDimens.small)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onToggleExpand() }
                        .padding(AppDimens.small),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AppText(
                        text = shoppingList.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onAddItem) {
                        Text(
                            text = stringResource(Res.string.shoppingAddAction),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.animateContentSize()) {
                        Spacer(modifier = Modifier.height(AppDimens.extraSmall))
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = AppDimens.small),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        content()
                    }
                }
            }
        }
    }
}
