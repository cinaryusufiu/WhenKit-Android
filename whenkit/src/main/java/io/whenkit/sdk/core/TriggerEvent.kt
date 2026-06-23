/*
 * TriggerEvent.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Represents a single trigger event recorded by the SDK. */
@Serializable
data class TriggerEvent(
    val name: String,
    val value: Double? = null,
    val metadata: Map<String, String>? = null,
    val timestamp: Long = System.currentTimeMillis(),
    @SerialName("user_id") val userId: String? = null,
    val platform: String = "android",
    @SerialName("app_version") val appVersion: String? = null,
    @SerialName("sdk_version") val sdkVersion: String = WhenKitVersion.CURRENT
)

/** SDK version constant. */
object WhenKitVersion {
    const val CURRENT = "1.0.0"
}
