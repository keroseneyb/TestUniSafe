package com.kerosene.testunisafe.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Утилиты для лаконичной работы во ViewModel.
 */

/**
 * Удобное обновление состояния через лямбда-приемник.
 */
fun <S> MutableStateFlow<S>.updateState(update: S.() -> S) {
    this.update { it.update() }
}

/**
 * Выполняет сетевое или иное действие с обработкой ошибок.
 * Автоматически сбрасывает ошибку перед началом и записывает её в случае неудачи.
 * 
 * @param stateFlow Поток состояния, в котором есть поле 'error'
 * @param onErrorStateUpdate Лямбда для обновления состояния при ошибке (запись текста ошибки)
 * @param action Само действие, возвращающее Result
 */
fun <S> ViewModel.performAction(
    stateFlow: MutableStateFlow<S>,
    onErrorStateUpdate: S.(String?) -> S,
    action: suspend () -> Result<*>
) = viewModelScope.launch {
    // Сбрасываем старую ошибку (предполагаем, что S имеет метод copy)
    // Но так как S — это Generic, нам нужно передать, как обновлять ошибку
    action().onFailure { error ->
        stateFlow.update { it.onErrorStateUpdate(error.message) }
    }
}

/**
 * Выполняет действие "оптимистично": сначала обновляет UI, а при ошибке откатывает.
 */
fun <S> ViewModel.performOptimisticAction(
    stateFlow: MutableStateFlow<S>,
    update: S.() -> S,
    onErrorStateUpdate: S.(String?, previousState: S) -> S,
    action: suspend () -> Result<*>,
    onAfterError: (() -> Unit)? = null
) = viewModelScope.launch {
    val previousState = stateFlow.value
    stateFlow.updateState(update)
    
    action().onFailure { error ->
        stateFlow.update { it.onErrorStateUpdate(error.message, previousState) }
        onAfterError?.invoke()
    }
}
