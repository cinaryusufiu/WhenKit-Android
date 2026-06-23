/*
 * SessionManager.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 17.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.tracking

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.core.EventKey
import io.whenkit.sdk.debug.WhenKitLogger
import io.whenkit.sdk.storage.StorageProvider

internal class SessionManager(
    private val storage: StorageProvider,
    private val timeoutMs: Long = 30 * 60 * 1000L // 30 minutes
) : DefaultLifecycleObserver {

    private val totalSessionsKey = "whenkit_total_sessions"
    private val lastActiveKey = "whenkit_last_active"

    private var sessionStartTime = 0L
    private var backgroundTime = 0L

    val totalSessions: Int get() = storage.getInt(totalSessionsKey)

    fun start() {
        startNewSession()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        WhenKitLogger.debug("SessionManager started (timeout: ${timeoutMs / 1000}s)")
    }

    private fun startNewSession() {
        sessionStartTime = System.currentTimeMillis()
        val count = totalSessions + 1
        storage.putInt(totalSessionsKey, count)

        WhenKit.trigger(EventKey.SESSION_START, metadata = mapOf(
            "session_number" to "$count",
            "source" to "automatic"
        ))
        WhenKitLogger.info("Session #$count started")
    }

    private fun endSession() {
        val duration = (System.currentTimeMillis() - sessionStartTime) / 1000
        WhenKit.trigger(EventKey.SESSION_END, metadata = mapOf(
            "duration_seconds" to "$duration",
            "source" to "automatic"
        ))
        storage.putLong(lastActiveKey, System.currentTimeMillis())
    }

    override fun onStop(owner: LifecycleOwner) {
        backgroundTime = System.currentTimeMillis()
        WhenKit.trigger(EventKey.APP_BACKGROUND, metadata = mapOf("source" to "automatic"))
    }

    override fun onStart(owner: LifecycleOwner) {
        if (backgroundTime == 0L) return
        val elapsed = System.currentTimeMillis() - backgroundTime
        if (elapsed >= timeoutMs) {
            endSession()
            startNewSession()
        } else {
            WhenKit.trigger(EventKey.APP_FOREGROUND, metadata = mapOf(
                "background_seconds" to "${elapsed / 1000}",
                "source" to "automatic"
            ))
        }
        backgroundTime = 0L
    }
}
