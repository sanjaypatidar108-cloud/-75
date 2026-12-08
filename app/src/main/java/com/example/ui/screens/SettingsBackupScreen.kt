package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppThemeMode
import com.example.data.local.MemberSpaceEntity
import com.example.domain.util.BackupExportManager
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.GoldenSurfaceCard
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState
import com.example.ui.viewmodel.DhanvarshaViewModel

@Composable
fun SettingsBackupScreen(
    state: DhanvarshaUiState,
    viewModel: DhanvarshaViewModel,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val context = LocalContext.current
    val prefs = state.preferences

    var driveRefInput by remember(prefs.driveFolderRef) { mutableStateOf(prefs.driveFolderRef) }

    // Dialog states
    var showMpinSetupDialog by remember { mutableStateOf(false) }
    var showEncryptedExportDialog by remember { mutableStateOf(false) }
    var pendingDecryptRaw by remember { mutableStateOf<String?>(null) }
    var showAddSpaceDialog by remember { mutableStateOf(false) }
    var showManualResetDialog by remember { mutableStateOf(false) }
    var pendingEncryptedPassphrase by remember { mutableStateOf("") }

    // SAF Directory Picker for persistent background Auto-Save (Documents/Dhanvarsha 2.o or synced folder)
    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
            } catch (_: Exception) {}
            viewModel.setSafBackupTreeUri(uri.toString())
        }
    }

    // SAF Create Document launchers (work seamlessly with Android Google Drive & Documents!)
    val createJsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.writeExportToUri(uri, { viewModel.generateVaultJsonString() }, "JSON Vault Backup")
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.writeExportToUri(uri, { viewModel.generateCsvString() }, "CSV Google Sheets Report")
        }
    }

    val createMahalaxmiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.writeExportToUri(uri, { viewModel.generateMahalaxmiString() }, "Mahalaxmi Kripaa Sync")
        }
    }

    val createEncryptedLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && pendingEncryptedPassphrase.length >= 4) {
            val pass = pendingEncryptedPassphrase
            viewModel.writeExportToUri(uri, { viewModel.generateEncryptedString(pass) }, "AES-256 Encrypted Vault")
        }
    }

    // SAF Open Document launcher for Restore (supports Google Drive & Local Vault files!)
    val restorePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreFromUri(uri, passphrase = null) { encryptedRaw ->
                pendingDecryptRaw = encryptedRaw
            }
        }
    }

    // SAF Create Document launcher for downloading the app's own APK file to Downloads/Drive
    val createApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        if (uri != null) {
            viewModel.exportApkToUri(uri)
        }
    }

    val apkSizeLabel = remember(context) { BackupExportManager.getInstalledApkSizeLabel(context) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_backup_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. 3-Theme System & 3D Coin Rain
        item {
            GoldenSurfaceCard(borderColor = gold.goldAccent) {
                Text("थीम व विजुअल इफ़ेक्ट • 3 Themes", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(mode.hindiName) },
                            modifier = Modifier.weight(1f).testTag("theme_chip_${mode.name}")
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("3D गोल्ड कॉइन रेन इफ़ेक्ट", style = MaterialTheme.typography.titleMedium)
                        Text("ऐप पर स्वर्ण सिक्कों की वर्षा एनीमेशन", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.coinRainEnabled,
                        onCheckedChange = { viewModel.setCoinRainEnabled(it) },
                        modifier = Modifier.testTag("coin_rain_switch")
                    )
                }
            }
        }

        // 2. Security: MPIN, Biometric, Privacy Shield, Section Lock
        item {
            GoldenSurfaceCard {
                Text("सुरक्षा व प्राइवेसी • Security Vault", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("6-अंकों का MPIN लॉक", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (prefs.mpinHash.isNotBlank()) "सक्रिय — ऐप खोलने पर सुरक्षित" else "सेट नहीं है",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { showMpinSetupDialog = true },
                            modifier = Modifier.testTag("setup_mpin_btn")
                        ) {
                            Text(if (prefs.mpinHash.isNotBlank()) "बदलें" else "सेट करें")
                        }
                        if (prefs.mpinHash.isNotBlank()) {
                            TextButton(onClick = { viewModel.disableMpin() }) { Text("बंद") }
                        }
                    }
                }

                if (prefs.mpinHash.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("बायोमेट्रिक अनलॉक (Fingerprint/Face)", style = MaterialTheme.typography.titleMedium)
                            Text("Android Native BiometricPrompt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.biometricEnabled,
                            onCheckedChange = { viewModel.setBiometricEnabled(it) }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("सेक्शन लॉक (Section Lock)", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("WEALTH" to "संपत्ति/निवेश", "PANCHANG_DIARY" to "डायरी", "ACCOUNTS" to "खाते").forEach { (key, label) ->
                            FilterChip(
                                selected = prefs.lockedSections.contains(key),
                                onClick = { viewModel.toggleSectionLock(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Privacy Shield (राशि छिपाएं)", style = MaterialTheme.typography.titleMedium)
                        Text("सभी ₹ बैलेंस को ₹ •••••• में बदलें", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.privacyShieldEnabled,
                        onCheckedChange = { viewModel.togglePrivacyShield() }
                    )
                }
            }
        }

        // 3. Google Drive & Local Vault Auto-Save + Export + Safe Pre-Restore
        item {
            GoldenSurfaceCard(borderColor = gold.goldAccent) {
                Text("Google Drive व लोकल वॉल्ट बैकअप", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "अंतिम ऑटो-सेव: ${IndianCurrencyFormatter.formatDateTime(prefs.lastAutoBackupTime)} (${prefs.lastAutoBackupTarget})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = driveRefInput,
                    onValueChange = { driveRefInput = it },
                    label = { Text("Google Drive Folder URL / Folder ID / Name") },
                    placeholder = { Text("उदा. Dhanvarsha 2.o Backups या Drive URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("drive_folder_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.setDriveFolderRef(driveRefInput) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("फ़ोल्डर पता सेव") }
                    OutlinedButton(
                        onClick = { folderPicker.launch(null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (prefs.safBackupTreeUri.isNotBlank()) "फ़ोल्डर जुड़ा ✓" else "ऑटो-सेव फ़ोल्डर")
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("हर 1 एंट्री पर बैकग्राउंड ऑटो-सेव", style = MaterialTheme.typography.titleMedium)
                        Text("हर एंट्री के तुरंत बाद Local Vault व चुने फ़ोल्डर में सेव", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = prefs.autoBackupEnabled,
                        onCheckedChange = { viewModel.setAutoBackupEnabled(it) }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("एक्सपोर्ट व Google Drive / Share Sheet सेव", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { createJsonBackupLauncher.launch("dhanvarsha_2o_backup.json") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("JSON सेव/Drive") }
                        FilledTonalButton(
                            onClick = { showEncryptedExportDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("AES-256 Vault") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { createCsvLauncher.launch("dhanvarsha_2o_sheets.csv") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("CSV (Sheets)") }
                        OutlinedButton(
                            onClick = { createMahalaxmiLauncher.launch("mahalaxmi_kripaa_sync.json") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("महालक्ष्मी कृपा") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.shareJsonVault() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share Sheet")
                        }
                        Button(
                            onClick = { viewModel.runManualBackupNow() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("अभी बैकअप करें") }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("सुरक्षित रिस्टोर (Safe Pre-Restore Backup सहित)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { restorePickerLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("restore_drive_file_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Drive / File Restore")
                    }
                    OutlinedButton(
                        onClick = { viewModel.restoreLatestInternalVault() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Local Vault Restore") }
                }
            }
        }

        // 3.5. In-App APK File Download & Share (dhanvarsha-2-o.apk)
        item {
            GoldenSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                borderColor = gold.goldAccent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("APK फ़ाइल डाउनलोड व शेयर करें", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "dhanvarsha-2-o.apk • v2.0.0 • $apkSizeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Android,
                        contentDescription = "Android APK",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "ऐप की APK इंस्टॉलर फ़ाइल सीधे अपने फ़ोन के Downloads फ़ोल्डर / Google Drive में सेव करें या दूसरों को भेजें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { createApkLauncher.launch("dhanvarsha-2-o.apk") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_apk_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("APK डाउनलोड")
                    }
                    OutlinedButton(
                        onClick = { viewModel.shareAppApk() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_apk_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("APK शेयर करें")
                    }
                }
            }
        }

        // 4. Family / Member Spaces CRUD
        item {
            GoldenSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("परिवार / सदस्य स्पेस • Member Spaces", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { showAddSpaceDialog = true }) { Text("+ जोड़ें") }
                }
                Spacer(Modifier.height(6.dp))
                state.spaces.forEach { sp ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sp.name + if (sp.id == state.activeSpaceId) " (सक्रिय)" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (sp.id == state.activeSpaceId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(sp.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row {
                            if (sp.id != state.activeSpaceId) {
                                TextButton(onClick = { viewModel.selectSpace(sp.id) }) { Text("चुनें") }
                            }
                            if (state.spaces.size > 1) {
                                IconButton(onClick = { viewModel.deleteSpace(sp) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete space", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Data Safety & Explicit Manual Reset Only
        item {
            GoldenSurfaceCard(borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)) {
                Text("डेटा सुरक्षा नियम • Zero Auto-Reset", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "आपका डेटा ऑफलाइन SQLite वॉल्ट में स्थायी रूप से सुरक्षित रहता है और कभी अपने-आप रीसेट नहीं होता। केवल नीचे मैनुअल पुष्टि करने पर ही रीसेट होगा।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showManualResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("manual_reset_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Manual Data Reset (मैनुअल रीसेट)")
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    // Dialog: Setup 6-Digit MPIN
    if (showMpinSetupDialog) {
        var pin1 by remember { mutableStateOf("") }
        var pin2 by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMpinSetupDialog = false },
            title = { Text("6-अंकों का MPIN सेट करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pin1,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin1 = it },
                        label = { Text("नया 6-अंकों का MPIN") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pin2,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin2 = it },
                        label = { Text("MPIN दोबारा दर्ज करें") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pin1.length == 6 && pin1 == pin2) {
                            viewModel.saveMpin(pin1)
                            showMpinSetupDialog = false
                        }
                    },
                    enabled = pin1.length == 6 && pin1 == pin2
                ) { Text("सेट करें") }
            },
            dismissButton = { TextButton(onClick = { showMpinSetupDialog = false }) { Text("रद्द करें") } }
        )
    }

    // Dialog: AES-256 Encrypted Vault Export
    if (showEncryptedExportDialog) {
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showEncryptedExportDialog = false },
            title = { Text("AES-256-GCM एन्क्रिप्टेड वॉल्ट") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("इस बैकअप को रिस्टोर करने के लिए यही पासवर्ड आवश्यक होगा।", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        label = { Text("वॉल्ट पासवर्ड (कम से कम 4 अक्षर)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.shareEncryptedVault(pass)
                            showEncryptedExportDialog = false
                        },
                        enabled = pass.length >= 4
                    ) { Text("Share") }
                    Button(
                        onClick = {
                            pendingEncryptedPassphrase = pass
                            showEncryptedExportDialog = false
                            createEncryptedLauncher.launch("dhanvarsha_2o_encrypted.dvault.json")
                        },
                        enabled = pass.length >= 4
                    ) { Text("Save/Drive") }
                }
            },
            dismissButton = { TextButton(onClick = { showEncryptedExportDialog = false }) { Text("रद्द करें") } }
        )
    }

    // Dialog: Decrypt AES-256 Vault during Restore
    if (pendingDecryptRaw != null) {
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingDecryptRaw = null },
            title = { Text("एन्क्रिप्टेड बैकअप पासवर्ड दर्ज करें") },
            text = {
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("AES-256 पासवर्ड") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = pendingDecryptRaw
                        pendingDecryptRaw = null
                        if (raw != null) viewModel.restoreFromRawText(raw, pass)
                    },
                    enabled = pass.isNotBlank()
                ) { Text("डिक्रिप्ट व रिस्टोर") }
            },
            dismissButton = { TextButton(onClick = { pendingDecryptRaw = null }) { Text("रद्द करें") } }
        )
    }

    // Dialog: Add Member Space
    if (showAddSpaceDialog) {
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("Family") }
        AlertDialog(
            onDismissRequest = { showAddSpaceDialog = false },
            title = { Text("नया परिवार / सदस्य स्पेस") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("स्पेस नाम (उदा. Business / Wife / Parents)") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("भूमिका (Family / Business / Joint)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveSpace(name, role)
                            showAddSpaceDialog = false
                        }
                    },
                    enabled = name.isNotBlank()
                ) { Text("बनाएं") }
            },
            dismissButton = { TextButton(onClick = { showAddSpaceDialog = false }) { Text("रद्द करें") } }
        )
    }

    // Dialog: 2-Step Explicit Manual Data Reset Confirmation
    if (showManualResetDialog) {
        var confirmText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showManualResetDialog = false },
            title = { Text("मैनुअल डेटा रीसेट की पुष्टि", color = MaterialTheme.colorScheme.error) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "क्या आप वाकई सभी लेनदेन, खाते और रिकॉर्ड्स रीसेट करना चाहते हैं? रीसेट से पहले एक सेफ्टी बैकअप लोकल वॉल्ट में सुरक्षित रखा जाएगा। पुष्टि के लिए नीचे RESET टाइप करें:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        label = { Text("RESET लिखें") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.manualResetAllData()
                        showManualResetDialog = false
                    },
                    enabled = confirmText.trim().equals("RESET", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("पुष्टि व रीसेट") }
            },
            dismissButton = { TextButton(onClick = { showManualResetDialog = false }) { Text("रद्द करें") } }
        )
    }
}
