/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide device authentication for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.eido.select.R

object DeviceAuthentication {
    private const val METHODS =
        BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    fun available(activity: FragmentActivity) = BiometricManager.from(activity).canAuthenticate(METHODS) == BiometricManager.BIOMETRIC_SUCCESS
    fun authenticate(activity: FragmentActivity, result: (Boolean) -> Unit) {
        if (!available(activity)) {
            result(false)
            return
        }
        val prompt =
            BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(authentication: BiometricPrompt.AuthenticationResult) {
                        result(true)
                    }
                    override fun onAuthenticationError(code: Int, message: CharSequence) {
                        result(false)
                    }
                }
            )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder().setTitle(
                activity.getString(R.string.unlock)
            ).setAllowedAuthenticators(METHODS).build()
        )
    }
}
