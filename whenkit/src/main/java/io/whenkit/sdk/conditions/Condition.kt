/*
 * Condition.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 15.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.conditions

import io.whenkit.sdk.core.EvaluationContext

interface Condition {
    fun evaluate(context: EvaluationContext): Boolean
    val description: String
}
