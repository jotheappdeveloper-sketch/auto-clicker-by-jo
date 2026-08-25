package com.jo.autoclicker.ui.screen.permissions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jo.autoclicker.R
import com.jo.autoclicker.ui.components.SmokedCard
import com.jo.autoclicker.ui.theme.StatusActive
import com.jo.autoclicker.util.AccessibilityHelper
import com.jo.autoclicker.util.PermissionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionGuideScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAccessibilityGranted by remember { mutableStateOf(AccessibilityHelper.isAccessibilityServiceEnabled(context)) }
    var isOverlayGranted by remember { mutableStateOf(PermissionHelper.hasOverlayPermission(context)) }
    var isNotificationGranted by remember { mutableStateOf(PermissionHelper.hasNotificationPermission(context)) }

    fun refreshPermissionStatus() {
        isAccessibilityGranted = AccessibilityHelper.isAccessibilityServiceEnabled(context)
        isOverlayGranted = PermissionHelper.hasOverlayPermission(context)
        isNotificationGranted = PermissionHelper.hasNotificationPermission(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissionStatus()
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
                title = { Text(stringResource(R.string.grant_permissions)) },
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
            Text(
                text = stringResource(R.string.grant_permissions_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PermissionGuideCard(
                title = stringResource(R.string.accessibility_permission),
                icon = Icons.Default.TouchApp,
                description = stringResource(R.string.accessibility_permission_guide_desc),
                steps = listOf(
                    stringResource(R.string.accessibility_step_apps),
                    stringResource(R.string.accessibility_step_find_service),
                    stringResource(R.string.accessibility_step_turn_on),
                    stringResource(R.string.accessibility_step_warning),
                    stringResource(R.string.accessibility_step_allow)
                ),
                isGranted = isAccessibilityGranted,
                buttonText = stringResource(R.string.open_accessibility_settings),
                onOpenClick = {
                    context.startActivity(AccessibilityHelper.getAccessibilitySettingsIntent())
                }
            )

            PermissionGuideCard(
                title = stringResource(R.string.overlay_permission),
                icon = Icons.Default.Visibility,
                description = stringResource(R.string.overlay_permission_guide_desc),
                steps = listOf(
                    stringResource(R.string.overlay_step_select_app),
                    stringResource(R.string.overlay_step_enable),
                    stringResource(R.string.overlay_step_return)
                ),
                isGranted = isOverlayGranted,
                buttonText = stringResource(R.string.open_overlay_settings),
                onOpenClick = {
                    context.startActivity(PermissionHelper.requestOverlayPermissionIntent(context))
                }
            )

            PermissionGuideCard(
                title = stringResource(R.string.notification_permission),
                icon = Icons.Default.Notifications,
                description = stringResource(R.string.notification_permission_guide_desc),
                steps = listOf(
                    stringResource(R.string.notification_step_open),
                    stringResource(R.string.notification_step_enable),
                    stringResource(R.string.notification_step_return)
                ),
                isGranted = isNotificationGranted,
                buttonText = stringResource(R.string.open_notification_settings),
                onOpenClick = {
                    context.startActivity(PermissionHelper.notificationSettingsIntent(context))
                }
            )

            SmokedCard {
                Text(stringResource(R.string.notes), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.permission_notes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermissionGuideCard(
    title: String,
    icon: ImageVector,
    description: String,
    steps: List<String>,
    isGranted: Boolean,
    buttonText: String,
    onOpenClick: () -> Unit
) {
    SmokedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(if (isGranted) stringResource(R.string.granted) else stringResource(R.string.pending)) },
                colors = AssistChipDefaults.assistChipColors(
                    disabledContainerColor = if (isGranted) {
                        StatusActive.copy(alpha = 0.18f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    disabledLabelColor = if (isGranted) {
                        StatusActive
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        steps.forEachIndexed { index, step ->
            Text(
                text = "${index + 1}. $step",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onOpenClick, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(buttonText)
        }
    }
}
