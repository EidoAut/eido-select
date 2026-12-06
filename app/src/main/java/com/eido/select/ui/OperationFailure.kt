/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide operation failure for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import com.eido.select.R

/** Safe diagnostic categories. Never retain prompts, records, native messages or filesystem paths. */
enum class OperationFailure(val message: Int) {
    INVALID_INPUT(R.string.failure_invalid_input),
    STORAGE(R.string.failure_storage),
    UNAVAILABLE(R.string.failure_unavailable),
    INTERNAL(R.string.failure_internal);

    /**
     * Shared constants and construction rules for OperationFailure; no per-instance mutable user
     * state.
     */
    companion object {

        /**
         * Maps expected failures to sanitized user-facing categories without exposing exception
         * contents.
         */
        fun from(failure: Exception): OperationFailure = when (failure) {
            is IllegalArgumentException -> INVALID_INPUT
            is java.io.IOException, is android.database.SQLException -> STORAGE
            is IllegalStateException, is SecurityException -> UNAVAILABLE
            else -> INTERNAL
        }
    }
}
