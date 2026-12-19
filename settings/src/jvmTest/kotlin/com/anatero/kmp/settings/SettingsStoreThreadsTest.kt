package com.anatero.kmp.settings

import com.russhwolf.settings.MapSettings
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import kotlinx.coroutines.flow.StateFlow
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsStoreThreadsTest {

    private val threads = 8
    private val rounds = 2_000

    @Test
    fun concurrentSetsLeaveTheFlowEqualToStorage() {
        val store = SettingsStore(MapSettings(ConcurrentHashMap()))
        val token = store.observe("token")
        val barrier = CyclicBarrier(threads)
        repeat(rounds) { round ->
            (0 until threads).map { index ->
                thread {
                    barrier.await()
                    store.set("token", if (index == 0 && round % 2 == 0) null else "value-$index")
                }
            }.forEach { it.join() }
            assertEquals(store.get("token"), token.value, "round $round")
        }
    }

    @Test
    fun concurrentObservesAndSetsAgree() {
        val store = SettingsStore(MapSettings(ConcurrentHashMap()))
        val barrier = CyclicBarrier(threads)
        repeat(rounds) { round ->
            val key = "key-$round"
            val observed = ConcurrentHashMap<Int, StateFlow<String?>>()
            (0 until threads).map { index ->
                thread {
                    barrier.await()
                    if (index % 2 == 0) observed[index] = store.observe(key) else store.set(key, "value-$index")
                }
            }.forEach { it.join() }
            observed.values.forEach { assertEquals(store.get(key), it.value, "round $round") }
        }
    }
}
