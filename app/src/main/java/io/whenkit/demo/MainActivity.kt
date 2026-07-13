/*
 * MainActivity.kt
 * WhenKit Demo
 *
 * Created by Yusuf Cinar on 13.07.2026.
 * Copyright © 2026 Yusuf Cinar. All rights reserved.
 */

package io.whenkit.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.whenkit.sdk.WhenKit
import io.whenkit.sdk.core.count
import io.whenkit.sdk.core.never
import io.whenkit.sdk.core.score
import io.whenkit.sdk.core.sessionCount

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DemoScreen()
            }
        }
    }
}

@Composable
fun DemoScreen() {
    val eventLog = remember { mutableStateListOf<String>() }
    val triggeredRules = remember { mutableStateListOf<String>() }

    var viewCount by remember { mutableIntStateOf(0) }
    var addToCartCount by remember { mutableIntStateOf(0) }
    var purchaseCount by remember { mutableIntStateOf(0) }
    var currentScore by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(Unit) {
        WhenKit.setScoreWeight("view_product", 1.0)
        WhenKit.setScoreWeight("add_to_cart", 5.0)
        WhenKit.setScoreWeight("purchase", 10.0)

        WhenKit.addRule("happy_buyer") {
            whenever(count("purchase") gte 2)
            whenever(never("crash"))
            cooldownMonths(6)
        }

        WhenKit.addRule("cart_master") {
            whenever(count("add_to_cart") gte 5)
            whenever(score() gte 20.0)
            cooldown(30)
        }

        WhenKit.addRule("window_shopper") {
            whenever(count("view_product") gte 10)
            whenever(count("purchase") eq 0)
            cooldown(7)
        }

        WhenKit.addRule("first_purchase") {
            whenever(count("purchase") gte 1)
            whenever(sessionCount() gte 1)
            cooldownMonths(12)
        }

        WhenKit.onRuleTriggered { name, info ->
            triggeredRules.add("$name (score: ${String.format("%.1f", info.score)})")
            eventLog.add(0, "RULE: $name triggered!")
        }
    }

    fun refreshState() {
        viewCount = WhenKit.eventCount("view_product")
        addToCartCount = WhenKit.eventCount("add_to_cart")
        purchaseCount = WhenKit.eventCount("purchase")
        currentScore = WhenKit.currentScore
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "WhenKit Demo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // State display
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Live State", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StateChip("Views", viewCount)
                    StateChip("Cart", addToCartCount)
                    StateChip("Purchases", purchaseCount)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Score: ${String.format("%.1f", currentScore)}", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    WhenKit.trigger("view_product")
                    eventLog.add(0, "view_product")
                    refreshState()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("View")
            }
            Button(
                onClick = {
                    WhenKit.trigger("add_to_cart")
                    eventLog.add(0, "add_to_cart")
                    refreshState()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("Add to Cart")
            }
            Button(
                onClick = {
                    WhenKit.trigger("purchase", value = 29.99)
                    eventLog.add(0, "purchase ($29.99)")
                    refreshState()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) {
                Text("Buy")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Reset button
        OutlinedButton(
            onClick = {
                WhenKit.reset()
                eventLog.clear()
                triggeredRules.clear()
                viewCount = 0
                addToCartCount = 0
                purchaseCount = 0
                currentScore = 0.0
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Triggered rules
        if (triggeredRules.isNotEmpty()) {
            Text("Triggered Rules", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            triggeredRules.forEach { rule ->
                Text(
                    text = rule,
                    fontSize = 13.sp,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Event log
        Text("Event Log", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(eventLog) { entry ->
                val isRule = entry.startsWith("RULE:")
                Text(
                    text = entry,
                    fontSize = 12.sp,
                    color = if (isRule) Color(0xFFE91E63) else Color.Gray,
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun StateChip(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$value", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}
