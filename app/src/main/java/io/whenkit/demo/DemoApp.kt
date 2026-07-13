/*
 * DemoApp.kt
 * WhenKit Demo
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.demo

import android.app.Application
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.WhenKitConfig

class DemoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WhenKit.initialize(this, WhenKitConfig(isDebugEnabled = true))
    }
}
