package com.jo.autoclicker.ui.screen.exportimport

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jo.autoclicker.R
import com.jo.autoclicker.domain.model.Profile
import com.jo.autoclicker.ui.components.SmokedCard
import com.jo.autoclicker.util.showToast
import kotlinx.coroutines.launch
import java.io.BufferedWriter
import java.io.OutputStreamWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportImportScreen(
    viewModel: ExportImportViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profiles by viewModel.profiles.collectAsState()

    var selectedProfileForExport by remember { mutableStateOf<Profile?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    var importJsonText by remember { mutableStateOf<String?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }

    val exportProfileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && selectedProfileForExport != null) {
            scope.launch {
                val json = viewModel.exportProfile(selectedProfileForExport!!.id)
                if (json != null) {
                    writeTextToUri(context, uri, json)
                    context.showToast(context.getString(R.string.profile_exported_success_toast))
                } else {
                    context.showToast(context.getString(R.string.profile_export_failed_toast))
                }
            }
        }
    }

    val exportAllLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportAllData()
                writeTextToUri(context, uri, json)
                context.showToast(context.getString(R.string.app_backup_created_toast))
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = readTextFromUri(context, uri)
            if (json != null) {
                importJsonText = json
                showImportConfirmDialog = true
            } else {
                context.showToast(context.getString(R.string.import_file_read_failed_toast))
            }
        }
    }

    LaunchedEffect(profiles) {
        if (selectedProfileForExport == null && profiles.isNotEmpty()) {
            selectedProfileForExport = profiles.first()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.export_import)) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Export Single Profile Card
            SmokedCard {
                Text(stringResource(R.string.export_profile), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.export_profile_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedProfileForExport?.name ?: stringResource(R.string.select_profile))
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = stringResource(R.string.dropdown))
                        }
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        profiles.forEach { profile ->
                            DropdownMenuItem(
                                text = { Text(profile.name) },
                                onClick = {
                                    selectedProfileForExport = profile
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        selectedProfileForExport?.let {
                            val fileName = "profile_${it.name.replace(" ", "_").lowercase()}.json"
                            exportProfileLauncher.launch(fileName)
                        } ?: context.showToast(context.getString(R.string.create_profile_first_toast))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedProfileForExport != null
                ) {
                    Text(stringResource(R.string.export_profile))
                }
            }

            // Export All Data Card
            SmokedCard {
                Text(stringResource(R.string.backup_everything), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.backup_everything_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val fileName = "autoclicker_backup.json"
                        exportAllLauncher.launch(fileName)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.export_full_backup))
                }
            }

            // Import Card
            SmokedCard {
                Text(stringResource(R.string.import_data), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.import_data_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        importLauncher.launch(arrayOf("application/json"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.select_import_file))
                }
            }
        }

        // Import Confirmation Dialog
        if (showImportConfirmDialog && importJsonText != null) {
            var replaceAll by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showImportConfirmDialog = false },
                title = { Text(stringResource(R.string.confirm_import)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.confirm_import_question))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = !replaceAll,
                                onClick = { replaceAll = false }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.merge_import_option))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = replaceAll,
                                onClick = { replaceAll = true }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.overwrite_import_option))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            val success = viewModel.importData(importJsonText!!, replaceAll)
                            if (success) {
                                context.showToast(context.getString(R.string.imported_success_toast))
                            } else {
                                context.showToast(context.getString(R.string.json_parse_failed_toast))
                            }
                            showImportConfirmDialog = false
                        }
                    }) {
                        Text(stringResource(R.string.import_action))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showImportConfirmDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}

private fun writeTextToUri(context: android.content.Context, uri: Uri, text: String) {
    try {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            BufferedWriter(OutputStreamWriter(outputStream)).use { writer ->
                writer.write(text)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun readTextFromUri(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.bufferedReader().use { it.readText() }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
