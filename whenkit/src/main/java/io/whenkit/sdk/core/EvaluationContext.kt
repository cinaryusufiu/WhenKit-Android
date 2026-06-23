/*
 * EvaluationContext.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

data class EvaluationContext(
    val counts: Map<String, Int>,
    val events: List<TriggerEvent>,
    val sessionCount: Int,
    val score: Double,
    val currentEvent: TriggerEvent
) {
    fun countFor(name: String): Int = counts[name] ?: 0

    fun eventsNamed(name: String): List<TriggerEvent> =
        events.filter { it.name == name }

    fun eventsNamed(name: String, inLastDays: Int): List<TriggerEvent> {
        val cutoff = System.currentTimeMillis() - (inLastDays.toLong() * 86400 * 1000)
        return events.filter { it.name == name && it.timestamp >= cutoff }
    }
}
