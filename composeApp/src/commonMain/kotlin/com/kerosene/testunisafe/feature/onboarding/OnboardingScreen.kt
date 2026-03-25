package com.kerosene.testunisafe.feature.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.kerosene.testunisafe.designsystem.ui.AppDimens
import org.jetbrains.compose.resources.stringResource
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.buttonLogin

@Composable
fun OnboardingScreen(
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(bottom = AppDimens.medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingImage(modifier = Modifier.weight(1f))
        LoginCLick(onLoginClick = onLoginClick)
    }
}

@Composable
fun OnboardingImage(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = "https://i.pinimg.com/736x/41/35/9c/41359cf019768d716afb4df8a8781106.jpg",
            contentDescription = null,
            modifier = Modifier.padding(AppDimens.large),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
fun LoginCLick(onLoginClick: () -> Unit) {
    Button(
        onClick = onLoginClick,
        shape = RoundedCornerShape(AppDimens.extraLarge),
        modifier = Modifier
            .padding(AppDimens.medium)
            .fillMaxWidth()
    ) {
        Text(text = stringResource(Res.string.buttonLogin))
    }
}

@Composable
@Preview
fun OnboardingPreview() {
    OnboardingScreen(onLoginClick = {})
}
