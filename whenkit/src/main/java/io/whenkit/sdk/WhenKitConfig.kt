/*
 * WhenKitConfig.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 18.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

data class WhenKitConfig(
    val isDebugEnabled: Boolean = false,
    val sessionTimeoutMinutes: Int = 30,
    val autoScreenTracking: Boolean = false
)
