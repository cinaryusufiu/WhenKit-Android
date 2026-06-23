/*
 * WhenKitLogger.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 15.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.debug

import android.util.Log

/** Logger for debug output in the WhenKit SDK. */
object WhenKitLogger {
    /** Controls whether log output is emitted. Set internally during initialization. */
    @JvmStatic
    var isEnabled = false
        internal set

    private const val TAG = "WhenKit"

    fun debug(message: String) {
        if (isEnabled) Log.d(TAG, message)
    }

    fun info(message: String) {
        if (isEnabled) Log.i(TAG, message)
    }

    fun warning(message: String) {
        if (isEnabled) Log.w(TAG, message)
    }

    fun error(message: String, throwable: Throwable? = null) {
        if (isEnabled) Log.e(TAG, message, throwable)
    }
}
