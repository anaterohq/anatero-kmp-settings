package com.anatero.kmp.settings

internal actual fun Lock(): Lock = object : Lock {
    override fun <T> withLock(block: () -> T): T = synchronized(this, block)
}
