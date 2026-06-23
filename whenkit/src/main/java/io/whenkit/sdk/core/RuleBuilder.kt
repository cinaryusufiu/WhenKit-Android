/*
 * RuleBuilder.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 16.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

import io.whenkit.sdk.conditions.*

/**
 * DSL builder for constructing rules in a fluent manner.
 *
 * ```kotlin
 * WhenKit.addRule("happy_buyer") {
 *     whenever(count("purchase") gte 2)
 *     whenever(never("crash"))
 *     or(count("share") gte 1, score() gte 50.0)
 *     cooldown(months = 6)
 * }
 * ```
 */
class RuleBuilder {
    private val conditions = mutableListOf<Condition>()
    private var cooldownMs: Long? = null

    fun whenever(condition: Condition): RuleBuilder {
        conditions.add(condition)
        return this
    }

    // Logical combinators

    fun and(vararg conditions: Condition): RuleBuilder {
        this.conditions.add(AndCondition(conditions.toList()))
        return this
    }

    fun or(vararg conditions: Condition): RuleBuilder {
        this.conditions.add(OrCondition(conditions.toList()))
        return this
    }

    fun not(condition: Condition): RuleBuilder {
        this.conditions.add(NotCondition(condition))
        return this
    }

    // Cooldown

    fun cooldown(days: Int): RuleBuilder {
        cooldownMs = days.toLong() * 86400 * 1000
        return this
    }

    fun cooldownHours(hours: Int): RuleBuilder {
        cooldownMs = hours.toLong() * 3600 * 1000
        return this
    }

    fun cooldownMinutes(minutes: Int): RuleBuilder {
        cooldownMs = minutes.toLong() * 60 * 1000
        return this
    }

    fun cooldownWeeks(weeks: Int): RuleBuilder {
        cooldownMs = weeks.toLong() * 7 * 86400 * 1000
        return this
    }

    fun cooldownMonths(months: Int): RuleBuilder {
        cooldownMs = months.toLong() * 30 * 86400 * 1000
        return this
    }

    fun cooldownMs(ms: Long): RuleBuilder {
        cooldownMs = ms
        return this
    }

    internal fun build(name: String): Rule {
        return Rule(name = name, conditions = conditions.toList(), cooldownMs = cooldownMs)
    }
}

// DSL helpers

fun count(eventName: String): CountHelper = CountHelper(eventName)
fun count(event: EventKey): CountHelper = count(event.name)

class CountHelper(private val eventName: String) {
    infix fun gte(threshold: Int): Condition = CountCondition(eventName, ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Int): Condition = CountCondition(eventName, ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Int): Condition = CountCondition(eventName, ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Int): Condition = CountCondition(eventName, ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Int): Condition = CountCondition(eventName, ComparisonOperator.EQ, threshold)
}

fun never(eventName: String): Condition = NeverCondition(eventName)
fun never(event: EventKey): Condition = never(event.name)

fun sessionCount(): SessionCountHelper = SessionCountHelper()

class SessionCountHelper {
    infix fun gte(threshold: Int): Condition = SessionCountCondition(ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Int): Condition = SessionCountCondition(ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Int): Condition = SessionCountCondition(ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Int): Condition = SessionCountCondition(ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Int): Condition = SessionCountCondition(ComparisonOperator.EQ, threshold)
}

fun score(): ScoreHelper = ScoreHelper()

class ScoreHelper {
    infix fun gte(threshold: Double): Condition = ScoreCondition(ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Double): Condition = ScoreCondition(ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Double): Condition = ScoreCondition(ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Double): Condition = ScoreCondition(ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Double): Condition = ScoreCondition(ComparisonOperator.EQ, threshold)
}

fun value(eventName: String): ValueHelper = ValueHelper(eventName)
fun value(event: EventKey): ValueHelper = value(event.name)

class ValueHelper(private val eventName: String) {
    infix fun gte(threshold: Double): Condition = ValueCondition(eventName, ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Double): Condition = ValueCondition(eventName, ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Double): Condition = ValueCondition(eventName, ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Double): Condition = ValueCondition(eventName, ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Double): Condition = ValueCondition(eventName, ComparisonOperator.EQ, threshold)
}

fun groupTotal(eventNames: List<String>): GroupTotalHelper = GroupTotalHelper(eventNames)

@JvmName("groupTotalOfKeys")
fun groupTotal(events: List<EventKey>): GroupTotalHelper = GroupTotalHelper(events.map { it.name })

class GroupTotalHelper(private val eventNames: List<String>) {
    infix fun gte(threshold: Int): Condition = GroupTotalCondition(eventNames, ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Int): Condition = GroupTotalCondition(eventNames, ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Int): Condition = GroupTotalCondition(eventNames, ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Int): Condition = GroupTotalCondition(eventNames, ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Int): Condition = GroupTotalCondition(eventNames, ComparisonOperator.EQ, threshold)
}

fun sequence(eventNames: List<String>): Condition = SequenceCondition(eventNames)

@JvmName("sequenceOfKeys")
fun sequence(events: List<EventKey>): Condition = SequenceCondition(events.map { it.name })

fun countInLast(eventName: String, days: Int): CountInLastHelper = CountInLastHelper(eventName, days)
fun countInLast(event: EventKey, days: Int): CountInLastHelper = countInLast(event.name, days)

class CountInLastHelper(private val eventName: String, private val days: Int) {
    infix fun gte(threshold: Int): Condition = CountInLastCondition(eventName, days, ComparisonOperator.GTE, threshold)
    infix fun gt(threshold: Int): Condition = CountInLastCondition(eventName, days, ComparisonOperator.GT, threshold)
    infix fun lte(threshold: Int): Condition = CountInLastCondition(eventName, days, ComparisonOperator.LTE, threshold)
    infix fun lt(threshold: Int): Condition = CountInLastCondition(eventName, days, ComparisonOperator.LT, threshold)
    infix fun eq(threshold: Int): Condition = CountInLastCondition(eventName, days, ComparisonOperator.EQ, threshold)
}
