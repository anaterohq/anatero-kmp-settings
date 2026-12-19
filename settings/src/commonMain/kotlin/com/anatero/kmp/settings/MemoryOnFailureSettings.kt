package com.anatero.kmp.settings

import com.russhwolf.settings.Settings

internal class MemoryOnFailureSettings(private val storage: Settings) : Settings by storage {
    private val memory = MemorySettings()

    override fun putString(key: String, value: String) {
        try {
            storage.putString(key, value)
            memory.remove(key)
        } catch (_: Throwable) {
            memory.putString(key, value)
        }
    }

    override fun getStringOrNull(key: String): String? =
        if (memory.hasKey(key)) memory.getStringOrNull(key) else storage.getStringOrNull(key)

    override fun getString(key: String, defaultValue: String): String = getStringOrNull(key) ?: defaultValue

    override fun hasKey(key: String): Boolean = memory.hasKey(key) || storage.hasKey(key)

    override fun remove(key: String) {
        memory.remove(key)
        try {
            storage.remove(key)
        } catch (_: Throwable) {
        }
    }
}
