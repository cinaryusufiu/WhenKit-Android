/*
 * StorageProvider.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 14.06.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk.storage

interface StorageProvider {
    fun putString(key: String, value: String)
    fun getString(key: String): String?
    fun putInt(key: String, value: Int)
    fun getInt(key: String, default: Int = 0): Int
    fun putLong(key: String, value: Long)
    fun getLong(key: String, default: Long = 0L): Long
    fun remove(key: String)
}
