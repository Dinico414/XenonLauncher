package com.xenonware.launcher.weather

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * A nudge from an external app (Overcast) that fresh weather is available.
 *
 * Broadcasts and content observers don't know about the ViewModel, so they pulse this and the
 * weather loop picks it up on its next suspension point.
 */
object WeatherRefreshSignal {
    private val _requests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val requests: SharedFlow<Unit> = _requests.asSharedFlow()

    fun requestRefresh() {
        _requests.tryEmit(Unit)
    }
}
