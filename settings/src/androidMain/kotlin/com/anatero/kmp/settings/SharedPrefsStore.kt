package com.anatero.kmp.settings

import android.content.Context
import com.russhwolf.settings.SharedPreferencesSettings

/** A [Store] on Android's SharedPreferences file [name], private to the app. */
public fun SharedPrefsStore(context: Context, name: String, keyPrefix: String = ""): Store =
    SettingsStore(SharedPreferencesSettings(context.getSharedPreferences(name, Context.MODE_PRIVATE)), keyPrefix)
