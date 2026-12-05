/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide eido application for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point that initializes the Hilt dependency graph.
 */
@HiltAndroidApp
class EidoApplication : Application()
