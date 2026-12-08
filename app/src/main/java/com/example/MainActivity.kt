package com.example

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TransactionType
import com.example.domain.util.ReminderNotificationHelper
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.DhanvarshaTheme
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaViewModel
import com.example.ui.viewmodel.MainNavTab
import com.example.ui.viewmodel.SubModuleScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotificationHelper.ensureChannel(this)
        setContent {
            val vm: DhanvarshaViewModel = viewModel()
            DhanvarshaRootApp(viewModel = vm)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhanvarshaRootApp(viewModel: DhanvarshaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
    val unlockedSections by viewModel.unlockedSections.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(MainNavTab.DASHBOARD) }
    var activeSubModule by remember { mutableStateOf(SubModuleScreen.NONE) }
    var showAddTxSheet by remember { mutableStateOf(false) }
    var initialTxType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var unlockingSectionKey by remember { mutableStateOf<String?>(null) }
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        delay(650)
        showSplash = false
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearStatusMessage()
        }
    }

    // Android Hardware Back Button hierarchy:
    // 1. Close open modal/section lock -> 2. Close sub-module -> 3. Return to Home Dashboard -> 4. Double-press Back to exit
    BackHandler(enabled = !showSplash) {
        when {
            unlockingSectionKey != null -> unlockingSectionKey = null
            showAddTxSheet -> showAddTxSheet = false
            activeSubModule != SubModuleScreen.NONE -> activeSubModule = SubModuleScreen.NONE
            activeTab != MainNavTab.DASHBOARD -> activeTab = MainNavTab.DASHBOARD
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2000L) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPressTime = now
                    Toast.makeText(
                        context,
                        context.getString(R.string.press_back_again_exit),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    DhanvarshaTheme(themeMode = state.preferences.themeMode) {
        val gold = LocalExtendedGoldColors.current

        Box(modifier = Modifier.fillMaxSize()) {
            if (!isUnlocked && state.preferences.mpinHash.isNotBlank() && !showSplash) {
                LockScreen(
                    biometricEnabled = state.preferences.biometricEnabled,
                    onVerifyMpin = { viewModel.verifyMpin(it) },
                    onUnlocked = { viewModel.markAppUnlocked() }
                )
            } else if (unlockingSectionKey != null) {
                val secKey = unlockingSectionKey!!
                LockScreen(
                    title = "सेक्शन अनलॉक करें",
                    subtitle = "सुरक्षित सेक्शन खोलने हेतु MPIN दर्ज करें",
                    biometricEnabled = state.preferences.biometricEnabled,
                    onVerifyMpin = { viewModel.verifyMpin(it) },
                    onUnlocked = {
                        viewModel.markSectionUnlocked(secKey)
                        unlockingSectionKey = null
                    },
                    onCancel = { unlockingSectionKey = null }
                )
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (activeSubModule != SubModuleScreen.NONE) {
                            TopAppBar(
                                title = { Text(activeSubModule.title) },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { activeSubModule = SubModuleScreen.NONE },
                                        modifier = Modifier.testTag("submodule_back_btn")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    },
                    floatingActionButton = {
                        if (activeSubModule == SubModuleScreen.NONE &&
                            (activeTab == MainNavTab.DASHBOARD || activeTab == MainNavTab.LEDGER)
                        ) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    initialTxType = TransactionType.EXPENSE
                                    showAddTxSheet = true
                                },
                                icon = { Icon(Icons.Filled.Add, contentDescription = "Add Entry") },
                                text = { Text("नई एंट्री") },
                                containerColor = gold.goldAccent,
                                contentColor = Color(0xFF1F1403),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("fab_add_transaction")
                            )
                        }
                    },
                    bottomBar = {
                        if (activeSubModule == SubModuleScreen.NONE) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                MainNavTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    val icon = when (tab) {
                                        MainNavTab.DASHBOARD -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                        MainNavTab.LEDGER -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
                                        MainNavTab.ACCOUNTS -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                                        MainNavTab.WEALTH -> if (selected) Icons.Filled.Diamond else Icons.Outlined.Diamond
                                        MainNavTab.MORE -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = { Icon(icon, contentDescription = tab.label) },
                                        label = { Text(tab.hindiLabel, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .let {
                                if (activeSubModule == SubModuleScreen.NONE) it.statusBarsPadding() else it
                            }
                    ) {
                        val lockedSet = state.preferences.lockedSections
                        val hasPin = state.preferences.mpinHash.isNotBlank()

                        when (activeSubModule) {
                            SubModuleScreen.BUDGET_JARS -> BudgetJarsScreen(
                                state = state,
                                onUpdateJar = { viewModel.updateMoneyJar(it) }
                            )
                            SubModuleScreen.PANCHANG_DIARY -> {
                                if (hasPin && lockedSet.contains("PANCHANG_DIARY") && !unlockedSections.contains("PANCHANG_DIARY")) {
                                    SectionLockedGate("पंचांग व डायरी", onUnlockClick = { unlockingSectionKey = "PANCHANG_DIARY" })
                                } else {
                                    PanchangDiaryScreen(
                                        state = state,
                                        onSaveDiary = { viewModel.saveDiaryEntry(it) },
                                        onDeleteDiary = { viewModel.deleteDiaryEntry(it) },
                                        onSaveReminder = { rem, alert -> viewModel.saveReminder(rem, alert) },
                                        onDeleteReminder = { viewModel.deleteReminder(it) }
                                    )
                                }
                            }
                            SubModuleScreen.SETTINGS_VAULT -> SettingsBackupScreen(
                                state = state,
                                viewModel = viewModel
                            )
                            SubModuleScreen.NONE -> {
                                when (activeTab) {
                                    MainNavTab.DASHBOARD -> DashboardScreen(
                                        state = state,
                                        onQuickAddTransaction = { type ->
                                            initialTxType = type
                                            showAddTxSheet = true
                                        },
                                        onNavigateTab = { activeTab = it },
                                        onOpenSubModule = { activeSubModule = it },
                                        onSelectSpace = { viewModel.selectSpace(it) },
                                        onTogglePrivacy = { viewModel.togglePrivacyShield() }
                                    )
                                    MainNavTab.LEDGER -> PassbookTransactionsScreen(
                                        state = state,
                                        onAddTransactionClick = { type ->
                                            initialTxType = type
                                            showAddTxSheet = true
                                        },
                                        onDeleteTransaction = { viewModel.deleteTransaction(it) }
                                    )
                                    MainNavTab.ACCOUNTS -> {
                                        if (hasPin && lockedSet.contains("ACCOUNTS") && !unlockedSections.contains("ACCOUNTS")) {
                                            SectionLockedGate("खाते व बैंक", onUnlockClick = { unlockingSectionKey = "ACCOUNTS" })
                                        } else {
                                            AccountsAndMethodsScreen(
                                                state = state,
                                                onSaveAccount = { viewModel.saveAccount(it) },
                                                onDeleteAccount = { viewModel.deleteAccount(it) },
                                                onSaveMethod = { n, c, id -> viewModel.savePaymentMethod(n, c, id) },
                                                onDeleteMethod = { viewModel.deletePaymentMethod(it) },
                                                onSaveCategory = { viewModel.saveCategory(it) },
                                                onDeleteCategory = { viewModel.deleteCategory(it) }
                                            )
                                        }
                                    }
                                    MainNavTab.WEALTH -> {
                                        if (hasPin && lockedSet.contains("WEALTH") && !unlockedSections.contains("WEALTH")) {
                                            SectionLockedGate("निवेश व संपत्ति", onUnlockClick = { unlockingSectionKey = "WEALTH" })
                                        } else {
                                            WealthHubScreen(
                                                state = state,
                                                onSaveInvestment = { viewModel.saveInvestment(it) },
                                                onDeleteInvestment = { viewModel.deleteInvestment(it) },
                                                onExportMahalaxmiKripaa = { viewModel.shareMahalaxmiKripaaSync() },
                                                onSaveLoan = { viewModel.saveLoan(it) },
                                                onDeleteLoan = { viewModel.deleteLoan(it) },
                                                onSaveAssetLiability = { viewModel.saveAssetLiability(it) },
                                                onDeleteAssetLiability = { viewModel.deleteAssetLiability(it) },
                                                onSaveInsurance = { viewModel.saveInsurance(it) },
                                                onDeleteInsurance = { viewModel.deleteInsurance(it) },
                                                onSaveGoal = { viewModel.saveGoal(it) },
                                                onDeleteGoal = { viewModel.deleteGoal(it) }
                                            )
                                        }
                                    }
                                    MainNavTab.MORE -> MoreHubScreen(
                                        state = state,
                                        onOpenSubModule = { activeSubModule = it },
                                        onTogglePrivacy = { viewModel.togglePrivacyShield() },
                                        onLockAppNow = { viewModel.lockAppNow() }
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAddTxSheet) {
                    AddTransactionSheet(
                        state = state,
                        initialType = initialTxType,
                        onDismiss = { showAddTxSheet = false },
                        onSave = { viewModel.addTransaction(it) }
                    )
                }

                // Optional 3D Gold Coin Rain Effect
                GoldCoinRainOverlay(enabled = state.preferences.coinRainEnabled)
            }

            // Premium Golden Splash Overlay (#F5E1AE + Ganesh Golden Coin)
            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFF5E1AE), Color(0xFFE9C97E))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GaneshCoinEmblem(size = 124.dp)
                        Text(
                            text = "धनवर्षा 2.o",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color(0xFF2B1E08)
                        )
                        Text(
                            text = "PREMIUM GOLDEN EDITION",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF7A1F2B)
                        )
                    }
                }
            }
        }
    }
}
