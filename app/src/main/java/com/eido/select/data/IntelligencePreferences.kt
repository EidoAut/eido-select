/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence preferences for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Opt-out automatic loading and one-time notification permission education. */
class IntelligencePreferences(private val context: Context) {
    private val autoLoadKey = booleanPreferencesKey("local_intelligence_auto_load")
    private val notificationAskedKey = booleanPreferencesKey("intelligence_notification_requested")
    val autoLoad = context.settingsStore.data.map { it[autoLoadKey] ?: true }.distinctUntilChanged()

    /**
     * Persists whether already installed local intelligence should load automatically.
     */
    suspend fun setAutoLoad(value: Boolean) {
        context.settingsStore.edit { it[autoLoadKey] = value }
    }

    /**
     * Reads whether the notification permission prompt was previously presented.
     */
    suspend fun notificationAsked(): Boolean = context.settingsStore.data.first()[notificationAskedKey] ?: false

    /**
     * Records notification-prompt presentation without granting platform permission.
     */
    suspend fun markNotificationAsked() {
        context.settingsStore.edit { it[notificationAskedKey] = true }
    }
}
