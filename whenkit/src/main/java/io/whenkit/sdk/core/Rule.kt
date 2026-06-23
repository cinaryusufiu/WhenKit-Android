/*
 * Rule.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

import io.whenkit.sdk.conditions.Condition

data class Rule(
    val name: String,
    val conditions: List<Condition>,
    val cooldownMs: Long? = null
) {
    fun evaluate(context: EvaluationContext): Boolean =
        conditions.all { it.evaluate(context) }
}
