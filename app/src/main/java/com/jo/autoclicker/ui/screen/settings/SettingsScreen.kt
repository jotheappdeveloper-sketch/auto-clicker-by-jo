package com.jo.autoclicker.ui.screen.settings

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jo.autoclicker.R
import com.jo.autoclicker.service.BatteryFullAlarmService
import com.jo.autoclicker.ui.components.SmokedCard
import com.jo.autoclicker.util.AppLanguage
import com.jo.autoclicker.util.showToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    currentLanguageCode: String,
    onLanguageSelected: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToExportImport: () -> Unit
) {
    val context = LocalContext.current
    val emergencyStop by viewModel.emergencyStopEnabled.collectAsState()
    val stopOnLock by viewModel.stopOnLock.collectAsState()
    val batteryFullAlarmEnabled by viewModel.batteryFullAlarmEnabled.collectAsState()
    val markersVisible by viewModel.markersVisible.collectAsState()
    val animationVisible by viewModel.animationVisible.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val currentLanguage = AppLanguage.get(currentLanguageCode)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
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
            Text(stringResource(R.string.general), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SmokedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = currentLanguage.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }

            // Safety Settings
            Text(stringResource(R.string.safety), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SmokedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.emergency_stop), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.emergency_stop_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = emergencyStop, onCheckedChange = { viewModel.setEmergencyStopEnabled(it) })
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.stop_on_device_lock), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.stop_on_device_lock_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = stopOnLock, onCheckedChange = { viewModel.setStopOnLock(it) })
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.battery_full_alarm), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.battery_full_alarm_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = batteryFullAlarmEnabled,
                        onCheckedChange = { enabled ->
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

            // Overlay Settings
            Text(stringResource(R.string.floating_controls_markers), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SmokedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.show_markers), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.show_markers_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = markersVisible, onCheckedChange = { viewModel.setMarkersVisible(it) })
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.pulsing_animations), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.pulsing_animations_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = animationVisible, onCheckedChange = { viewModel.setAnimationVisible(it) })
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        viewModel.resetOverlaySettings()
                        context.showToast(context.getString(R.string.fab_position_reset_toast))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.reset_floating_controls_position))
                }
            }

            // Backup & Data
            Text(stringResource(R.string.backup_data), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SmokedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToExportImport() }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.export_import_data), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.export_import_data_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.clear_all_app_data))
                }
            }

            // Legal & About
            Text(stringResource(R.string.about), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SmokedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToPrivacy() }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.privacy_policy), style = MaterialTheme.typography.titleMedium)
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.app_version_label), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.app_version, "1.0.0 (v1)"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text(stringResource(R.string.clear_all_data)) },
                text = { Text(stringResource(R.string.clear_all_data_confirmation)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.resetAllData()
                        context.showToast(context.getString(R.string.all_data_cleared_toast))
                        showResetDialog = false
                    }) {
                        Text(stringResource(R.string.delete_everything), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        if (showLanguageDialog) {
            LanguagePickerDialog(
                currentLanguageCode = currentLanguageCode,
                onDismiss = { showLanguageDialog = false },
                onLanguageSelected = { languageCode ->
                    onLanguageSelected(languageCode)
                    context.showToast(context.getString(R.string.language_changed_message))
                    showLanguageDialog = false
                }
            )
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    currentLanguageCode: String,
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    var selectedLanguageCode by remember(currentLanguageCode) {
        mutableStateOf(AppLanguage.normalize(currentLanguageCode))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.change_language)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                AppLanguage.supportedLanguages.forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLanguageCode = language.code }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedLanguageCode == language.code,
                            onClick = { selectedLanguageCode = language.code }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(language.nativeName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                language.englishName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onLanguageSelected(selectedLanguageCode) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
