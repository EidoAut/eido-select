/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence background test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.os.Build
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.IntelligenceState
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** No model or real records: exercises the actual Android service and notification lifecycle. */
class IntelligenceBackgroundTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: completion notification survives activity recreation.
     */
    @Test fun completionNotificationSurvivesActivityRecreation() {
        assumeTrue(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentation.uiAutomation.grantRuntimePermission(
                context.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
        val session = compose.activity.intelligenceSession
        val model = session.model(compose.activity.defaultViewModelProviderFactory)
        val notifications = context.getSystemService(NotificationManager::class.java)
        notifications.cancelAll()
        compose.runOnUiThread { session.tasks.begin {} }
        compose.waitUntil(10000) {
            notifications.activeNotifications.any { it.notification.flags and Notification.FLAG_ONGOING_EVENT != 0 }
        }
        assertTrue(notifications.activeNotifications.any { it.notification.getLargeIcon() != null })
        compose.activityRule.scenario.recreate()
        assertSame(model, session.model(compose.activity.defaultViewModelProviderFactory))
        compose.runOnUiThread { session.tasks.finish(IntelligenceState.COMPLETED) }
        compose.waitUntil(10000) {
            notifications.activeNotifications.any {
                it.notification.extras.getString("android.text") == context.getString(R.string.ai_task_finished)
            }
        }
        compose.waitUntil(10000) {
            notifications.activeNotifications.none { it.notification.flags and Notification.FLAG_ONGOING_EVENT != 0 }
        }
        assertTrue(
            notifications.activeNotifications.none {
                it.notification.flags and Notification.FLAG_ONGOING_EVENT != 0
            }
        )
        notifications.cancelAll()
    }
}
