/*
 * CooldownManager.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 16.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

import io.whenkit.sdk.storage.StorageProvider

internal class CooldownManager(private val storage: StorageProvider) {
    private val prefix = "whenkit_cooldown_"

    fun isInCooldown(ruleName: String): Boolean {
        val expiresAt = storage.getLong(key(ruleName))
        if (expiresAt == 0L) return false
        return System.currentTimeMillis() < expiresAt
    }

    fun recordTrigger(ruleName: String, cooldownMs: Long) {
        val expiresAt = System.currentTimeMillis() + cooldownMs
        storage.putLong(key(ruleName), expiresAt)
    }

    fun resetCooldown(ruleName: String) {
        storage.remove(key(ruleName))
    }

    private fun key(ruleName: String) = "$prefix$ruleName"
}
