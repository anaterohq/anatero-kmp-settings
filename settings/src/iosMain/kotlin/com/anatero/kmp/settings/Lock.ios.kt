package com.anatero.kmp.settings

import platform.Foundation.NSRecursiveLock

internal actual fun Lock(): Lock = object : Lock {
    private val lock = NSRecursiveLock()

    override fun <T> withLock(block: () -> T): T {
        lock.lock()
        try {
            return block()
        } finally {
            lock.unlock()
        }
    }
}
