package com.jo.autoclicker.ui.screen.volumelock

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jo.autoclicker.R
import com.jo.autoclicker.domain.model.AudioStreamType
import com.jo.autoclicker.domain.model.VolumeLockConfig
import com.jo.autoclicker.ui.components.SafetyBanner
import com.jo.autoclicker.ui.components.SliderControl
import com.jo.autoclicker.ui.components.SmokedCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeLockScreen(
    viewModel: VolumeLockViewModel,
    onNavigateBack: () -> Unit
) {
    val configs by viewModel.volumeLockConfigs.collectAsState()
    val currentVolumes by viewModel.currentVolumes.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshCurrentVolumes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.volume_lock)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshCurrentVolumes() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SafetyBanner(
                    message = stringResource(R.string.volume_lock_disclaimer)
                )
            }

            items(configs) { config ->
                val streamType = config.streamType
                val currentVol = currentVolumes[streamType] ?: 0
                val maxVol = viewModel.getStreamMaxVolume(streamType)

                VolumeLockRowCard(
                    config = config,
                    streamType = streamType,
                    currentVolume = currentVol,
                    maxVolume = maxVol,
                    onToggleLock = { isLocked ->
                        viewModel.toggleLock(streamType, isLocked, currentVol)
                    },
                    onVolumeChange = { volumeVal ->
                        viewModel.updateTargetVolume(streamType, volumeVal)
                    }
                )
            }
        }
    }
}

@Composable
fun VolumeLockRowCard(
    config: VolumeLockConfig,
    streamType: AudioStreamType,
    currentVolume: Int,
    maxVolume: Int,
    onToggleLock: (Boolean) -> Unit,
    onVolumeChange: (Int) -> Unit
) {
    val icon = when (streamType) {
        AudioStreamType.MUSIC -> Icons.Default.MusicNote
        AudioStreamType.RING -> Icons.Default.RingVolume
        AudioStreamType.NOTIFICATION -> Icons.Default.Notifications
        AudioStreamType.ALARM -> Icons.Default.Alarm
        AudioStreamType.SYSTEM -> Icons.Default.PhoneAndroid
        AudioStreamType.VOICE_CALL -> Icons.Default.Call
        AudioStreamType.BLUETOOTH_SCO -> Icons.Default.Bluetooth
    }

    val labelName = when (streamType) {
        AudioStreamType.MUSIC -> stringResource(R.string.media_music)
        AudioStreamType.RING -> stringResource(R.string.ring_volume)
        AudioStreamType.NOTIFICATION -> stringResource(R.string.notification_volume_short)
        AudioStreamType.ALARM -> stringResource(R.string.alarm_volume)
        AudioStreamType.SYSTEM -> stringResource(R.string.system_sounds)
        AudioStreamType.VOICE_CALL -> stringResource(R.string.voice_call)
        AudioStreamType.BLUETOOTH_SCO -> stringResource(R.string.bluetooth_volume)
    }

    SmokedCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = labelName, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = labelName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.volume_current_max, currentVolume, maxVolume),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (config.isLocked) stringResource(R.string.locked) else stringResource(R.string.unlocked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (config.isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = config.isLocked,
                        onCheckedChange = onToggleLock
                    )
                }
            }

            if (config.isLocked) {
                Spacer(modifier = Modifier.height(16.dp))
                SliderControl(
                    label = stringResource(R.string.lock_level),
                    value = config.targetVolume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..maxVolume.toFloat(),
                    valueDisplay = "${config.targetVolume}"
                )
            }
        }
    }
}
