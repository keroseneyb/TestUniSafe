package com.kerosene.testunisafe.designsystem.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppSpacer(height: Dp = 0.dp, width: Dp = 0.dp) {
    Spacer(modifier = Modifier.height(height).width(width))
}

@Composable
fun AppVerticalSpacer(height: Dp = AppDimens.medium) {
    AppSpacer(height = height)
}

@Composable
fun AppHorizontalSpacer(width: Dp = AppDimens.medium) {
    AppSpacer(width = width)
}
