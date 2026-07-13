/*
 * CooldownTests.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import io.whenkit.sdk.core.CooldownManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CooldownTests {

    private lateinit var storage: InMemoryStorage
    private lateinit var cooldown: CooldownManager

    @Before
    fun setup() {
        storage = InMemoryStorage()
        cooldown = CooldownManager(storage)
    }

    @Test
    fun notInCooldown_initially() {
        assertFalse(cooldown.isInCooldown("test_rule"))
    }

    @Test
    fun inCooldown_afterTrigger() {
        cooldown.recordTrigger("test_rule", 60_000) // 1 minute
        assertTrue(cooldown.isInCooldown("test_rule"))
    }

    @Test
    fun cooldown_resets() {
        cooldown.recordTrigger("test_rule", 60_000)
        assertTrue(cooldown.isInCooldown("test_rule"))
        cooldown.resetCooldown("test_rule")
        assertFalse(cooldown.isInCooldown("test_rule"))
    }
}
