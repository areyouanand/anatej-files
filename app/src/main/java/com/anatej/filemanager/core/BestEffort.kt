package com.anatej.filemanager.core

import java.util.concurrent.CancellationException

/** For optional side effects with an existing fallback, such as closing a stale connection. */
internal inline fun bestEffort(action: () -> Unit) {
    try {
        action()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        // The caller can continue without this side effect.
    }
}
