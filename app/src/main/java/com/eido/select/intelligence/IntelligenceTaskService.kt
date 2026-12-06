/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence task service for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.eido.select.R
import com.eido.select.domain.IntelligenceState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** User-started bounded local inference; never restarted after process death or device boot. */
@AndroidEntryPoint
class IntelligenceTaskService : Service() {
    @Inject lateinit var monitor: IntelligenceTaskMonitor
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observation: Job? = null
    private val notificationLogo by lazy {
        BitmapFactory.decodeResource(
            resources,
            R.drawable.eido_select_logo,
            BitmapFactory.Options().apply { inSampleSize = LOGO_SAMPLE }
        )
    }
    private val notifications: NotificationManager get() = getSystemService(NotificationManager::class.java)
    private var wakeLock: PowerManager.WakeLock? = null

    /**
     * Creates generic task channels and starts bounded foreground execution with a timed wake lock.
     */

    override fun onCreate() {
        super.onCreate()
        notifications.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                getString(R.string.ai_task_channel),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { lockscreenVisibility = Notification.VISIBILITY_PRIVATE }
        )
        notifications.createNotificationChannel(
            NotificationChannel(
                FINISHED_CHANNEL,
                getString(R.string.ai_result_channel),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { lockscreenVisibility = Notification.VISIBILITY_PRIVATE }
        )
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, RUNNING_ID, notification(IntelligenceState.INITIALIZING, true), type)
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "EidoSelect:LocalIntelligence").apply {
                acquire(IntelligenceTaskLimits.TIMEOUT_MILLIS)
            }
    }

    /**
     * Observes the current task and handles explicit cancellation without restarting after process
     * death.
     */

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) monitor.cancel()
        observation?.cancel()
        observation = scope.launch {
            monitor.state.collect { task ->
                if (task.active) {
                    if (canNotify()) notifications.notify(RUNNING_ID, notification(task.phase, true))
                } else {
                    complete(task, startId)
                }
            }
        }
        return START_NOT_STICKY
    }

    /**
     * Posts permitted terminal feedback and stops this service instance.
     */

    private fun complete(task: IntelligenceTaskStatus, startId: Int) {
        if (task.sequence > 0 && task.phase != IntelligenceState.CANCELLED && canNotify()) {
            notifications.notify(FINISHED_ID, notification(task.phase, false))
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelfResult(startId)
    }

    /**
     * Checks runtime notification permission on platforms that require it.
     */

    private fun canNotify(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Builds generic task feedback and an immutable explicit app-opening intent without contact
     * payloads.
     */

    private fun notification(phase: IntelligenceState, active: Boolean): Notification {
        val open = PendingIntent.getActivity(
            this,
            OPEN_REQUEST,
            checkNotNull(packageManager.getLaunchIntentForPackage(packageName))
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(OPEN_INTELLIGENCE, true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(this, if (active) CHANNEL else FINISHED_CHANNEL)
            .setLargeIcon(notificationLogo)
            .setSmallIcon(R.drawable.ic_eido).setContentTitle(getString(R.string.intelligence_title))
            .setContentText(
                getString(
                    if (active) {
                        phaseLabel(phase)
                    } else if (phase == IntelligenceState.ERROR) {
                        R.string.ai_task_failed
                    } else {
                        R.string.ai_task_finished
                    }
                )
            )
            .setContentIntent(open).setOngoing(active).setAutoCancel(!active)
            .setOnlyAlertOnce(active).setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        if (active) {
            val cancel = PendingIntent.getService(
                this,
                CANCEL_REQUEST,
                Intent(this, IntelligenceTaskService::class.java).setAction(ACTION_CANCEL),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setProgress(0, 0, true).addAction(0, getString(R.string.cancel), cancel)
        }
        return builder.build()
    }

    /**
     * Declines binding because this foreground service is controlled through explicit start intents.
     */

    override fun onBind(intent: Intent?): IBinder? = null

    /**
     * Releases observation, wake-lock and service-owned coroutine resources.
     */

    override fun onDestroy() {
        if (monitor.state.value.active) monitor.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        scope.cancel()
        super.onDestroy()
    }

    /**
     * Shared constants and construction rules for IntelligenceTaskService; no per-instance mutable
     * user state.
     */
    companion object {
        const val OPEN_INTELLIGENCE: String = "com.eido.select.OPEN_INTELLIGENCE"
        private const val LOGO_SAMPLE = 8
        private const val ACTION_CANCEL = "com.eido.select.CANCEL_INTELLIGENCE"
        private const val CHANNEL = "local_intelligence_tasks"
        private const val FINISHED_CHANNEL = "local_intelligence_results"
        private const val RUNNING_ID = 701
        private const val FINISHED_ID = 702
        private const val OPEN_REQUEST = 703
        private const val CANCEL_REQUEST = 704
    }
}

/**
 * Maps an observed intelligence phase to its localized notification label.
 */

internal fun phaseLabel(phase: IntelligenceState): Int = when (phase) {
    IntelligenceState.INITIALIZING -> R.string.intelligence_loading
    IntelligenceState.INTERPRETING -> R.string.intelligence_interpreting
    IntelligenceState.EXECUTING_TOOL -> R.string.intelligence_retrieving
    IntelligenceState.GENERATING -> R.string.ai_task_writing
    IntelligenceState.CANCELLED -> R.string.ai_task_cancelled
    IntelligenceState.ERROR -> R.string.ai_task_failed
    IntelligenceState.COMPLETED -> R.string.ai_task_finished
    IntelligenceState.IDLE -> R.string.intelligence_processing
}
