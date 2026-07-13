# WhenKit Android

**Smart engagement timing SDK for Android.**

WhenKit tracks user behavior, evaluates rules you define, and tells you the right moment to engage your users. It doesn't show any UI or take any action — it calls your callback, you decide what to do.

- No backend required
- No API key required
- Completely offline
- Free and open source
- Lightweight — zero network calls

> **iOS version:** [WhenKit](https://github.com/cinaryusufiu/WhenKit)

## Requirements

| Platform | Minimum Version |
|----------|----------------|
| Android | API 21 (Android 5.0 Lollipop)+ |
| Kotlin | 1.8+ |

---

## How It Works

```
Your app                          WhenKit                        Your code
   |                                 |                              |
   |-- trigger("purchase") --------->|                              |
   |                                 |-- count it                   |
   |                                 |-- check all rules            |
   |                                 |-- conditions met?            |
   |                                 |       YES                    |
   |                                 |-- onRuleTriggered() -------->|
   |                                 |                              |-- show rating
   |                                 |                              |-- show offer
   |                                 |                              |-- do anything
```

SDK does NOT show any UI, does NOT open any URL, does NOT call any API. It only fires your callback. You decide what to do.

---

## Installation

### Gradle (via JitPack)

Add JitPack repository to your project-level `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Then add the dependency in your module-level `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.cinaryusufiu:WhenKit-Android:1.0.0")
}
```

---

## Step 1: Initialize the SDK

Call this once in your `Application.onCreate()`:

```kotlin
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.WhenKitConfig

// Default configuration
WhenKit.initialize(this)

// With options
WhenKit.initialize(this, WhenKitConfig(
    isDebugEnabled = true,          // Print debug logs to Logcat (default: false)
    sessionTimeoutMinutes = 30,     // Minutes in background before new session (default: 30)
    autoScreenTracking = false      // Auto-track screen views via ActivityLifecycleCallbacks (default: false)
))
```

---

## Step 2: Define Rules

```kotlin
WhenKit.addRule("happy_buyer") {
    whenever(count("purchase_completed") gte 2)    // purchased at least 2 times
    whenever(count("order_delivered") gte 1)        // at least 1 delivery
    whenever(never(EventKey.CRASH))                 // never crashed
    whenever(sessionCount() gte 5)                  // at least 5 sessions
    cooldownMonths(6)                               // don't re-trigger for 6 months
}
```

---

## Step 3: Set Your Callback

```kotlin
WhenKit.onRuleTriggered { ruleName, info ->
    when (ruleName) {
        "happy_buyer" -> {
            val manager = ReviewManagerFactory.create(context)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    manager.launchReviewFlow(activity, task.result)
                }
            }
        }
        "power_user" -> showPremiumOffer()
        "ask_feedback" -> showFeedbackForm()
    }
}
```

---

## Step 4: Trigger Events

```kotlin
import io.whenkit.sdk.core.EventKey

// System events — use EventKey constants:
WhenKit.trigger(EventKey.APP_OPEN)
WhenKit.trigger(EventKey.CRASH)

// Custom events — strings work too:
WhenKit.trigger("purchase_completed")
WhenKit.trigger("purchase_completed", value = 149.90)
WhenKit.trigger("checkout", metadata = mapOf("currency" to "USD"))
```

### EventKey

`EventKey` is an inline value class that provides named constants for system events while still accepting any string for custom events.

```kotlin
// These are equivalent:
WhenKit.trigger(EventKey.APP_OPEN)
WhenKit.trigger(EventKey("app_open"))
WhenKit.trigger("app_open")
```

Built-in constants: `EventKey.APP_INSTALL`, `APP_UPDATE`, `APP_OPEN`, `SESSION_START`, `SESSION_END`, `APP_BACKGROUND`, `APP_FOREGROUND`, `CRASH`, `SCREEN_VIEW`.

Both `String` and `EventKey` overloads exist — use whichever is convenient.

---

## Automatic Events

WhenKit automatically tracks these events — no code needed:

| Event | When It Fires |
|-------|--------------|
| `app_install` | First launch ever |
| `app_update` | App version changed |
| `app_open` | Every launch |
| `session_start` | New session begins |
| `session_end` | Session ends |
| `app_background` | App enters background |
| `app_foreground` | App returns to foreground |
| `crash` | Previous session crashed (detected via `UncaughtExceptionHandler`) |
| `screen_view` | Screen appeared (if `autoScreenTracking` is enabled, or if you manually call `trackScreen()`) |

---

## All Condition Types

```kotlin
// count — event occurred N times
whenever(count("purchase") gte 2)
whenever(count("login") eq 1)
whenever(count("error") lt 3)

// never — event never occurred
whenever(never("crash"))
whenever(never(EventKey.CRASH))

// sessionCount — number of sessions
whenever(sessionCount() gte 5)

// score — engagement score
whenever(score() gte 50.0)

// value — event value check
whenever(value("purchase") gte 100.0)

// countInLast — count within time window
whenever(countInLast("purchase", 7) gte 1)         // last 7 days

// sequence — events in order
whenever(sequence(listOf("signup", "profile_setup", "first_purchase")))

// groupTotal — sum of multiple events
whenever(groupTotal(listOf("buy", "sell", "trade")) gte 10)

// or — at least one must be met
or(count("purchase") gte 3, score() gte 100.0)

// and — all must be met
and(count("feature_used") gte 20, sessionCount() gte 10)

// not — negate
not(count("crash") gte 1)
```

### Operators

Every condition supports: `gte` (>=), `gt` (>), `lte` (<=), `lt` (<), `eq` (==)

---

## Cooldown

```kotlin
cooldown(days = 7)              // 7 days
cooldownHours(12)               // 12 hours
cooldownMinutes(30)             // 30 minutes
cooldownWeeks(2)                // 2 weeks
cooldownMonths(6)               // 6 months
cooldownMs(7200000)             // custom milliseconds
```

Cooldown state is persisted — it survives app restarts.

---

## Engagement Score

```kotlin
WhenKit.setScoreWeight("purchase", 10.0)
WhenKit.setScoreWeight("view", 1.0)
WhenKit.setScoreWeight("share", 5.0)
```

Events without an explicit weight use a default weight of `1.0`.

---

## Query State

```kotlin
WhenKit.eventCount("purchase")    // Int — event count
WhenKit.totalSessions             // Int — total sessions
WhenKit.daysSinceInstall          // Int — days since install
WhenKit.currentScore              // Double — engagement score
WhenKit.hasCrashed                // Boolean — has app crashed
```

---

## User Identification

Optionally tag events with a user ID. This is stored locally — it does NOT send any data anywhere.

```kotlin
WhenKit.identify("user_42")
WhenKit.setUserAttribute("plan", "premium")
```

---

## Screen Tracking

### Manual

```kotlin
WhenKit.trackScreen("ProductDetail")
WhenKit.trackScreen("Checkout", metadata = mapOf("step" to "payment"))
```

### Automatic

```kotlin
WhenKit.initialize(this, WhenKitConfig(autoScreenTracking = true))
```

Uses `ActivityLifecycleCallbacks` to track `onActivityResumed`. System activities (`androidx.*`, `com.google.*`, `com.android.*`) are automatically filtered out. The "Activity" suffix is stripped from class names.

---

## Server Time Synchronization

By default, WhenKit uses the device clock for timestamps and cooldown calculations. If you need to protect against users manipulating their device time, sync with your server:

```kotlin
// In your API response handler, pass the server's timestamp to WhenKit:
val serverTimeMs: Long = /* timestamp from your backend */
WhenKit.syncTime(serverTimeMs)
```

After calling `syncTime()`, all timestamps and cooldown checks will use the server-adjusted time. If you don't call `syncTime()`, the SDK gracefully falls back to the device clock.

---

## Debug Mode

```kotlin
WhenKit.initialize(this, WhenKitConfig(isDebugEnabled = true))
```

```
[WhenKit][INFO]  WhenKit initialized (v1.0.0)
[WhenKit][INFO]  First install detected: v2.1.0
[WhenKit][INFO]  Session #7 started
[WhenKit][DEBUG] Trigger: purchase_completed, value: 149.9
[WhenKit][DEBUG] Rule 'happy_buyer' is in cooldown, skipping
[WhenKit][DEBUG] Trigger: order_delivered
[WhenKit][INFO]  Rule 'happy_buyer' triggered!
```

---

## Real-World Rule Examples

```kotlin
// Rating prompt every 6 months
WhenKit.addRule("ask_rating") {
    whenever(count("purchase_completed") gte 2)
    whenever(count("order_delivered") gte 1)
    whenever(never(EventKey.CRASH))
    whenever(sessionCount() gte 5)
    cooldownMonths(6)
}

// Premium offer: high score OR big spender
WhenKit.addRule("premium_offer") {
    or(score() gte 100.0, value("purchase") gte 200.0)
    whenever(never("premium_purchased"))
    cooldownWeeks(2)
}

// Feedback after onboarding
WhenKit.addRule("ask_feedback") {
    whenever(sequence(listOf("signup", "profile_setup", "first_action")))
    whenever(never(EventKey.CRASH))
    cooldownMonths(3)
}

// Power user
WhenKit.addRule("power_user") {
    and(count("feature_used") gte 20, sessionCount() gte 10)
    not(count("crash") gte 1)
    cooldownWeeks(2)
}
```

---

## Reset

```kotlin
WhenKit.reset()
```

---

## Architecture

```
whenkit/src/main/java/io/whenkit/sdk/
├── WhenKit.kt              # Main facade
├── WhenKitConfig.kt        # Configuration
├── core/                   # EventKey, Rule, RuleBuilder, TriggerStore, CooldownManager
├── conditions/             # 11 condition types
├── tracking/               # CrashDetector, SessionManager, LifecycleTracker, ScreenTracker
├── storage/                # SharedPreferences
├── score/                  # Weighted score engine
└── debug/                  # Logcat logger
```

## Thread Safety

- `trigger()` and `addRule()` are safe to call from any thread.
- The `onRuleTriggered` callback is invoked on the **same thread** that called `trigger()`.
- Internal state is protected by synchronized blocks.

## Storage

- Uses `SharedPreferences`.
- All data is stored locally on the device. Nothing is sent anywhere.
- Event history is automatically pruned at 1000 events to prevent unbounded growth.

---

## License

MIT
