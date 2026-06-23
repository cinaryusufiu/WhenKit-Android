/*
 * Conditions.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 15.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.conditions

import io.whenkit.sdk.core.ComparisonOperator
import io.whenkit.sdk.core.EvaluationContext

class CountCondition(
    private val eventName: String,
    private val op: ComparisonOperator,
    private val threshold: Int
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        op.evaluate(context.countFor(eventName), threshold)

    override val description: String
        get() = "count($eventName) ${op.symbol} $threshold"
}

class NeverCondition(private val eventName: String) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        context.countFor(eventName) == 0

    override val description: String get() = "never($eventName)"
}

class SessionCountCondition(
    private val op: ComparisonOperator,
    private val threshold: Int
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        op.evaluate(context.sessionCount, threshold)

    override val description: String
        get() = "sessionCount ${op.symbol} $threshold"
}

class ScoreCondition(
    private val op: ComparisonOperator,
    private val threshold: Double
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        op.evaluate(context.score, threshold)

    override val description: String
        get() = "score ${op.symbol} $threshold"
}

class ValueCondition(
    private val eventName: String,
    private val op: ComparisonOperator,
    private val threshold: Double
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean {
        if (context.currentEvent.name == eventName) {
            val value = context.currentEvent.value ?: return false
            return op.evaluate(value, threshold)
        }
        val latest = context.eventsNamed(eventName).lastOrNull()
        val value = latest?.value ?: return false
        return op.evaluate(value, threshold)
    }

    override val description: String
        get() = "value($eventName) ${op.symbol} $threshold"
}

class GroupTotalCondition(
    private val eventNames: List<String>,
    private val op: ComparisonOperator,
    private val threshold: Int
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean {
        val total = eventNames.sumOf { context.countFor(it) }
        return op.evaluate(total, threshold)
    }

    override val description: String
        get() = "groupTotal([${eventNames.joinToString()}]) ${op.symbol} $threshold"
}

class AndCondition(private val conditions: List<Condition>) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        conditions.all { it.evaluate(context) }

    override val description: String
        get() = "and(${conditions.joinToString { it.description }})"
}

class OrCondition(private val conditions: List<Condition>) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        conditions.any { it.evaluate(context) }

    override val description: String
        get() = "or(${conditions.joinToString { it.description }})"
}

class NotCondition(private val inner: Condition) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean =
        !inner.evaluate(context)

    override val description: String get() = "not(${inner.description})"
}

class CountInLastCondition(
    private val eventName: String,
    private val days: Int,
    private val op: ComparisonOperator,
    private val threshold: Int
) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean {
        val recentCount = context.eventsNamed(eventName, inLastDays = days).size
        return op.evaluate(recentCount, threshold)
    }

    override val description: String
        get() = "countInLast($eventName, ${days}d) ${op.symbol} $threshold"
}

class SequenceCondition(private val eventNames: List<String>) : Condition {
    override fun evaluate(context: EvaluationContext): Boolean {
        if (eventNames.size < 2) return true
        var lastTimestamp = Long.MIN_VALUE
        for (name in eventNames) {
            val event = context.eventsNamed(name).firstOrNull { it.timestamp > lastTimestamp }
                ?: return false
            lastTimestamp = event.timestamp
        }
        return true
    }

    override val description: String
        get() = "sequence([${eventNames.joinToString(" → ")}])"
}
