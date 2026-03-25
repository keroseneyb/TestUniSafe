package com.kerosene.testunisafe.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

object Constants {
    const val UNKNOWN_ERROR = "Unknown error"
    const val AUTH_KEY_NOT_FOUND = "Auth key not found"
    const val FAILED_GET_LISTS = "Failed to get shopping lists"
    const val FAILED_CREATE_LIST = "Failed to create shopping list"
    const val KEY_ERROR = "Key error"
    const val REGISTRATION_FAILED = "Registration failed"
}

suspend fun <T> safeApiCall(block: suspend CoroutineScope.() -> T): Result<T> =
    withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


fun Throwable.toErrorMessage(): String = message ?: Constants.UNKNOWN_ERROR

suspend inline fun <T> handleApiCall(
    crossinline apiCall: suspend () -> T,
    crossinline onLoading: () -> Unit = {},
    crossinline onSuccess: (T) -> Unit,
    crossinline onError: (String) -> Unit,
) {
    onLoading()
    runCatching {
        apiCall()
    }.fold(
        onSuccess = { onSuccess(it) },
        onFailure = { e ->
            if (e is CancellationException) throw e
            onError(e.toErrorMessage())
        }
    )
}