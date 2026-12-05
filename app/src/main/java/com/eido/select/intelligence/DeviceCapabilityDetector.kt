/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide device capability detector for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.ModelDescriptor
import kotlinx.serialization.Serializable

/**
 * Observed device resources and backend support; these estimates are not inference benchmarks.
 */
@Serializable data class DeviceCapabilities(
    val abis: List<String>,
    val sdk: Int,
    val totalMemory: Long,
    val availableMemory: Long,
    val availableStorage: Long,
    val thermalStatus: Int,
    val powerSave: Boolean,
    val gpuValidated: Boolean = false,
    val npuValidated: Boolean = false
)

/**
 * Reads local device resource constraints before admitting native model initialization.
 */
class DeviceCapabilityDetector(private val context: Context) {

    /**
     * Samples device memory and storage capabilities for local model admission.
     */
    fun detect(): DeviceCapabilities {
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        val power = context.getSystemService(PowerManager::class.java)
        return DeviceCapabilities(
            Build.SUPPORTED_ABIS.toList(),
            Build.VERSION.SDK_INT,
            memory.totalMem,
            memory.availMem,
            context.filesDir.usableSpace,
            power.currentThermalStatus,
            power.isPowerSaveMode
        )
    }

    /**
     * Rejects model loading when the observed device resources do not meet the configured reserve.
     */
    fun requireCapacity(model: ModelDescriptor) {
        val device = detect()
        check(device.abis.any { it == "arm64-v8a" || it == "x86_64" }) { "Unsupported ABI" }
        check(device.availableMemory >= model.recommendedMemory + IntelligenceLimits.MEMORY_RESERVE) {
            "Insufficient available memory"
        }
        check(device.thermalStatus < PowerManager.THERMAL_STATUS_SEVERE) { "Device too warm" }
    }
}
