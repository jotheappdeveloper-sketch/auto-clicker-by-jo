package com.jo.autoclicker.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.jo.autoclicker.MainActivity
import com.jo.autoclicker.domain.model.VolumeLockConfig
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class VolumeLockService : Service() {

    @Inject
    lateinit var volumeLockRepository: VolumeLockRepository

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var audioManager: AudioManager
    private var volumeObserver: ContentObserver? = null
    private var cachedConfigs: List<VolumeLockConfig> = emptyList()

    companion object {
        private const val NOTIFICATION_ID = 2002
        private const val CHANNEL_ID = "volume_lock_service_channel"
        var isServiceRunning = false

        fun start(context: Context) {
            val intent = Intent(context, VolumeLockService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VolumeLockService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        
        createNotificationChannel()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID, 
                buildNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification())
        }

        registerVolumeObserver()

        serviceScope.launch {
            volumeLockRepository.getAllVolumeLockConfigsFlow().collect { configs ->
                cachedConfigs = configs
                // If a setting changed in the UI, apply it immediately
                enforceVolumeLocks()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_VOLUME_LOCK") {
            stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        unregisterVolumeObserver()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerVolumeObserver() {
        volumeObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                enforceVolumeLocks()
            }
        }
        contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            volumeObserver!!
        )
    }

    private fun unregisterVolumeObserver() {
        volumeObserver?.let {
            contentResolver.unregisterContentObserver(it)
        }
        volumeObserver = null
    }

    private fun enforceVolumeLocks() {
        val configs = cachedConfigs
        if (configs.none { it.isLocked }) return
        
        for (config in configs) {
            if (config.isLocked) {
                val streamConstant = config.streamType.streamConstant
                val currentVolume = audioManager.getStreamVolume(streamConstant)
                if (currentVolume != config.targetVolume) {
                    try {
                        audioManager.setStreamVolume(
                            streamConstant,
                            config.targetVolume,
                            0
                        )
                    } catch (e: SecurityException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Volume Lock Monitor"
            val descriptionText = "Ensures locked stream volumes remain at target levels"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val title = "Volume Lock Active"
        val text = "Monitoring and protecting locked audio stream levels"
        
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, VolumeLockService::class.java).apply {
            action = "STOP_VOLUME_LOCK"
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop Lock", stopPendingIntent)
            .build()
    }
}
