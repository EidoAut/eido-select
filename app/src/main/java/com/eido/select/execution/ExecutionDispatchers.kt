/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Supply execution contexts at IO boundaries.
 * Responsibility: Keep dispatcher selection explicit and replaceable in tests.
 */

package com.eido.select.execution

import kotlinx.coroutines.CoroutineDispatcher

/** Execution contexts supplied by the composition root; the domain owns no Android dispatcher. */
data class ExecutionDispatchers(val io: CoroutineDispatcher)
