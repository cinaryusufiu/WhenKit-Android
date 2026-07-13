/*
 * IntegrationTests.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import io.whenkit.sdk.conditions.*
import io.whenkit.sdk.core.*
import io.whenkit.sdk.score.ScoreEngine
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class IntegrationTests {

    private lateinit var storage: InMemoryStorage
    private lateinit var store: TriggerStore
    private lateinit var cooldown: CooldownManager
    private lateinit var scoreEngine: ScoreEngine

    @Before
    fun setup() {
        storage = InMemoryStorage()
        store = TriggerStore(storage)
        cooldown = CooldownManager(storage)
        scoreEngine = ScoreEngine()
    }

    private fun triggerAndEvaluate(
        eventName: String,
        value: Double? = null,
        metadata: Map<String, String>? = null,
        rules: Map<String, Rule>
    ): List<String> {
        val event = TriggerEvent(
            name = eventName,
            value = value,
            metadata = metadata,
            timestamp = System.currentTimeMillis()
        )
        store.record(event)

        val context = EvaluationContext(
            counts = store.allCounts(),
            events = store.allEvents(),
            sessionCount = store.currentSessionCount(),
            score = scoreEngine.computeScore(store.allCounts()),
            currentEvent = event
        )

        val triggered = mutableListOf<String>()
        for ((name, rule) in rules) {
            if (cooldown.isInCooldown(name)) continue
            if (rule.evaluate(context)) {
                rule.cooldownMs?.let { cooldown.recordTrigger(name, it) }
                triggered.add(name)
            }
        }
        return triggered
    }

    @Test
    fun fullFlow_triggerAfterThreshold() {
        val rules = mapOf(
            "happy_buyer" to Rule("happy_buyer", listOf(
                CountCondition("purchase", ComparisonOperator.GTE, 3),
                NeverCondition("crash")
            ))
        )

        assertEquals(emptyList<String>(), triggerAndEvaluate("purchase", rules = rules))
        assertEquals(emptyList<String>(), triggerAndEvaluate("purchase", rules = rules))
        assertEquals(listOf("happy_buyer"), triggerAndEvaluate("purchase", rules = rules))
    }

    @Test
    fun multipleRules_independentTrigger() {
        val rules = mapOf(
            "rule_a" to Rule("rule_a", listOf(
                CountCondition("login", ComparisonOperator.GTE, 2)
            )),
            "rule_b" to Rule("rule_b", listOf(
                CountCondition("purchase", ComparisonOperator.GTE, 1)
            ))
        )

        val r1 = triggerAndEvaluate("login", rules = rules)
        assertTrue(r1.isEmpty())

        val r2 = triggerAndEvaluate("login", rules = rules)
        assertTrue(r2.contains("rule_a"))
        assertFalse(r2.contains("rule_b"))

        val r3 = triggerAndEvaluate("purchase", rules = rules)
        assertTrue(r3.contains("rule_b"))
    }

    @Test
    fun crashBlocksRule() {
        val rules = mapOf(
            "safe_user" to Rule("safe_user", listOf(
                CountCondition("login", ComparisonOperator.GTE, 1),
                NeverCondition("crash")
            ))
        )

        triggerAndEvaluate("crash", rules = rules)
        val result = triggerAndEvaluate("login", rules = rules)
        assertTrue(result.isEmpty())
    }

    @Test
    fun counterTracking() {
        store.record(TriggerEvent(name = "view", timestamp = System.currentTimeMillis()))
        store.record(TriggerEvent(name = "view", timestamp = System.currentTimeMillis()))
        store.record(TriggerEvent(name = "click", timestamp = System.currentTimeMillis()))

        assertEquals(2, store.countFor("view"))
        assertEquals(1, store.countFor("click"))
        assertEquals(0, store.countFor("unknown"))
    }

    @Test
    fun scoreIntegration() {
        scoreEngine.setWeight("purchase", 10.0)
        scoreEngine.setWeight("view", 1.0)

        store.record(TriggerEvent(name = "purchase", timestamp = System.currentTimeMillis()))
        store.record(TriggerEvent(name = "purchase", timestamp = System.currentTimeMillis()))
        store.record(TriggerEvent(name = "view", timestamp = System.currentTimeMillis()))

        val score = scoreEngine.computeScore(store.allCounts())
        assertEquals(21.0, score, 0.001) // 2*10 + 1*1
    }
}
