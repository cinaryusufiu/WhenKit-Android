/*
 * ScoreEngineTests.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import io.whenkit.sdk.score.ScoreEngine
import org.junit.Assert.*
import org.junit.Test

class ScoreEngineTests {

    @Test
    fun defaultWeight() {
        val engine = ScoreEngine()
        val score = engine.computeScore(mapOf("purchase" to 3, "view" to 5))
        assertEquals(8.0, score, 0.001)
    }

    @Test
    fun customWeight() {
        val engine = ScoreEngine()
        engine.setWeight("purchase", 10.0)
        engine.setWeight("view", 0.5)
        val score = engine.computeScore(mapOf("purchase" to 3, "view" to 5))
        // 3*10 + 5*0.5 = 32.5
        assertEquals(32.5, score, 0.001)
    }

    @Test
    fun emptyCounts() {
        val engine = ScoreEngine()
        val score = engine.computeScore(emptyMap())
        assertEquals(0.0, score, 0.001)
    }
}
