/*
 * TriggerStore.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

import io.whenkit.sdk.debug.WhenKitLogger
import io.whenkit.sdk.storage.StorageProvider
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * In-memory + persistent store for trigger event counts and history.
 * Thread-safe: all mutations are guarded by a synchronized lock.
 */
internal class TriggerStore(private val storage: StorageProvider) {
    private val counts = mutableMapOf<String, Int>()
    private val events = mutableListOf<TriggerEvent>()
    private var sessionCount: Int = 0
    private val lock = Any()

    private val json = Json { ignoreUnknownKeys = true }

    /** Maximum number of events kept in history to prevent unbounded growth. */
    private val maxEventHistory = 1000

    init {
        loadFromStorage()
    }

    fun record(event: TriggerEvent) {
        synchronized(lock) {
            counts[event.name] = (counts[event.name] ?: 0) + 1
            events.add(event)
            pruneEventsIfNeeded()
            saveToStorage()
        }
    }

    fun incrementSession() {
        synchronized(lock) {
            sessionCount++
            storage.putInt(SESSION_COUNT_KEY, sessionCount)
        }
    }

    fun countFor(name: String): Int = synchronized(lock) { counts[name] ?: 0 }

    fun allCounts(): Map<String, Int> = synchronized(lock) { counts.toMap() }

    fun allEvents(): List<TriggerEvent> = synchronized(lock) { events.toList() }

    fun currentSessionCount(): Int = synchronized(lock) { sessionCount }

    fun reset() {
        synchronized(lock) {
            counts.clear()
            events.clear()
            sessionCount = 0
            storage.remove(COUNTS_KEY)
            storage.remove(EVENTS_KEY)
            storage.remove(SESSION_COUNT_KEY)
        }
    }

    /** Removes oldest events when history exceeds the limit. */
    private fun pruneEventsIfNeeded() {
        if (events.size > maxEventHistory) {
            val overflow = events.size - maxEventHistory
            repeat(overflow) { events.removeFirst() }
            WhenKitLogger.debug("Pruned $overflow old events from history")
        }
    }

    private fun loadFromStorage() {
        storage.getString(COUNTS_KEY)?.let { data ->
            try {
                val decoded: Map<String, Int> = json.decodeFromString(data)
                counts.putAll(decoded)
            } catch (e: Exception) {
                WhenKitLogger.warning("Failed to decode trigger counts: ${e.message}")
            }
        }
        sessionCount = storage.getInt(SESSION_COUNT_KEY)
        storage.getString(EVENTS_KEY)?.let { data ->
            try {
                val decoded: List<TriggerEvent> = json.decodeFromString(data)
                events.addAll(decoded)
            } catch (e: Exception) {
                WhenKitLogger.warning("Failed to decode event history: ${e.message}")
            }
        }
    }

    private fun saveToStorage() {
        try {
            storage.putString(COUNTS_KEY, json.encodeToString(counts.toMap()))
        } catch (e: Exception) {
            WhenKitLogger.warning("Failed to encode trigger counts: ${e.message}")
        }
        try {
            storage.putString(EVENTS_KEY, json.encodeToString(events.toList()))
        } catch (e: Exception) {
            WhenKitLogger.warning("Failed to encode event history: ${e.message}")
        }
    }

    companion object {
        private const val COUNTS_KEY = "whenkit_trigger_counts"
        private const val EVENTS_KEY = "whenkit_events"
        private const val SESSION_COUNT_KEY = "whenkit_session_count"
    }
}
