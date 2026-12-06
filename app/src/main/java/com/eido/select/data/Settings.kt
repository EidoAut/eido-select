/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide settings for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.settingsStore by preferencesDataStore("privacy")

/**
 * App-private preferences with separate local and external assistant consent; never stores model
 * weights.
 */
@Singleton
class Settings @Inject constructor(@ApplicationContext private val context: Context) {
    val intelligence = IntelligencePreferences(context)
    val demoProfiles = DemoProfiles(context)
    private val lockKey = booleanPreferencesKey("app_lock")
    val appLock = context.settingsStore.data.map { it[lockKey] ?: false }.distinctUntilChanged()

    /**
     * Persists the optional UI lock preference.
     */
    suspend fun setAppLock(value: Boolean) {
        context.settingsStore.edit { it[lockKey] = value }
    }
    private val consentKey = booleanPreferencesKey("assistant_consent")
    private val demoKey = booleanPreferencesKey("demo_mode")
    private val localConsentKey = booleanPreferencesKey("local_intelligence_consent")
    private val historyKey = booleanPreferencesKey("local_intelligence_history")
    val localHistory = context.settingsStore.data.map { it[historyKey] ?: false }.distinctUntilChanged()

    /**
     * Reads whether local conversation persistence is enabled.
     */
    suspend fun rememberHistory() = localHistory.first()

    /**
     * Persists the optional conversation retention preference.
     */
    suspend fun setRememberHistory(value: Boolean) {
        context.settingsStore.edit { it[historyKey] = value }
    }
    val localConsent = context.settingsStore.data.map { it[localConsentKey] ?: false }.distinctUntilChanged()

    /**
     * Reads current local-assistant authorization independently of external consent.
     */
    suspend fun localConsented() = localConsent.first()

    /**
     * Persists local-assistant authorization for subsequent boundary checks.
     */
    suspend fun setLocalConsent(value: Boolean) {
        context.settingsStore.edit { it[localConsentKey] = value }
    }
    val consent = context.settingsStore.data.map { it[consentKey] ?: false }.distinctUntilChanged()
    val demo = context.settingsStore.data.map { it[demoKey] ?: false }.distinctUntilChanged()

    /**
     * Reads current external-assistant permission.
     */
    suspend fun consented() = consent.first()

    /**
     * Reads the selected real or synthetic storage mode.
     */
    suspend fun demoMode() = demo.first()

    /**
     * Persists external-assistant authorization and synchronizes discoverability.
     */
    suspend fun setConsent(value: Boolean) {
        context.settingsStore.edit { it[consentKey] = value }
    }

    /**
     * Persists the requested real/demo storage selection.
     */
    suspend fun setDemo(value: Boolean) {
        context.settingsStore.edit { it[demoKey] = value }
    }
}
