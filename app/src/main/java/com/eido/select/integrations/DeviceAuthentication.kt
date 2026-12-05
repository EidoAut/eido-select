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

/**
 * Platform biometric/device-credential adapter; successful authentication unlocks UI, not database
 * encryption.
 */
object DeviceAuthentication {
    private const val METHODS =
        BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL

    /**
     * Reports whether the supported biometric/device-credential methods are available.
     */
    fun available(activity: FragmentActivity): Boolean {
        val result = BiometricManager.from(activity).canAuthenticate(METHODS)

        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * Requests platform authentication and returns its result through the supplied callback.
     */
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

                    /**
                     * Reports platform-confirmed authentication without changing assistant consent.
                     */
                    override fun onAuthenticationSucceeded(authentication: BiometricPrompt.AuthenticationResult) {
                        result(true)
                    }

                    /**
                     * Reports unsuccessful authentication without inventing a successful result.
                     */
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
