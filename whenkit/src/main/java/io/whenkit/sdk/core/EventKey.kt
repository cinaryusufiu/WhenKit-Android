/*
 * EventKey.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 19.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

/**
 * Type-safe identifier for trigger events.
 *
 * Provides named constants for built-in system events while still
 * allowing arbitrary strings for custom events:
 *
 * ```kotlin
 * // System events:
 * WhenKit.trigger(EventKey.APP_OPEN)
 * whenever(never(EventKey.CRASH))
 *
 * // Custom events:
 * WhenKit.trigger("purchase_completed")
 * whenever(count("order_delivered") gte 1)
 * ```
 */
@JvmInline
value class EventKey(val name: String) {
    override fun toString(): String = name

    companion object {
        /** Fires once on the very first app launch. */
        val APP_INSTALL = EventKey("app_install")

        /** Fires when the app version changes between launches. */
        val APP_UPDATE = EventKey("app_update")

        /** Fires on every app launch. */
        val APP_OPEN = EventKey("app_open")

        /** Fires when a new session begins. */
        val SESSION_START = EventKey("session_start")

        /** Fires when a session ends (timeout or app termination). */
        val SESSION_END = EventKey("session_end")

        /** Fires when the app moves to the background. */
        val APP_BACKGROUND = EventKey("app_background")

        /** Fires when the app returns to the foreground (within session timeout). */
        val APP_FOREGROUND = EventKey("app_foreground")

        /** Fires on next launch if a crash was detected in the previous session. */
        val CRASH = EventKey("crash")

        /** Fires when a screen appears (if tracking is enabled). */
        val SCREEN_VIEW = EventKey("screen_view")
    }
}
