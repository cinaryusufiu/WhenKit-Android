/*
 * ConditionTests.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import io.whenkit.sdk.conditions.*
import io.whenkit.sdk.core.*
import org.junit.Assert.*
import org.junit.Test

class ConditionTests {

    private fun context(
        counts: Map<String, Int> = emptyMap(),
        events: List<TriggerEvent> = emptyList(),
        sessionCount: Int = 1,
        score: Double = 0.0,
        currentEvent: TriggerEvent = TriggerEvent(name = "test", timestamp = System.currentTimeMillis())
    ) = EvaluationContext(counts, events, sessionCount, score, currentEvent)

    // CountCondition

    @Test fun countGte_met() {
        val c = CountCondition("purchase", ComparisonOperator.GTE, 2)
        assertTrue(c.evaluate(context(counts = mapOf("purchase" to 3))))
    }

    @Test fun countGte_exact() {
        val c = CountCondition("purchase", ComparisonOperator.GTE, 2)
        assertTrue(c.evaluate(context(counts = mapOf("purchase" to 2))))
    }

    @Test fun countGte_notMet() {
        val c = CountCondition("purchase", ComparisonOperator.GTE, 2)
        assertFalse(c.evaluate(context(counts = mapOf("purchase" to 1))))
    }

    @Test fun countGt() {
        val c = CountCondition("login", ComparisonOperator.GT, 5)
        assertTrue(c.evaluate(context(counts = mapOf("login" to 6))))
        assertFalse(c.evaluate(context(counts = mapOf("login" to 5))))
    }

    @Test fun countLte() {
        val c = CountCondition("error", ComparisonOperator.LTE, 3)
        assertTrue(c.evaluate(context(counts = mapOf("error" to 3))))
        assertTrue(c.evaluate(context(counts = mapOf("error" to 1))))
        assertFalse(c.evaluate(context(counts = mapOf("error" to 4))))
    }

    @Test fun countLt() {
        val c = CountCondition("error", ComparisonOperator.LT, 3)
        assertTrue(c.evaluate(context(counts = mapOf("error" to 2))))
        assertFalse(c.evaluate(context(counts = mapOf("error" to 3))))
    }

    @Test fun countEq() {
        val c = CountCondition("view", ComparisonOperator.EQ, 5)
        assertTrue(c.evaluate(context(counts = mapOf("view" to 5))))
        assertFalse(c.evaluate(context(counts = mapOf("view" to 4))))
    }

    @Test fun countMissingEvent() {
        val c = CountCondition("unknown", ComparisonOperator.GTE, 1)
        assertFalse(c.evaluate(context()))
    }

    // NeverCondition

    @Test fun never_noEvents() {
        val c = NeverCondition("crash")
        assertTrue(c.evaluate(context()))
    }

    @Test fun never_hasEvents() {
        val c = NeverCondition("crash")
        assertFalse(c.evaluate(context(counts = mapOf("crash" to 1))))
    }

    // SessionCountCondition

    @Test fun sessionCount_gte() {
        val c = SessionCountCondition(ComparisonOperator.GTE, 3)
        assertTrue(c.evaluate(context(sessionCount = 5)))
        assertFalse(c.evaluate(context(sessionCount = 2)))
    }

    @Test fun sessionCount_eq() {
        val c = SessionCountCondition(ComparisonOperator.EQ, 3)
        assertTrue(c.evaluate(context(sessionCount = 3)))
        assertFalse(c.evaluate(context(sessionCount = 4)))
    }

    // ScoreCondition

    @Test fun score_gte() {
        val c = ScoreCondition(ComparisonOperator.GTE, 50.0)
        assertTrue(c.evaluate(context(score = 75.0)))
        assertFalse(c.evaluate(context(score = 30.0)))
    }

    @Test fun score_lt() {
        val c = ScoreCondition(ComparisonOperator.LT, 100.0)
        assertTrue(c.evaluate(context(score = 50.0)))
        assertFalse(c.evaluate(context(score = 100.0)))
    }

    // ValueCondition

    @Test fun value_currentEvent() {
        val event = TriggerEvent(name = "purchase", value = 150.0, timestamp = System.currentTimeMillis())
        val c = ValueCondition("purchase", ComparisonOperator.GTE, 100.0)
        assertTrue(c.evaluate(context(currentEvent = event)))
    }

    @Test fun value_noValue() {
        val event = TriggerEvent(name = "purchase", value = null, timestamp = System.currentTimeMillis())
        val c = ValueCondition("purchase", ComparisonOperator.GTE, 100.0)
        assertFalse(c.evaluate(context(currentEvent = event)))
    }

    // GroupTotalCondition

    @Test fun groupTotal() {
        val c = GroupTotalCondition(listOf("buy", "sell"), ComparisonOperator.GTE, 10)
        assertTrue(c.evaluate(context(counts = mapOf("buy" to 6, "sell" to 5))))
        assertFalse(c.evaluate(context(counts = mapOf("buy" to 3, "sell" to 2))))
    }

    // AndCondition

    @Test fun and_allTrue() {
        val c = AndCondition(listOf(
            CountCondition("a", ComparisonOperator.GTE, 1),
            CountCondition("b", ComparisonOperator.GTE, 1)
        ))
        assertTrue(c.evaluate(context(counts = mapOf("a" to 2, "b" to 3))))
    }

    @Test fun and_oneFalse() {
        val c = AndCondition(listOf(
            CountCondition("a", ComparisonOperator.GTE, 1),
            CountCondition("b", ComparisonOperator.GTE, 5)
        ))
        assertFalse(c.evaluate(context(counts = mapOf("a" to 2, "b" to 3))))
    }

    // OrCondition

    @Test fun or_oneTrue() {
        val c = OrCondition(listOf(
            CountCondition("a", ComparisonOperator.GTE, 10),
            CountCondition("b", ComparisonOperator.GTE, 1)
        ))
        assertTrue(c.evaluate(context(counts = mapOf("a" to 0, "b" to 3))))
    }

    @Test fun or_noneMet() {
        val c = OrCondition(listOf(
            CountCondition("a", ComparisonOperator.GTE, 10),
            CountCondition("b", ComparisonOperator.GTE, 10)
        ))
        assertFalse(c.evaluate(context(counts = mapOf("a" to 1, "b" to 1))))
    }

    // NotCondition

    @Test fun not_inverts() {
        val c = NotCondition(CountCondition("crash", ComparisonOperator.GTE, 1))
        assertTrue(c.evaluate(context()))
        assertFalse(c.evaluate(context(counts = mapOf("crash" to 1))))
    }

    // SequenceCondition

    @Test fun sequence_correct() {
        val now = System.currentTimeMillis()
        val events = listOf(
            TriggerEvent(name = "signup", timestamp = now),
            TriggerEvent(name = "profile", timestamp = now + 1000),
            TriggerEvent(name = "purchase", timestamp = now + 2000)
        )
        val c = SequenceCondition(listOf("signup", "profile", "purchase"))
        assertTrue(c.evaluate(context(events = events, currentEvent = events.last())))
    }

    @Test fun sequence_wrong_order() {
        val now = System.currentTimeMillis()
        val events = listOf(
            TriggerEvent(name = "purchase", timestamp = now),
            TriggerEvent(name = "signup", timestamp = now + 1000)
        )
        val c = SequenceCondition(listOf("signup", "profile", "purchase"))
        assertFalse(c.evaluate(context(events = events, currentEvent = events.last())))
    }
}
