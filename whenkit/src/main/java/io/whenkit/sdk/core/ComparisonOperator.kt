/*
 * ComparisonOperator.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.core

/** Comparison operators used in rule conditions. */
enum class ComparisonOperator(val symbol: String) {
    GTE(">="),
    GT(">"),
    LTE("<="),
    LT("<"),
    EQ("=="),
    NEQ("!=");

    fun <T : Comparable<T>> evaluate(lhs: T, rhs: T): Boolean = when (this) {
        GTE -> lhs >= rhs
        GT -> lhs > rhs
        LTE -> lhs <= rhs
        LT -> lhs < rhs
        EQ -> lhs == rhs
        NEQ -> lhs != rhs
    }
}
