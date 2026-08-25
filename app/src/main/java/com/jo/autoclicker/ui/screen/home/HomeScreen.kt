package com.jo.autoclicker.ui.screen.home

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.jo.autoclicker.R
import com.jo.autoclicker.domain.model.StopMode
import com.jo.autoclicker.domain.model.TargetMode
import com.jo.autoclicker.ui.components.PermissionStatusCard
import com.jo.autoclicker.ui.components.SliderControl
import com.jo.autoclicker.ui.components.SmokedCard
import com.jo.autoclicker.service.BatteryFullAlarmService
import com.jo.autoclicker.service.OverlayService
import com.jo.autoclicker.util.showToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToProfiles: () -> Unit,
    onNavigateToVolumeLock: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTargetManagement: () -> Unit,
    onNavigateToPermissionGuide: () -> Unit
) {
    val context = LocalContext.current
    val permissionStatus by viewModel.permissionStatus.collectAsState()
    val activeProfileWithTargets by viewModel.activeProfile.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()
    val isServiceRunning by viewModel.isServiceRunning.collectAsState()
    val batteryFullAlarmEnabled by viewModel.batteryFullAlarmEnabled.collectAsState()

    var showProfileDropdown by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkPermissions(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Permission Status Cards
            if (!permissionStatus.isAccessibilityEnabled) {
                PermissionStatusCard(
                    title = stringResource(R.string.accessibility_permission),
                    description = stringResource(R.string.accessibility_permission_desc),
                    isGranted = false,
                    onGrantClick = onNavigateToPermissionGuide
                )
            }

            if (!permissionStatus.isOverlayGranted) {
                PermissionStatusCard(
                    title = stringResource(R.string.overlay_permission),
                    description = stringResource(R.string.overlay_permission_desc),
                    isGranted = false,
                    onGrantClick = onNavigateToPermissionGuide
                )
            }

            if (!permissionStatus.isNotificationGranted) {
                PermissionStatusCard(
                    title = stringResource(R.string.notification_permission),
                    description = stringResource(R.string.notification_permission_desc),
                    isGranted = false,
                    onGrantClick = onNavigateToPermissionGuide
                )
            }

            // Main feature shortcuts
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeFeatureButton(
                        title = stringResource(R.string.profiles),
                        subtitle = stringResource(R.string.profiles_saved, allProfiles.size),
                        icon = Icons.AutoMirrored.Filled.List,
                        onClick = onNavigateToProfiles,
                        modifier = Modifier.weight(1f)
                    )
                    HomeFeatureButton(
                        title = stringResource(R.string.volume_lock),
                        subtitle = stringResource(R.string.audio_guard),
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        onClick = onNavigateToVolumeLock,
                        modifier = Modifier.weight(1f)
                    )
                }

                SmokedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BatteryFull,
                                contentDescription = stringResource(R.string.battery_full_alarm),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(stringResource(R.string.battery_full_alarm), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (batteryFullAlarmEnabled) stringResource(R.string.battery_monitoring_100) else stringResource(R.string.battery_alert_100),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = batteryFullAlarmEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !permissionStatus.isNotificationGranted) {
                                    context.showToast(context.getString(R.string.notification_permission_required))
                                    onNavigateToPermissionGuide()
                                    return@Switch
                                }

                                viewModel.setBatteryFullAlarmEnabled(enabled)
                                if (enabled) {
                                    val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                                        context.registerReceiver(null, filter)
                                    }
                                    val chargePlug = batteryStatus?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
                                    val isPlugged = chargePlug == BatteryManager.BATTERY_PLUGGED_USB || 
                                                    chargePlug == BatteryManager.BATTERY_PLUGGED_AC || 
                                                    chargePlug == BatteryManager.BATTERY_PLUGGED_WIRELESS

                                    if (isPlugged) {
                                        BatteryFullAlarmService.start(context)
                                        context.showToast(context.getString(R.string.battery_full_alarm_enabled_toast))
                                    } else {
                                        context.showToast(context.getString(R.string.battery_alarm_will_activate_on_charge))
                                    }
                                } else {
                                    BatteryFullAlarmService.stop(context)
                                    context.showToast(context.getString(R.string.battery_full_alarm_disabled_toast))
                                }
                            }
                        )
                    }
                }
            }

            // Active Profile Settings Card
            activeProfileWithTargets?.let { activeWithTargets ->
                val profile = activeWithTargets.profile
                SmokedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.active_profile),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Box {
                            IconButton(onClick = { showProfileDropdown = true }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = stringResource(R.string.switch_profile))
                            }
                            DropdownMenu(
                                expanded = showProfileDropdown,
                                onDismissRequest = { showProfileDropdown = false }
                            ) {
                                allProfiles.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item.name) },
                                        onClick = {
                                            viewModel.switchProfile(item.id)
                                            showProfileDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Target Mode Selector
                    Text(stringResource(R.string.target_mode), style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = profile.mode == TargetMode.SINGLE,
                            onClick = {
                                viewModel.updateProfileSettings(profile.copy(mode = TargetMode.SINGLE))
                            },
                            label = { Text(stringResource(R.string.single_target)) }
                        )
                        FilterChip(
                            selected = profile.mode == TargetMode.MULTI,
                            onClick = {
                                viewModel.updateProfileSettings(profile.copy(mode = TargetMode.MULTI))
                            },
                            label = { Text(stringResource(R.string.multi_target)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Timing Sliders
                    SliderControl(
                        label = stringResource(R.string.click_delay),
                        value = profile.clickDelayMs.toFloat(),
                        onValueChange = {
                            viewModel.updateProfileSettings(profile.copy(clickDelayMs = it.toLong()))
                        },
                        valueRange = 100f..10000f,
                        valueDisplay = "${profile.clickDelayMs} ms"
                    )

                    SliderControl(
                        label = stringResource(R.string.swipe_delay),
                        value = profile.swipeDelayMs.toFloat(),
                        onValueChange = {
                            viewModel.updateProfileSettings(profile.copy(swipeDelayMs = it.toLong()))
                        },
                        valueRange = 100f..10000f,
                        valueDisplay = "${profile.swipeDelayMs} ms"
                    )

                    SliderControl(
                        label = stringResource(R.string.swipe_duration),
                        value = profile.swipeDurationMs.toFloat(),
                        onValueChange = {
                            viewModel.updateProfileSettings(profile.copy(swipeDurationMs = it.toLong()))
                        },
                        valueRange = 100f..3000f,
                        valueDisplay = "${profile.swipeDurationMs} ms"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stop Condition
                    Text(stringResource(R.string.stop_condition), style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = profile.stopMode == StopMode.INDEFINITE,
                            onClick = { viewModel.updateProfileSettings(profile.copy(stopMode = StopMode.INDEFINITE)) },
                            label = { Text(stringResource(R.string.indefinite)) }
                        )
                        FilterChip(
                            selected = profile.stopMode == StopMode.CYCLE_COUNT,
                            onClick = { viewModel.updateProfileSettings(profile.copy(stopMode = StopMode.CYCLE_COUNT)) },
                            label = { Text(stringResource(R.string.cycles)) }
                        )
                        FilterChip(
                            selected = profile.stopMode == StopMode.TIMER,
                            onClick = { viewModel.updateProfileSettings(profile.copy(stopMode = StopMode.TIMER)) },
                            label = { Text(stringResource(R.string.timer)) }
                        )
                    }

                    if (profile.stopMode == StopMode.CYCLE_COUNT) {
                        SliderControl(
                            label = stringResource(R.string.stop_cycles),
                            value = profile.stopCycles.toFloat(),
                            onValueChange = { viewModel.updateProfileSettings(profile.copy(stopCycles = it.toInt())) },
                            valueRange = 1f..100f,
                            valueDisplay = "${profile.stopCycles} cycles"
                        )
                    }

                    if (profile.stopMode == StopMode.TIMER) {
                        SliderControl(
                            label = stringResource(R.string.stop_time),
                            value = profile.stopTimeMinutes.toFloat(),
                            onValueChange = { viewModel.updateProfileSettings(profile.copy(stopTimeMinutes = it.toInt())) },
                            valueRange = 1f..60f,
                            valueDisplay = "${profile.stopTimeMinutes} minutes"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onNavigateToTargetManagement,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.manage_touch_targets))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.manage_touch_targets_count, activeWithTargets.clickTargets.size + activeWithTargets.swipeTargets.size))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Start/Stop Button
            val allGranted = permissionStatus.isAccessibilityEnabled && permissionStatus.isOverlayGranted
            Button(
                onClick = {
                    if (!allGranted && !isServiceRunning) {
                        context.showToast(context.getString(R.string.all_permissions_required_toast))
                        return@Button
                    }
                    try {
                        val intent = Intent(context, OverlayService::class.java).apply {
                            action = if (isServiceRunning) "STOP_OVERLAY" else "START_OVERLAY"
                        }
                        if (isServiceRunning) {
                            context.startService(intent)
                            context.showToast(context.getString(R.string.overlay_panel_stopped_toast))
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(intent)
                            } else {
                                context.startService(intent)
                            }
                            context.showToast(context.getString(R.string.overlay_panel_started_toast))
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        context.showToast(context.getString(R.string.error_with_message, e.message ?: ""))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isServiceRunning) MaterialTheme.colorScheme.error 
                                     else if (allGranted) MaterialTheme.colorScheme.primary 
                                     else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = if (isServiceRunning) Icons.Default.Stop else Icons.Default.PlayArrow, 
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isServiceRunning) stringResource(R.string.floating_controls_stop) else stringResource(R.string.floating_controls_start),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun HomeFeatureButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = title)
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.Start) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, style = MaterialTheme.typography.labelSmall)
        }
    }
}
