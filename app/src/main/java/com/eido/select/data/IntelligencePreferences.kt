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
    suspend fun setAutoLoad(value: Boolean) {
        context.settingsStore.edit { it[autoLoadKey] = value }
    }
    suspend fun notificationAsked(): Boolean = context.settingsStore.data.first()[notificationAskedKey] ?: false
    suspend fun markNotificationAsked() {
        context.settingsStore.edit { it[notificationAskedKey] = true }
    }
}
