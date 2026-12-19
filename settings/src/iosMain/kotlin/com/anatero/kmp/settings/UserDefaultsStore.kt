package com.anatero.kmp.settings

import com.russhwolf.settings.NSUserDefaultsSettings
import platform.Foundation.NSUserDefaults

/** An iOS [Store] on the app's standard NSUserDefaults. */
public fun UserDefaultsStore(keyPrefix: String = ""): Store =
    SettingsStore(NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults), keyPrefix)
