package com.anatero.kmp.settings

internal interface Lock {
    fun <T> withLock(block: () -> T): T
}

internal expect fun Lock(): Lock
