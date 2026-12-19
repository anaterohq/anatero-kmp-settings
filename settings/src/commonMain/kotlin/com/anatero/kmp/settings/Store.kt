package com.anatero.kmp.settings

import kotlinx.coroutines.flow.StateFlow

/**
 * A small key-value store of strings, one per concern: the session, the theme, a "seen" flag.
 * Read a value once with [get], or follow it with [observe].
 */
public interface Store {

    /** The value stored under [key], or null when there is none. */
    public fun get(key: String): String?

    /** Stores [value] under [key]. A null [value] removes the key. */
    public fun set(key: String, value: String?)

    /** The value under [key], updated each time this store sets it. */
    public fun observe(key: String): StateFlow<String?>
}
