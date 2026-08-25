package com.jo.autoclicker.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.jo.autoclicker.MainActivity

class BatteryFullAlarmService : Service() {

    private val TAG = "BatteryFullAlarmService"
    private var mediaPlayer: MediaPlayer? = null
    private var isAlarming = false
    private var silencedUntilRechargeCycleEnds = false
    private var lastNotificationText: String? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
                handleBatteryChanged(intent)
            }
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 3003
        private const val CHANNEL_ID = "battery_full_alarm_channel_v2"
        private const val ACTION_SILENCE_ALARM = "com.jo.autoclicker.action.SILENCE_BATTERY_FULL_ALARM"

        fun start(context: Context) {
            val intent = Intent(context, BatteryFullAlarmService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BatteryFullAlarmService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        createNotificationChannel()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID, 
                buildNotification("Monitoring battery level"),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification("Monitoring battery level"))
        }
        lastNotificationText = "Monitoring battery level"

        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let {
            handleBatteryChanged(it)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SILENCE_ALARM -> {
                silencedUntilRechargeCycleEnds = true
                stopAlarm()
                updateNotification("Alarm silenced until the next charge cycle")
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {}
        stopAlarm()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun handleBatteryChanged(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        
        if (level < 0 || scale <= 0) return

        val percent = (level * 100) / scale
        val isPluggedIn = plugged != 0
        
        Log.d(TAG, "Battery level: $percent%, status: $status, plugged: $plugged")

        // Alarm condition: 100% AND plugged in
        // We use isPluggedIn because some devices stop "charging" but stay at 100%
        if (!isPluggedIn) {
            Log.d(TAG, "Device unplugged, stopping service")
            stopAlarm()
            stopSelf()
            return
        }

        if (percent < 100) {
            if (isAlarming) {
                Log.d(TAG, "Stopping alarm: percent < 100")
                stopAlarm()
                updateNotification("Monitoring battery level")
            }
            silencedUntilRechargeCycleEnds = false
            return
        }

        if (!silencedUntilRechargeCycleEnds) {
            Log.d(TAG, "Triggering alarm: 100% and plugged in")
            val wasAlarming = isAlarming
            startAlarm()
            if (!wasAlarming) {
                updateNotification("Battery full: 100%")
            }
        }
    }

    private fun startAlarm() {
        if (isAlarming) return

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@BatteryFullAlarmService, alarmUri)
                isLooping = true
                prepare()
                start()
            }
            isAlarming = true
        } catch (e: Exception) {
            mediaPlayer?.release()
            mediaPlayer = null
            isAlarming = false
        }
    }

    private fun stopAlarm() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
            } catch (e: Exception) {}
            it.release()
        }
        mediaPlayer = null
        isAlarming = false
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Battery Full Alarm",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Alerts when the battery reaches 100% while charging"
                setSound(null, null)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(text: String) {
        if (text == lastNotificationText) return
        lastNotificationText = text
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val silenceIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, BatteryFullAlarmService::class.java).apply { action = ACTION_SILENCE_ALARM },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Battery Full Alarm")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addAction(android.R.drawable.ic_lock_silent_mode, "Silence", silenceIntent)
            .build()
    }
}
