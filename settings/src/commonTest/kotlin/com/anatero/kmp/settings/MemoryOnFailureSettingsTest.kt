package com.anatero.kmp.settings

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MemoryOnFailureSettingsTest {

    private class FullStorage(private val delegate: Settings = MapSettings()) : Settings by delegate {
        var full = false

        override fun putString(key: String, value: String) {
            if (full) throw IllegalStateException("QuotaExceededError")
            delegate.putString(key, value)
        }
    }

    @Test
    fun writesGoToStorage() {
        val storage = FullStorage()
        val store = SettingsStore(MemoryOnFailureSettings(storage))
        store.set("token", "abc")
        assertEquals("abc", storage.getStringOrNull("token"))
    }

    @Test
    fun aFailedWriteKeepsTheValueInMemory() {
        val storage = FullStorage()
        val store = SettingsStore(MemoryOnFailureSettings(storage))
        val token = store.observe("token")
        store.set("token", "abc")
        storage.full = true
        store.set("token", "def")
        assertEquals("def", store.get("token"))
        assertEquals("def", token.value)
        assertEquals("abc", storage.getStringOrNull("token"))
    }

    @Test
    fun aLaterWriteThatWorksReplacesTheMemory() {
        val storage = FullStorage()
        val store = SettingsStore(MemoryOnFailureSettings(storage))
        storage.full = true
        store.set("token", "abc")
        storage.full = false
        store.set("token", "def")
        assertEquals("def", store.get("token"))
        assertEquals("def", storage.getStringOrNull("token"))
    }

    @Test
    fun removeClearsMemoryAndStorage() {
        val storage = FullStorage()
        val store = SettingsStore(MemoryOnFailureSettings(storage))
        store.set("token", "abc")
        storage.full = true
        store.set("token", "def")
        store.set("token", null)
        assertNull(store.get("token"))
        assertNull(storage.getStringOrNull("token"))
    }
}
