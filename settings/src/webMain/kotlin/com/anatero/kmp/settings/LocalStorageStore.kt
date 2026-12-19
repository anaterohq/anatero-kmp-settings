package com.anatero.kmp.settings

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings

/**
 * A web [Store] on the browser's localStorage. When the browser blocks storage, or a write fails because
 * storage is full, it keeps values in memory.
 */
public fun LocalStorageStore(keyPrefix: String = ""): Store = SettingsStore(localStorageOrMemory(), keyPrefix)

private fun localStorageOrMemory(): Settings =
    try {
        MemoryOnFailureSettings(StorageSettings())
    } catch (_: Throwable) {
        MemorySettings()
    }
