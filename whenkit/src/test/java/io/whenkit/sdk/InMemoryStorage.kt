/*
 * InMemoryStorage.kt
 * WhenKit
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.sdk

import io.whenkit.sdk.storage.StorageProvider

class InMemoryStorage : StorageProvider {
    private val strings = mutableMapOf<String, String>()
    private val ints = mutableMapOf<String, Int>()
    private val longs = mutableMapOf<String, Long>()

    override fun putString(key: String, value: String) { strings[key] = value }
    override fun getString(key: String): String? = strings[key]
    override fun putInt(key: String, value: Int) { ints[key] = value }
    override fun getInt(key: String, default: Int): Int = ints[key] ?: default
    override fun putLong(key: String, value: Long) { longs[key] = value }
    override fun getLong(key: String, default: Long): Long = longs[key] ?: default

    override fun remove(key: String) {
        strings.remove(key)
        ints.remove(key)
        longs.remove(key)
    }

    fun clear() {
        strings.clear()
        ints.clear()
        longs.clear()
    }
}
