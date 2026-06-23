/*
 * ScoreEngine.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 16.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.score

/**
 * Computes a weighted engagement score based on trigger events.
 * Thread-safe: weight modifications and score computation are synchronized.
 */
class ScoreEngine {
    private val weights = mutableMapOf<String, Double>()
    private var defaultWeight = 1.0
    private val lock = Any()

    fun setWeight(eventName: String, weight: Double) {
        synchronized(lock) { weights[eventName] = weight }
    }

    fun setDefaultWeight(weight: Double) {
        synchronized(lock) { defaultWeight = weight }
    }

    fun computeScore(counts: Map<String, Int>): Double {
        synchronized(lock) {
            var score = 0.0
            for ((name, count) in counts) {
                val weight = weights[name] ?: defaultWeight
                score += count * weight
            }
            return score
        }
    }
}
