package com.jo.autoclicker.ui.screen.targets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jo.autoclicker.R
import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.ui.components.SmokedCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetManagementScreen(
    viewModel: TargetManagementViewModel,
    onNavigateBack: () -> Unit
) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_touch_targets)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        activeProfile?.let { active ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_prefix, active.profile.name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(stringResource(R.string.clicks_tab, active.clickTargets.size)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(stringResource(R.string.swipes_tab, active.swipeTargets.size)) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (selectedTab == 0) {
                            viewModel.addClickTarget(500f, 1000f)
                        } else {
                            viewModel.addSwipeTarget(300f, 1200f, 800f, 1200f)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (selectedTab == 0) stringResource(R.string.add_click) else stringResource(R.string.add_swipe))
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (selectedTab == 0) {
                        items(active.clickTargets) { target ->
                            ClickTargetItemRow(
                                target = target,
                                onUpdate = { viewModel.updateClickTarget(it) },
                                onDelete = { viewModel.deleteClickTarget(target) }
                            )
                        }
                    } else {
                        items(active.swipeTargets) { target ->
                            SwipeTargetItemRow(
                                target = target,
                                onUpdate = { viewModel.updateSwipeTarget(it) },
                                onDelete = { viewModel.deleteSwipeTarget(target) }
                            )
                        }
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.no_active_profile_found))
            }
        }
    }
}

@Composable
fun ClickTargetItemRow(
    target: ClickTarget,
    onUpdate: (ClickTarget) -> Unit,
    onDelete: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var xText by remember { mutableStateOf(target.x.toString()) }
    var yText by remember { mutableStateOf(target.y.toString()) }
    var delayText by remember { mutableStateOf(target.delayMs.toString()) }
    var labelText by remember { mutableStateOf(target.label) }

    SmokedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = target.label.ifBlank { stringResource(R.string.target_number, target.order + 1) },
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.coordinates_delay, target.x.toInt(), target.y.toInt(), target.delayMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = {
                    xText = target.x.toString()
                    yText = target.y.toString()
                    delayText = target.delayMs.toString()
                    labelText = target.label
                    showEditDialog = true
                }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(stringResource(R.string.edit_click_target)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TargetTextField(label = stringResource(R.string.label), value = labelText, onValueChange = { labelText = it })
                    TargetTextField(label = stringResource(R.string.x_coordinate), value = xText, onValueChange = { xText = it })
                    TargetTextField(label = stringResource(R.string.y_coordinate), value = yText, onValueChange = { yText = it })
                    TargetTextField(label = stringResource(R.string.additional_delay_ms), value = delayText, onValueChange = { delayText = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val x = xText.toFloatOrNull() ?: target.x
                    val y = yText.toFloatOrNull() ?: target.y
                    val delay = delayText.toLongOrNull() ?: target.delayMs
                    onUpdate(target.copy(x = x, y = y, delayMs = delay, label = labelText))
                    showEditDialog = false
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun SwipeTargetItemRow(
    target: SwipeTarget,
    onUpdate: (SwipeTarget) -> Unit,
    onDelete: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var startXText by remember { mutableStateOf(target.startX.toString()) }
    var startYText by remember { mutableStateOf(target.startY.toString()) }
    var endXText by remember { mutableStateOf(target.endX.toString()) }
    var endYText by remember { mutableStateOf(target.endY.toString()) }
    var delayText by remember { mutableStateOf(target.delayMs.toString()) }
    var durationText by remember { mutableStateOf(target.durationMs.toString()) }
    var labelText by remember { mutableStateOf(target.label) }

    SmokedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = target.label.ifBlank { stringResource(R.string.swipe_number, target.order + 1) },
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.swipe_details,
                        target.startX.toInt(),
                        target.startY.toInt(),
                        target.endX.toInt(),
                        target.endY.toInt(),
                        target.delayMs,
                        target.durationMs
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = {
                    startXText = target.startX.toString()
                    startYText = target.startY.toString()
                    endXText = target.endX.toString()
                    endYText = target.endY.toString()
                    delayText = target.delayMs.toString()
                    durationText = target.durationMs.toString()
                    labelText = target.label
                    showEditDialog = true
                }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(stringResource(R.string.edit_swipe_target)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TargetTextField(label = stringResource(R.string.label), value = labelText, onValueChange = { labelText = it })
                    TargetTextField(label = stringResource(R.string.start_x), value = startXText, onValueChange = { startXText = it })
                    TargetTextField(label = stringResource(R.string.start_y), value = startYText, onValueChange = { startYText = it })
                    TargetTextField(label = stringResource(R.string.end_x), value = endXText, onValueChange = { endXText = it })
                    TargetTextField(label = stringResource(R.string.end_y), value = endYText, onValueChange = { endYText = it })
                    TargetTextField(label = stringResource(R.string.additional_delay_ms), value = delayText, onValueChange = { delayText = it })
                    TargetTextField(label = stringResource(R.string.duration_ms), value = durationText, onValueChange = { durationText = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val startX = startXText.toFloatOrNull() ?: target.startX
                    val startY = startYText.toFloatOrNull() ?: target.startY
                    val endX = endXText.toFloatOrNull() ?: target.endX
                    val endY = endYText.toFloatOrNull() ?: target.endY
                    val delay = delayText.toLongOrNull() ?: target.delayMs
                    val duration = durationText.toLongOrNull() ?: target.durationMs
                    onUpdate(
                        target.copy(
                            startX = startX,
                            startY = startY,
                            endX = endX,
                            endY = endY,
                            delayMs = delay,
                            durationMs = duration,
                            label = labelText
                        )
                    )
                    showEditDialog = false
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun TargetTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true
    )
}
