package com.kerosene.testunisafe

import androidx.compose.ui.window.ComposeUIViewController
import com.kerosene.testunisafe.di.initKoin
import com.kerosene.testunisafe.main.App

fun MainViewController() = ComposeUIViewController { App() }

fun doInitKoin() {
    initKoin()
}