package com.kerosene.testunisafe.designsystem.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.authBtnRetry
import testunisafe.composeapp.generated.resources.authErrorPrefix

@Composable
fun AppErrorBlock(
    message: String,
    onRetry: () -> Unit,
    retryButtonText: String = stringResource(Res.string.authBtnRetry)
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AppText(
            resource = Res.string.authErrorPrefix,
            color = Color.Red,
            style = MaterialTheme.typography.bodyMedium,
            formatArgs = listOf(message)
        )
        AppVerticalSpacer(AppDimens.small)
        Button(onClick = onRetry) {
            Text(retryButtonText)
        }
    }
}
