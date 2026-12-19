package com.anatero.kmp.settings

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class StoreEntryTest {

    private enum class ThemeMode { SYSTEM, LIGHT, DARK }

    private class ThemeModeStore(store: Store) {
        private val entry = store.entry("theme", ThemeMode.SYSTEM, { name -> ThemeMode.entries.find { it.name == name } }, { it.name })
        val mode = entry.value
        fun set(mode: ThemeMode) = entry.set(mode)
        fun reset() = entry.reset()
    }

    @Test
    fun startsFromTheDefault() {
        assertEquals(ThemeMode.SYSTEM, ThemeModeStore(SettingsStore(MapSettings())).mode.value)
    }

    @Test
    fun startsFromTheStoredValue() {
        assertEquals(ThemeMode.DARK, ThemeModeStore(SettingsStore(MapSettings("theme" to "DARK"))).mode.value)
    }

    @Test
    fun setUpdatesTheFlowAndTheSettings() = runTest {
        val settings = MapSettings()
        val theme = ThemeModeStore(SettingsStore(settings))
        theme.set(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, theme.mode.value)
        assertEquals(ThemeMode.DARK, theme.mode.first())
        assertEquals("DARK", settings.getStringOrNull("theme"))
    }

    @Test
    fun unreadableTextFallsBackToTheDefault() {
        val settings = MapSettings("theme" to "PURPLE")
        assertEquals(ThemeMode.SYSTEM, ThemeModeStore(SettingsStore(settings)).mode.value)
    }

    @Test
    fun unreadableTextSetLaterFallsBackToTheDefault() {
        val store = SettingsStore(MapSettings())
        val theme = ThemeModeStore(store)
        theme.set(ThemeMode.DARK)
        store.set("theme", "PURPLE")
        assertEquals(ThemeMode.SYSTEM, theme.mode.value)
        assertEquals("PURPLE", store.get("theme"))
    }

    @Test
    fun resetGoesBackToTheDefault() {
        val settings = MapSettings()
        val theme = ThemeModeStore(SettingsStore(settings))
        theme.set(ThemeMode.LIGHT)
        theme.reset()
        assertEquals(ThemeMode.SYSTEM, theme.mode.value)
        assertNull(settings.getStringOrNull("theme"))
    }

    @Test
    fun replayCacheHoldsTheCurrentValue() {
        val theme = ThemeModeStore(SettingsStore(MapSettings()))
        assertEquals(listOf(ThemeMode.SYSTEM), theme.mode.replayCache)
        theme.set(ThemeMode.LIGHT)
        assertEquals(listOf(ThemeMode.LIGHT), theme.mode.replayCache)
    }

    @Test
    fun collectorsSeeEachChange() = runTest {
        val theme = ThemeModeStore(SettingsStore(MapSettings()))
        val seen = mutableListOf<ThemeMode>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { theme.mode.toList(seen) }
        theme.set(ThemeMode.DARK)
        theme.set(ThemeMode.LIGHT)
        theme.reset()
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM), seen)
    }

    @Test
    fun collectorsSkipValuesThatDecodeTheSame() = runTest {
        val store = SettingsStore(MapSettings())
        val theme = ThemeModeStore(store)
        val seen = mutableListOf<ThemeMode>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { theme.mode.toList(seen) }
        store.set("theme", "PURPLE")
        theme.set(ThemeMode.SYSTEM)
        theme.set(ThemeMode.DARK)
        theme.set(ThemeMode.DARK)
        store.set("theme", "ORANGE")
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.SYSTEM), seen)
    }

    @Test
    fun severalCollectorsSeeTheSameChanges() = runTest {
        val theme = ThemeModeStore(SettingsStore(MapSettings()))
        val first = mutableListOf<ThemeMode>()
        val second = mutableListOf<ThemeMode>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { theme.mode.toList(first) }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { theme.mode.toList(second) }
        theme.set(ThemeMode.LIGHT)
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT), first)
        assertEquals(first, second)
    }

    @Test
    fun entriesOnTheSameKeyFollowEachOther() {
        val store = SettingsStore(MapSettings())
        val first = ThemeModeStore(store)
        val second = ThemeModeStore(store)
        first.set(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, second.mode.value)
        second.reset()
        assertEquals(ThemeMode.SYSTEM, first.mode.value)
    }

    @Test
    fun booleanEntry() {
        val settings = MapSettings()
        val seen = SettingsStore(settings).entry("onboarding.seen", false)
        assertFalse(seen.value.value)
        seen.set(true)
        assertTrue(seen.value.value)
        assertEquals("true", settings.getStringOrNull("onboarding.seen"))
    }

    @Test
    fun booleanEntryReadsOnlyStrictText() {
        val store = SettingsStore(MapSettings())
        val seen = store.entry("onboarding.seen", true)
        store.set("onboarding.seen", "false")
        assertFalse(seen.value.value)
        store.set("onboarding.seen", "FALSE")
        assertTrue(seen.value.value)
        store.set("onboarding.seen", "no")
        assertTrue(seen.value.value)
    }

    @Test
    fun stringEntry() {
        val store = SettingsStore(MapSettings())
        val server = store.entry("server", "https://example.test")
        assertEquals("https://example.test", server.value.value)
        store.set("server", "https://api.example.test")
        assertEquals("https://api.example.test", server.value.value)
        server.reset()
        assertEquals("https://example.test", server.value.value)
    }

    @Test
    fun stringEntryKeepsEmptyText() {
        val server = SettingsStore(MapSettings()).entry("server", "https://example.test")
        server.set("")
        assertEquals("", server.value.value)
    }
}
