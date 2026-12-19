package com.anatero.kmp.settings

import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * One typed value in a [Store], with its default. A store per concern holds one entry per value:
 *
 * ```
 * class ThemeModeStore(store: Store) {
 *     private val entry = store.entry("theme", ThemeMode.SYSTEM, { name -> ThemeMode.entries.find { it.name == name } }, { it.name })
 *     val mode: StateFlow<ThemeMode> = entry.value
 *     fun set(mode: ThemeMode) = entry.set(mode)
 * }
 * ```
 */
public class StoreEntry<T> internal constructor(
    private val store: Store,
    private val key: String,
    private val default: T,
    private val decode: (String) -> T?,
    private val encode: (T) -> String,
) {

    /** The current value, or the default when nothing is stored or the stored text can't be decoded. */
    public val value: StateFlow<T> = MappedStateFlow(store.observe(key)) { text -> text?.let(decode) ?: default }

    /** Stores [value]. */
    public fun set(value: T) {
        store.set(key, encode(value))
    }

    /** Removes the stored value, so [value] goes back to the default. */
    public fun reset() {
        store.set(key, null)
    }
}

/** A typed [StoreEntry] under [key]: [decode] reads the stored text, returning null when it can't, and [encode] writes it. */
public fun <T> Store.entry(key: String, default: T, decode: (String) -> T?, encode: (T) -> String): StoreEntry<T> =
    StoreEntry(this, key, default, decode, encode)

/** A string [StoreEntry] under [key]. */
public fun Store.entry(key: String, default: String): StoreEntry<String> = entry(key, default, { it }, { it })

/** A boolean [StoreEntry] under [key], such as a "seen" flag. */
public fun Store.entry(key: String, default: Boolean): StoreEntry<Boolean> =
    entry(key, default, { it.toBooleanStrictOrNull() }, { it.toString() })

@OptIn(ExperimentalForInheritanceCoroutinesApi::class)
private class MappedStateFlow<A, B>(
    private val source: StateFlow<A>,
    private val transform: (A) -> B,
) : StateFlow<B> {
    override val value: B get() = transform(source.value)
    override val replayCache: List<B> get() = listOf(value)
    override suspend fun collect(collector: FlowCollector<B>): Nothing {
        source.map(transform).distinctUntilChanged().collect(collector)
        awaitCancellation()
    }
}
