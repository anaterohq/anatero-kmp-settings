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
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsStoreTest {

    @Test
    fun setThenGet() {
        val store = SettingsStore(MapSettings())
        store.set("server", "https://example.test")
        assertEquals("https://example.test", store.get("server"))
    }

    @Test
    fun getIsNullWhenNothingIsStored() {
        assertNull(SettingsStore(MapSettings()).get("server"))
    }

    @Test
    fun emptyTextIsAValue() {
        val store = SettingsStore(MapSettings())
        store.set("token", "")
        assertEquals("", store.get("token"))
        assertEquals("", store.observe("token").value)
    }

    @Test
    fun nullRemovesTheKey() {
        val settings = MapSettings()
        val store = SettingsStore(settings)
        store.set("token", "abc")
        store.set("token", null)
        assertNull(store.get("token"))
        assertEquals(emptySet(), settings.keys)
    }

    @Test
    fun removingAMissingKeyIsHarmless() {
        val store = SettingsStore(MapSettings())
        store.set("token", null)
        assertNull(store.get("token"))
        assertNull(store.observe("token").value)
    }

    @Test
    fun keyPrefixSeparatesStores() {
        val settings = MapSettings()
        SettingsStore(settings, "a.").set("theme", "DARK")
        SettingsStore(settings, "b.").set("theme", "LIGHT")
        assertEquals("DARK", settings.getStringOrNull("a.theme"))
        assertEquals("LIGHT", SettingsStore(settings, "b.").get("theme"))
        assertEquals(setOf("a.theme", "b.theme"), settings.keys)
    }

    @Test
    fun keyPrefixAppliesToObserve() {
        val settings = MapSettings("a.theme" to "DARK", "theme" to "LIGHT")
        assertEquals("DARK", SettingsStore(settings, "a.").observe("theme").value)
    }

    @Test
    fun observeStartsFromTheStoredValue() {
        val settings = MapSettings("token" to "abc")
        assertEquals("abc", SettingsStore(settings).observe("token").value)
    }

    @Test
    fun observeFollowsSet() = runTest {
        val store = SettingsStore(MapSettings())
        val token = store.observe("token")
        store.set("token", "abc")
        assertEquals("abc", token.value)
        assertEquals("abc", token.first())
        store.set("token", null)
        assertNull(token.value)
    }

    @Test
    fun observeSharesOneFlowPerKey() {
        val store = SettingsStore(MapSettings())
        val first = store.observe("token")
        val second = store.observe("token")
        store.set("token", "abc")
        assertEquals("abc", first.value)
        assertEquals("abc", second.value)
        store.set("token", "def")
        assertEquals("def", first.value)
        assertEquals("def", store.observe("token").value)
    }

    @Test
    fun observeOnlyFollowsItsKey() {
        val store = SettingsStore(MapSettings())
        val token = store.observe("token")
        store.set("server", "https://example.test")
        assertNull(token.value)
    }

    @Test
    fun collectorsSeeEachChange() = runTest {
        val store = SettingsStore(MapSettings())
        val seen = mutableListOf<String?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { store.observe("token").toList(seen) }
        store.set("token", "abc")
        store.set("token", "abc")
        store.set("token", "def")
        store.set("token", null)
        assertEquals(listOf(null, "abc", "def", null), seen)
    }

    @Test
    fun changesMadeToTheSettingsDirectlyAreNotObserved() {
        val settings = MapSettings()
        val store = SettingsStore(settings)
        val token = store.observe("token")
        settings.putString("token", "abc")
        assertEquals("abc", store.get("token"))
        assertNull(token.value)
    }

    @Test
    fun memoryStoreKeepsValues() {
        val store = MemoryStore()
        store.set("language", "he")
        assertEquals("he", store.get("language"))
        assertEquals("he", store.observe("language").value)
        store.set("language", null)
        assertNull(store.get("language"))
    }

    @Test
    fun memoryStoresAreSeparate() {
        MemoryStore().set("language", "he")
        assertNull(MemoryStore().get("language"))
    }
}
