/*
 * CrashDetector.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 17.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.tracking

import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.core.EventKey
import io.whenkit.sdk.debug.WhenKitLogger
import io.whenkit.sdk.storage.StorageProvider

internal class CrashDetector(
    private val storage: StorageProvider
) {
    private val crashFlagKey = "whenkit_pending_crash"
    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    fun start() {
        checkPendingCrash()

        previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val info = "${throwable.javaClass.simpleName}: ${throwable.message}"
            storage.putString(crashFlagKey, info)
            WhenKitLogger.error("Crash detected: $info", throwable)
            previousHandler?.uncaughtException(thread, throwable)
        }

        WhenKitLogger.debug("CrashDetector started")
    }

    private fun checkPendingCrash() {
        val crashData = storage.getString(crashFlagKey)
        if (!crashData.isNullOrEmpty()) {
            WhenKitLogger.info("Previous session crash detected: $crashData")
            WhenKit.trigger(EventKey.CRASH, metadata = mapOf("signal" to crashData, "source" to "automatic"))
            storage.remove(crashFlagKey)
        }
    }
}
