/*
 * LifecycleTracker.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 17.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.tracking

import android.content.Context
import android.content.pm.PackageManager
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.core.EventKey
import io.whenkit.sdk.debug.WhenKitLogger
import io.whenkit.sdk.storage.StorageProvider

internal class LifecycleTracker(
    private val context: Context,
    private val storage: StorageProvider
) {
    private val installedVersionKey = "whenkit_installed_version"
    private val firstInstallKey = "whenkit_first_install"
    private val launchCountKey = "whenkit_launch_count"

    val launchCount: Int get() = storage.getInt(launchCountKey)

    val daysSinceInstall: Int get() {
        val installTime = storage.getLong(firstInstallKey)
        if (installTime == 0L) return 0
        return ((System.currentTimeMillis() - installTime) / (86400 * 1000)).toInt()
    }

    fun track() {
        val currentVersion = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
        } catch (_: PackageManager.NameNotFoundException) {
            "unknown"
        }

        val count = launchCount + 1
        storage.putInt(launchCountKey, count)

        val storedVersion = storage.getString(installedVersionKey)

        when {
            storedVersion == null -> {
                storage.putString(installedVersionKey, currentVersion)
                storage.putLong(firstInstallKey, System.currentTimeMillis())
                WhenKit.trigger(EventKey.APP_INSTALL, metadata = mapOf(
                    "version" to currentVersion, "source" to "automatic"
                ))
                WhenKitLogger.info("First install detected: v$currentVersion")
            }
            storedVersion != currentVersion -> {
                storage.putString(installedVersionKey, currentVersion)
                WhenKit.trigger(EventKey.APP_UPDATE, metadata = mapOf(
                    "previous_version" to storedVersion,
                    "new_version" to currentVersion,
                    "source" to "automatic"
                ))
                WhenKitLogger.info("App update: $storedVersion → $currentVersion")
            }
        }

        WhenKit.trigger(EventKey.APP_OPEN, metadata = mapOf(
            "version" to currentVersion,
            "launch_count" to "$count",
            "source" to "automatic"
        ))
    }
}
