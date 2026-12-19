package com.anatero.kmp.settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * A [Store] on any multiplatform-settings [Settings]. Each key is stored as [keyPrefix] followed by the key,
 * so several stores can share one [Settings]. [observe] sees the changes made through this store, not changes
 * made to [settings] directly. It is safe to use from several threads.
 */
public class SettingsStore(
    private val settings: Settings,
    private val keyPrefix: String = "",
) : Store {

    private val lock = Lock()
    private val flows = mutableMapOf<String, MutableStateFlow<String?>>()

    override fun get(key: String): String? = settings.getStringOrNull(keyPrefix + key)

    override fun set(key: String, value: String?) {
        lock.withLock {
            if (value == null) settings.remove(keyPrefix + key) else settings.putString(keyPrefix + key, value)
            flows[key]?.value = value
        }
    }

    override fun observe(key: String): StateFlow<String?> =
        lock.withLock { flows.getOrPut(key) { MutableStateFlow(get(key)) } }.asStateFlow()
}

/** A [Store] that keeps its values in memory only, for previews and for platforms without storage. */
public fun MemoryStore(): Store = SettingsStore(MemorySettings())
