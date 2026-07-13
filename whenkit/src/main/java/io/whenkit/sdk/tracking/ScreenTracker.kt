/*
 * ScreenTracker.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.tracking

import android.app.Activity
import android.app.Application
import android.os.Bundle
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.core.EventKey
import io.whenkit.sdk.debug.WhenKitLogger

internal class ScreenTracker(
    private val application: Application
) : Application.ActivityLifecycleCallbacks {

    private val screenCounts = mutableMapOf<String, Int>()
    private val lock = Any()

    private val systemPrefixes = listOf(
        "androidx.", "com.google.", "com.android."
    )

    fun start() {
        application.registerActivityLifecycleCallbacks(this)
        WhenKitLogger.debug("ScreenTracker started")
    }

    fun stop() {
        application.unregisterActivityLifecycleCallbacks(this)
    }

    fun trackScreen(screenName: String, metadata: Map<String, String>? = null) {
        synchronized(lock) {
            screenCounts[screenName] = (screenCounts[screenName] ?: 0) + 1
        }
        val meta = mutableMapOf("screen_name" to screenName, "source" to "manual")
        metadata?.let { meta.putAll(it) }
        WhenKit.trigger(EventKey.SCREEN_VIEW, metadata = meta)
        WhenKitLogger.debug("Screen tracked (manual): $screenName")
    }

    fun screenCount(screenName: String): Int = synchronized(lock) {
        screenCounts[screenName] ?: 0
    }

    // ActivityLifecycleCallbacks

    override fun onActivityResumed(activity: Activity) {
        val className = activity.javaClass.name
        if (isSystemActivity(className)) return

        val screenName = activity.javaClass.simpleName.removeSuffix("Activity")
        synchronized(lock) {
            screenCounts[screenName] = (screenCounts[screenName] ?: 0) + 1
        }
        WhenKit.trigger(
            EventKey.SCREEN_VIEW,
            metadata = mapOf("screen_name" to screenName, "source" to "automatic")
        )
        WhenKitLogger.debug("Screen tracked (auto): $screenName")
    }

    private fun isSystemActivity(className: String): Boolean =
        systemPrefixes.any { className.startsWith(it) }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
