/*
 * RuleTests.kt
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

class RuleTests {

    private fun context(
        counts: Map<String, Int> = emptyMap(),
        events: List<TriggerEvent> = emptyList(),
        sessionCount: Int = 1,
        score: Double = 0.0,
        currentEvent: TriggerEvent = TriggerEvent(name = "test", timestamp = System.currentTimeMillis())
    ) = EvaluationContext(counts, events, sessionCount, score, currentEvent)

    // Rule evaluation

    @Test fun rule_allConditionsMet() {
        val rule = Rule("test", listOf(
            CountCondition("purchase", ComparisonOperator.GTE, 2),
            NeverCondition("crash")
        ))
        assertTrue(rule.evaluate(context(counts = mapOf("purchase" to 3))))
    }

    @Test fun rule_oneConditionFails() {
        val rule = Rule("test", listOf(
            CountCondition("purchase", ComparisonOperator.GTE, 2),
            NeverCondition("crash")
        ))
        assertFalse(rule.evaluate(context(counts = mapOf("purchase" to 3, "crash" to 1))))
    }

    @Test fun rule_emptyConditions() {
        val rule = Rule("test", emptyList())
        assertTrue(rule.evaluate(context()))
    }

    @Test fun rule_singleCondition() {
        val rule = Rule("test", listOf(
            CountCondition("login", ComparisonOperator.GTE, 1)
        ))
        assertTrue(rule.evaluate(context(counts = mapOf("login" to 1))))
        assertFalse(rule.evaluate(context()))
    }

    // RuleBuilder DSL

    @Test fun builder_count() {
        val builder = RuleBuilder()
        builder.whenever(count("purchase") gte 3)
        val rule = builder.build("test")
        assertEquals("test", rule.name)
        assertEquals(1, rule.conditions.size)
        assertTrue(rule.evaluate(context(counts = mapOf("purchase" to 5))))
        assertFalse(rule.evaluate(context(counts = mapOf("purchase" to 1))))
    }

    @Test fun builder_never() {
        val builder = RuleBuilder()
        builder.whenever(never("crash"))
        val rule = builder.build("safe")
        assertTrue(rule.evaluate(context()))
        assertFalse(rule.evaluate(context(counts = mapOf("crash" to 1))))
    }

    @Test fun builder_sessionCount() {
        val builder = RuleBuilder()
        builder.whenever(sessionCount() gte 5)
        val rule = builder.build("loyal")
        assertTrue(rule.evaluate(context(sessionCount = 10)))
        assertFalse(rule.evaluate(context(sessionCount = 2)))
    }

    @Test fun builder_score() {
        val builder = RuleBuilder()
        builder.whenever(score() gte 50.0)
        val rule = builder.build("engaged")
        assertTrue(rule.evaluate(context(score = 75.0)))
        assertFalse(rule.evaluate(context(score = 20.0)))
    }

    @Test fun builder_or() {
        val builder = RuleBuilder()
        builder.or(count("share") gte 1, score() gte 100.0)
        val rule = builder.build("test")
        assertTrue(rule.evaluate(context(counts = mapOf("share" to 2), score = 10.0)))
        assertTrue(rule.evaluate(context(score = 150.0)))
        assertFalse(rule.evaluate(context(score = 10.0)))
    }

    // Cooldown durations

    @Test fun cooldown_days() {
        val builder = RuleBuilder()
        builder.whenever(count("a") gte 1)
        builder.cooldown(7)
        val rule = builder.build("test")
        assertEquals(7L * 86400 * 1000, rule.cooldownMs)
    }

    @Test fun cooldown_hours() {
        val builder = RuleBuilder()
        builder.cooldownHours(24)
        val rule = builder.build("test")
        assertEquals(24L * 3600 * 1000, rule.cooldownMs)
    }

    @Test fun cooldown_minutes() {
        val builder = RuleBuilder()
        builder.cooldownMinutes(30)
        val rule = builder.build("test")
        assertEquals(30L * 60 * 1000, rule.cooldownMs)
    }

    @Test fun cooldown_months() {
        val builder = RuleBuilder()
        builder.cooldownMonths(6)
        val rule = builder.build("test")
        assertEquals(6L * 30 * 86400 * 1000, rule.cooldownMs)
    }
}
