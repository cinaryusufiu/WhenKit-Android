/*
 * WhenKit.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 18.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import android.content.Context
import io.whenkit.sdk.conditions.Condition
import io.whenkit.sdk.core.*
import io.whenkit.sdk.core.EventKey
import io.whenkit.sdk.debug.WhenKitLogger
import io.whenkit.sdk.score.ScoreEngine
import io.whenkit.sdk.storage.SharedPrefsStorage
import io.whenkit.sdk.storage.StorageProvider
import io.whenkit.sdk.tracking.CrashDetector
import io.whenkit.sdk.tracking.LifecycleTracker
import io.whenkit.sdk.tracking.SessionManager

data class TriggerInfo(
    val ruleName: String,
    val conditionsSnapshot: Map<String, Int>,
    val timestamp: Long,
    val score: Double
)

/**
 * WhenKit SDK — completely offline, no backend, no API key.
 *
 * Call [initialize] before using any other method. Records trigger events,
 * evaluates rules, and fires the developer's callback when conditions are met.
 * The SDK does NOT take any action itself.
 *
 * **Thread safety**: [trigger] and [addRule] are safe to call from any thread.
 * The [onRuleTriggered] callback is invoked on the same thread that called [trigger].
 */
object WhenKit {
    private var config: WhenKitConfig? = null
    private var storage: StorageProvider? = null
    private var triggerStore: TriggerStore? = null
    private var cooldownManager: CooldownManager? = null
    private var scoreEngine: ScoreEngine? = null
    private var sessionManager: SessionManager? = null
    private var lifecycleTracker: LifecycleTracker? = null

    private val rules = mutableMapOf<String, Rule>()
    private val rulesLock = Any()
    private var userId: String? = null
    private var onRuleTriggeredCallback: ((String, TriggerInfo) -> Unit)? = null

    fun initialize(context: Context, config: WhenKitConfig = WhenKitConfig()) {
        this.config = config

        val storageProvider = SharedPrefsStorage(context.applicationContext)
        this.storage = storageProvider
        this.triggerStore = TriggerStore(storageProvider)
        this.cooldownManager = CooldownManager(storageProvider)
        this.scoreEngine = ScoreEngine()

        triggerStore?.incrementSession()

        WhenKitLogger.isEnabled = config.isDebugEnabled

        // Automatic tracking
        CrashDetector(storageProvider).start()
        sessionManager = SessionManager(storageProvider, config.sessionTimeoutMinutes.toLong() * 60 * 1000)
        sessionManager?.start()
        lifecycleTracker = LifecycleTracker(context.applicationContext, storageProvider)
        lifecycleTracker?.track()

        WhenKitLogger.info("WhenKit initialized (v${WhenKitVersion.CURRENT})")
    }

    fun identify(userId: String) {
        this.userId = userId
    }

    fun addRule(name: String, builder: RuleBuilder.() -> Unit) {
        val ruleBuilder = RuleBuilder()
        ruleBuilder.builder()
        val rule = ruleBuilder.build(name)
        synchronized(rulesLock) {
            rules[name] = rule
        }
    }

    fun onRuleTriggered(callback: (String, TriggerInfo) -> Unit) {
        onRuleTriggeredCallback = callback
    }

    fun trigger(eventName: String, value: Double? = null, metadata: Map<String, String>? = null) {
        val store = triggerStore ?: return

        val event = TriggerEvent(
            name = eventName,
            value = value,
            metadata = metadata,
            timestamp = System.currentTimeMillis(),
            userId = userId,
            platform = "android",
            sdkVersion = WhenKitVersion.CURRENT
        )

        store.record(event)
        WhenKitLogger.debug("Trigger: $eventName" + (value?.let { ", value: $it" } ?: ""))

        val context = buildContext(event)
        evaluateRules(context)
    }

    fun trigger(event: EventKey, value: Double? = null, metadata: Map<String, String>? = null) {
        trigger(event.name, value, metadata)
    }

    fun eventCount(name: String): Int = triggerStore?.countFor(name) ?: 0

    fun eventCount(event: EventKey): Int = eventCount(event.name)

    val totalSessions: Int get() = sessionManager?.totalSessions ?: triggerStore?.currentSessionCount() ?: 0

    val daysSinceInstall: Int get() = lifecycleTracker?.daysSinceInstall ?: 0

    val currentScore: Double get() {
        val counts = triggerStore?.allCounts() ?: return 0.0
        return scoreEngine?.computeScore(counts) ?: 0.0
    }

    val hasCrashed: Boolean get() = (triggerStore?.countFor(EventKey.CRASH.name) ?: 0) > 0

    fun setScoreWeight(eventName: String, weight: Double) {
        scoreEngine?.setWeight(eventName, weight)
    }

    fun setScoreWeight(event: EventKey, weight: Double) {
        setScoreWeight(event.name, weight)
    }

    fun reset() {
        triggerStore?.reset()
        synchronized(rulesLock) {
            rules.clear()
        }
    }

    private fun buildContext(currentEvent: TriggerEvent): EvaluationContext {
        val store = triggerStore ?: error("WhenKit not initialized. Call WhenKit.initialize() first.")
        val counts = store.allCounts()
        return EvaluationContext(
            counts = counts,
            events = store.allEvents(),
            sessionCount = totalSessions,
            score = scoreEngine?.computeScore(counts) ?: 0.0,
            currentEvent = currentEvent
        )
    }

    private fun evaluateRules(context: EvaluationContext) {
        val cm = cooldownManager ?: return
        val currentRules: Map<String, Rule>
        synchronized(rulesLock) {
            currentRules = rules.toMap()
        }
        for ((name, rule) in currentRules) {
            if (cm.isInCooldown(name)) continue
            if (rule.evaluate(context)) {
                WhenKitLogger.info("Rule '$name' triggered!")
                rule.cooldownMs?.let { cm.recordTrigger(name, it) }
                val info = TriggerInfo(name, context.counts, System.currentTimeMillis(), context.score)
                onRuleTriggeredCallback?.invoke(name, info)
            }
        }
    }
}
