package com.sujay.fitness.data

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRequestManager @Inject constructor() {

    private val tag = "AI_REQUEST_MANAGER"
    private val mutex = Mutex()

    private val _isRateLimited = MutableStateFlow(false)
    val isRateLimited: StateFlow<Boolean> = _isRateLimited

    suspend fun <T> executeWithRetry(
        actionName: String,
        block: suspend () -> T?,
        isError: (T) -> Boolean
    ): T? {
        return mutex.withLock {
            var lastResult: T? = null
            val retryDelays = listOf(3000L, 6000L, 9000L)

            for (attempt in 0..retryDelays.size) {
                if (attempt > 0) {
                    val delayMs = retryDelays[attempt - 1]
                    Log.d(tag, "Retrying $actionName (attempt $attempt) in ${delayMs}ms...")
                    delay(delayMs)
                }

                try {
                    lastResult = block()
                    if (lastResult != null && !isError(lastResult)) {
                        _isRateLimited.value = false
                        return lastResult
                    }
                    
                    // If it's a known error plan, we might want to retry if it's due to 429
                    // The services throw specific exceptions or return error plans.
                    // If the service handled 429 by throwing, it will be caught below.
                } catch (e: Exception) {
                    Log.e(tag, "Error during $actionName: ${e.message}")
                    if (e.message?.contains("429") == true) {
                        _isRateLimited.value = true
                        if (attempt == retryDelays.size) break // No more retries
                        continue // Retry on 429
                    }
                }
            }
            return lastResult
        }
    }
}
