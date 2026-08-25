package com.jo.autoclicker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SystemEventsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var volumeLockRepository: VolumeLockRepository

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, "android.intent.action.QUICKBOOT_POWERON" -> {
                scope.launch {
                    try {
                        val batteryAlarmEnabled = preferencesRepository.batteryFullAlarmEnabled.first()
                        if (batteryAlarmEnabled) {
                            BatteryFullAlarmService.start(context)
                        }

                        val volumeConfigs = volumeLockRepository.getAllVolumeLockConfigs()
                        if (volumeConfigs.any { it.isLocked }) {
                            VolumeLockService.start(context)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            Intent.ACTION_POWER_CONNECTED -> {
                scope.launch {
                    try {
                        if (preferencesRepository.batteryFullAlarmEnabled.first()) {
                            BatteryFullAlarmService.start(context)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                BatteryFullAlarmService.stop(context)
                pendingResult.finish()
            }
            else -> pendingResult.finish()
        }
    }
}
