package com.jo.autoclicker.ui.screen.profiles

import androidx.compose.foundation.clickable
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
import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.ui.components.SmokedCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileListScreen(
    viewModel: ProfileListViewModel,
    onNavigateBack: () -> Unit
) {
    val profiles by viewModel.profiles.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDuplicateDialog by remember { mutableStateOf(false) }
    var selectedProfileForAction by remember { mutableStateOf<Profile?>(null) }
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profiles)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                inputText = ""
                showCreateDialog = true
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.create_profile))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(profiles) { item ->
                val duplicateName = stringResource(R.string.profile_copy_name, item.name)
                ProfileItemRow(
                    profile = item,
                    onSelect = {
                        viewModel.selectProfile(item.id)
                        onNavigateBack()
                    },
                    onRename = {
                        selectedProfileForAction = item
                        inputText = item.name
                        showRenameDialog = true
                    },
                    onDuplicate = {
                        selectedProfileForAction = item
                        inputText = duplicateName
                        showDuplicateDialog = true
                    },
                    onDelete = {
                        viewModel.deleteProfile(item.id)
                    }
                )
            }
        }

        if (showCreateDialog) {
            ProfileNameDialog(
                title = stringResource(R.string.new_profile),
                label = stringResource(R.string.profile_name),
                value = inputText,
                confirmText = stringResource(R.string.create),
                onValueChange = { inputText = it },
                onDismiss = { showCreateDialog = false },
                onConfirm = {
                    if (inputText.isNotBlank()) {
                        viewModel.createProfile(inputText)
                    }
                    showCreateDialog = false
                }
            )
        }

        if (showRenameDialog) {
            ProfileNameDialog(
                title = stringResource(R.string.rename_profile),
                label = stringResource(R.string.profile_name),
                value = inputText,
                confirmText = stringResource(R.string.save),
                onValueChange = { inputText = it },
                onDismiss = { showRenameDialog = false },
                onConfirm = {
                    selectedProfileForAction?.let {
                        if (inputText.isNotBlank()) {
                            viewModel.renameProfile(it.id, inputText)
                        }
                    }
                    showRenameDialog = false
                }
            )
        }

        if (showDuplicateDialog) {
            ProfileNameDialog(
                title = stringResource(R.string.duplicate_profile),
                label = stringResource(R.string.new_profile_name),
                value = inputText,
                confirmText = stringResource(R.string.duplicate),
                onValueChange = { inputText = it },
                onDismiss = { showDuplicateDialog = false },
                onConfirm = {
                    selectedProfileForAction?.let {
                        if (inputText.isNotBlank()) {
                            viewModel.duplicateProfile(it.id, inputText)
                        }
                    }
                    showDuplicateDialog = false
                }
            )
        }
    }
}

@Composable
private fun ProfileNameDialog(
    title: String,
    label: String,
    value: String,
    confirmText: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun ProfileItemRow(
    profile: Profile,
    onSelect: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    SmokedCard(
        modifier = Modifier.clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.profile_summary, profile.mode.toString(), profile.clickDelayMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { expandedMenu = true }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = stringResource(R.string.actions))
                }
                DropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.select)) },
                        onClick = {
                            onSelect()
                            expandedMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.rename_profile)) },
                        onClick = {
                            onRename()
                            expandedMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.duplicate)) },
                        onClick = {
                            onDuplicate()
                            expandedMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        onClick = {
                            onDelete()
                            expandedMenu = false
                        }
                    )
                }
            }
        }
    }
}
