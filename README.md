# anatero-kmp-settings

[![Maven Central](https://img.shields.io/maven-central/v/com.anatero.kmp/settings?label=Maven%20Central)](https://central.sonatype.com/artifact/com.anatero.kmp/settings)
[![CI](https://github.com/anaterohq/anatero-kmp-settings/actions/workflows/ci.yml/badge.svg)](https://github.com/anaterohq/anatero-kmp-settings/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/anaterohq/anatero-gradle-plugins/main/gradle/libs.versions.toml&query=%24.versions.kotlin&label=Kotlin&logo=kotlin&color=7F52FF)](https://kotlinlang.org)
[![Platforms](https://img.shields.io/badge/platforms-android%2024%2B%20%7C%20iOS%20%7C%20JVM%20%7C%20wasm%20%7C%20js-lightgrey)](#install)
[![API reference](https://javadoc.io/badge2/com.anatero.kmp/settings/API%20reference.svg)](https://javadoc.io/doc/com.anatero.kmp/settings)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

Small key-value stores per concern, exposed as `StateFlow`s, on Android, iOS, desktop and web.

Artifact: `com.anatero.kmp:settings`. Package: `com.anatero.kmp.settings`.

## Why it exists

Every app keeps a few small values: a server address, a token, the theme, the language, a "seen" flag. Each platform stores them differently (SharedPreferences, NSUserDefaults, `java.util.prefs`, localStorage), and screens want them as flows so they update live. Without a shared library, each project, and each agent, writes its own `expect`/`actual` per platform, its own key handling and its own flow wrapper, then tests it on five targets.

This library is that code once.

Don't put secrets you must protect here: these are plain settings. Domain data belongs in the database.

## Install

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.anatero.kmp:settings:1.0.0")
}
```

Targets: `android · iosArm64 · iosSimulatorArm64 · jvm · wasmJs · js`. It brings `com.russhwolf:multiplatform-settings` and `kotlinx-coroutines-core` with it.

## Use

Each platform makes its `Store` once, at startup, and passes it to the rest of the app, by hand or through whatever DI framework the app uses (the library depends on none):

```kotlin
SharedPrefsStore(context, name = "example")   // Android
UserDefaultsStore()                            // iOS
PrefsStore(node = "com/example")               // desktop
LocalStorageStore(keyPrefix = "example.")      // web
MemoryStore()                                  // previews and tests
```

Any other multiplatform-settings `Settings` works too: `SettingsStore(settings, keyPrefix = "example.")`.

Then one small store per concern, each exposing a `StateFlow`:

```kotlin
enum class ThemeMode { SYSTEM, LIGHT, DARK }

class ThemeModeStore(store: Store) {
    private val entry = store.entry("theme", ThemeMode.SYSTEM, { name -> ThemeMode.entries.find { it.name == name } }, { it.name })
    val mode: StateFlow<ThemeMode> = entry.value
    fun set(mode: ThemeMode) = entry.set(mode)
}
```

`entry(key, default)` also exists for strings and booleans. For raw strings, `store.get(key)`, `store.set(key, value)` (null removes the key) and `store.observe(key)` are there.

In tests, use `SettingsStore(MapSettings())` from `com.russhwolf:multiplatform-settings-test`, which runs on every target.

## Contribute

```bash
./gradlew check
```

See [CONTRIBUTING.md](CONTRIBUTING.md).
