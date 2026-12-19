package com.anatero.kmp.settings

import com.russhwolf.settings.PreferencesSettings
import java.util.prefs.Preferences

/** A desktop [Store] on `java.util.prefs`, in the user's [node], such as `com/example`. */
public fun PrefsStore(node: String, keyPrefix: String = ""): Store =
    SettingsStore(PreferencesSettings(Preferences.userRoot().node(node)), keyPrefix)
