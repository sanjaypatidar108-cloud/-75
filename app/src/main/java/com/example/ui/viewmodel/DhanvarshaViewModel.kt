package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.DhanvarshaRepository
import com.example.domain.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

enum class MainNavTab(val label: String, val hindiLabel: String) {
    DASHBOARD("Home", "डैशबोर्ड"),
    LEDGER("Passbook", "पासबुक"),
    ACCOUNTS("Accounts", "खाते"),
    WEALTH("Wealth", "संपत्ति"),
    MORE("More", "अधिक")
}

enum class SubModuleScreen(val title: String) {
    NONE(""),
    BUDGET_JARS("9 Money Jars Budget"),
    PANCHANG_DIARY("Panchang & Daily Diary"),
    SETTINGS_VAULT("Settings, Security & Backup")
}

data class DhanvarshaUiState(
    val isReady: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val spaces: List<MemberSpaceEntity> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val paymentMethods: List<PaymentMethodEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val moneyJars: List<MoneyJarEntity> = emptyList(),
    val loans: List<LoanEntity> = emptyList(),
    val assetsLiabilities: List<AssetLiabilityEntity> = emptyList(),
    val insurances: List<InsuranceEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val investments: List<InvestmentEntity> = emptyList(),
    val diaryEntries: List<DiaryEntryEntity> = emptyList(),
    val reminders: List<PanchangReminderEntity> = emptyList(),
    val todayPanchang: PanchangDayInfo = PanchangCalculator.getPanchangForDate(),
    val upcomingPushya: List<UpcomingPushyaDate> = PanchangCalculator.getUpcomingPushyaDates(5)
) {
    val activeSpaceId: Long get() = preferences.activeSpaceId
    val activeSpace: MemberSpaceEntity? get() = spaces.find { it.id == activeSpaceId } ?: spaces.firstOrNull()

    val spaceAccounts: List<AccountEntity> get() = accounts.filter { it.spaceId == activeSpaceId }
    val spaceTransactions: List<TransactionEntity> get() = transactions.filter { it.spaceId == activeSpaceId }
    val spaceJars: List<MoneyJarEntity> get() = moneyJars.filter { it.spaceId == activeSpaceId }
    val spaceLoans: List<LoanEntity> get() = loans.filter { it.spaceId == activeSpaceId }
    val spaceAssetsLiabilities: List<AssetLiabilityEntity> get() = assetsLiabilities.filter { it.spaceId == activeSpaceId }
    val spaceInsurances: List<InsuranceEntity> get() = insurances.filter { it.spaceId == activeSpaceId }
    val spaceGoals: List<GoalEntity> get() = goals.filter { it.spaceId == activeSpaceId }
    val spaceInvestments: List<InvestmentEntity> get() = investments.filter { it.spaceId == activeSpaceId }
    val spaceDiary: List<DiaryEntryEntity> get() = diaryEntries.filter { it.spaceId == activeSpaceId }
    val spaceReminders: List<PanchangReminderEntity> get() = reminders.filter { it.spaceId == activeSpaceId }

    val totalAccountsBalance: Double get() = spaceAccounts.sumOf { it.balance }
    val totalInvestmentsInvested: Double get() = spaceInvestments.sumOf { it.investedAmount }
    val totalInvestmentsCurrent: Double get() = spaceInvestments.sumOf { it.currentValue }
    val totalInvestmentsPnl: Double get() = totalInvestmentsCurrent - totalInvestmentsInvested

    val totalPhysicalAssets: Double get() = spaceAssetsLiabilities.filter { it.kind == AssetKind.ASSET.name }.sumOf { it.currentValue }
    val totalLiabilities: Double get() = spaceAssetsLiabilities.filter { it.kind == AssetKind.LIABILITY.name }.sumOf { it.currentValue } +
        spaceLoans.filter { it.direction == LoanDirection.TAKEN.name }.sumOf { (it.principalAmount - it.paidAmount).coerceAtLeast(0.0) }
    val totalLoansGivenPending: Double get() = spaceLoans.filter { it.direction == LoanDirection.GIVEN.name }.sumOf { (it.principalAmount - it.paidAmount).coerceAtLeast(0.0) }

    val netWorth: Double get() = totalAccountsBalance + totalInvestmentsCurrent + totalPhysicalAssets + totalLoansGivenPending - totalLiabilities

    private val currentMonthStartMillis: Long
        get() {
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

    val thisMonthIncome: Double
        get() = spaceTransactions.filter { it.type == TransactionType.INCOME.name && it.dateMillis >= currentMonthStartMillis }.sumOf { it.amount }

    val thisMonthExpense: Double
        get() = spaceTransactions.filter { it.type == TransactionType.EXPENSE.name && it.dateMillis >= currentMonthStartMillis }.sumOf { it.amount }
}

class DhanvarshaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DhanvarshaDatabase.getInstance(application)
    private val prefsManager = PreferencesManager(application)
    private val repository = DhanvarshaRepository(application, db.dao(), prefsManager)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isAppUnlocked = MutableStateFlow(false)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    private val _unlockedSections = MutableStateFlow<Set<String>>(emptySet())
    val unlockedSections: StateFlow<Set<String>> = _unlockedSections.asStateFlow()

    // Core data combined into a single immutable UI state
    private val coreA = combine(
        prefsManager.preferencesFlow,
        repository.spaces,
        repository.accounts,
        repository.paymentMethods,
        repository.categories
    ) { prefs, spaces, accounts, methods, cats ->
        Tuple5(prefs, spaces, accounts, methods, cats)
    }

    private val coreB = combine(
        repository.transactions,
        repository.moneyJars,
        repository.loans,
        repository.assetsLiabilities,
        repository.insurances
    ) { txs, jars, loans, al, ins ->
        Tuple5(txs, jars, loans, al, ins)
    }

    private val coreC = combine(
        repository.goals,
        repository.investments,
        repository.diaryEntries,
        repository.reminders
    ) { goals, invs, diary, rems ->
        Tuple4(goals, invs, diary, rems)
    }

    val uiState: StateFlow<DhanvarshaUiState> = combine(coreA, coreB, coreC) { a, b, c ->
        DhanvarshaUiState(
            isReady = true,
            preferences = a.first,
            spaces = a.second,
            accounts = a.third,
            paymentMethods = a.fourth,
            categories = a.fifth,
            transactions = b.first,
            moneyJars = b.second,
            loans = b.third,
            assetsLiabilities = b.fourth,
            insurances = b.fifth,
            goals = c.first,
            investments = c.second,
            diaryEntries = c.third,
            reminders = c.fourth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DhanvarshaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitializedOnce()
            val prefs = prefsManager.getSnapshot()
            if (prefs.mpinHash.isBlank()) {
                _isAppUnlocked.value = true
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    // --- Security ---
    fun verifyMpin(input: String): Boolean {
        return CryptoVaultManager.verifyMpin(input, uiState.value.preferences.mpinHash)
    }

    fun markAppUnlocked() {
        _isAppUnlocked.value = true
    }

    fun markSectionUnlocked(sectionKey: String) {
        _unlockedSections.value = _unlockedSections.value + sectionKey
    }

    fun lockAppNow() {
        if (uiState.value.preferences.mpinHash.isNotBlank()) {
            _isAppUnlocked.value = false
            _unlockedSections.value = emptySet()
        }
    }

    fun saveMpin(newPin: String) = viewModelScope.launch {
        prefsManager.setMpinHash(CryptoVaultManager.hashMpin(newPin))
        _isAppUnlocked.value = true
        postMessage("6-अंकों का MPIN सुरक्षित रूप से सेट हो गया")
    }

    fun disableMpin() = viewModelScope.launch {
        prefsManager.setMpinHash("")
        prefsManager.setBiometricEnabled(false)
        _isAppUnlocked.value = true
        postMessage("MPIN लॉक बंद किया गया")
    }

    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsManager.setBiometricEnabled(enabled)
    }

    fun togglePrivacyShield() = viewModelScope.launch {
        val next = !uiState.value.preferences.privacyShieldEnabled
        prefsManager.setPrivacyShieldEnabled(next)
        postMessage(if (next) "Privacy Shield चालू — सभी राशि छिपाई गई" else "Privacy Shield बंद")
    }

    fun toggleSectionLock(sectionKey: String) = viewModelScope.launch {
        prefsManager.toggleSectionLock(sectionKey)
    }

    // --- Theme & Visuals ---
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch {
        prefsManager.setThemeMode(mode)
    }

    fun setCoinRainEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsManager.setCoinRainEnabled(enabled)
    }

    // --- Spaces ---
    fun selectSpace(spaceId: Long) = viewModelScope.launch {
        prefsManager.setActiveSpaceId(spaceId)
    }

    fun saveSpace(name: String, role: String, existingId: Long = 0L) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        repository.saveSpace(MemberSpaceEntity(id = existingId, name = name.trim(), role = role.ifBlank { "Family" }))
        postMessage("स्पेस सहेजा गया: $name")
    }

    fun deleteSpace(space: MemberSpaceEntity) = viewModelScope.launch {
        repository.deleteSpace(space)
        postMessage("स्पेस हटाया गया")
    }

    // --- Accounts, Payment Methods & Categories ---
    fun saveAccount(account: AccountEntity) = viewModelScope.launch {
        repository.saveAccount(account.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("खाता सहेजा गया: ${account.name}")
    }

    fun deleteAccount(account: AccountEntity) = viewModelScope.launch {
        repository.deleteAccount(account)
        postMessage("खाता हटाया गया")
    }

    fun savePaymentMethod(name: String, code: String, id: Long = 0L) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        repository.savePaymentMethod(PaymentMethodEntity(id = id, name = name.trim(), code = code.ifBlank { name.uppercase().take(8) }))
        postMessage("भुगतान माध्यम सहेजा गया")
    }

    fun deletePaymentMethod(method: PaymentMethodEntity) = viewModelScope.launch {
        repository.deletePaymentMethod(method)
        postMessage("भुगतान माध्यम हटाया गया")
    }

    fun saveCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.saveCategory(category)
        postMessage("कैटेगरी सहेजी गई")
    }

    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.deleteCategory(category)
        postMessage("कैटेगरी हटाई गई")
    }

    // --- Transactions ---
    fun addTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repository.addTransaction(tx.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("एंट्री सेव व ऑटो-बैकअप पूर्ण ✓")
    }

    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repository.deleteTransaction(tx)
        postMessage("एंट्री हटाई गई व बैलेंस अपडेट हुआ")
    }

    // --- 9 Money Jars ---
    fun updateMoneyJar(jar: MoneyJarEntity) = viewModelScope.launch {
        repository.saveMoneyJar(jar)
        postMessage("${jar.name} जार अपडेट हुआ")
    }

    // --- Wealth Modules ---
    fun saveInvestment(inv: InvestmentEntity) = viewModelScope.launch {
        repository.saveInvestment(inv.copy(spaceId = uiState.value.activeSpaceId, updatedAt = System.currentTimeMillis()))
        postMessage("निवेश पोर्टफोलियो व डैशबोर्ड सिंक हुए ✓")
    }

    fun deleteInvestment(inv: InvestmentEntity) = viewModelScope.launch {
        repository.deleteInvestment(inv)
        postMessage("निवेश हटाया गया")
    }

    fun saveLoan(loan: LoanEntity) = viewModelScope.launch {
        repository.saveLoan(loan.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("ऋण रिकॉर्ड सहेजा गया")
    }

    fun deleteLoan(loan: LoanEntity) = viewModelScope.launch {
        repository.deleteLoan(loan)
        postMessage("ऋण हटाया गया")
    }

    fun saveAssetLiability(item: AssetLiabilityEntity) = viewModelScope.launch {
        repository.saveAssetLiability(item.copy(spaceId = uiState.value.activeSpaceId, updatedAt = System.currentTimeMillis()))
        postMessage("संपत्ति/दायित्व सहेजा गया")
    }

    fun deleteAssetLiability(item: AssetLiabilityEntity) = viewModelScope.launch {
        repository.deleteAssetLiability(item)
        postMessage("रिकॉर्ड हटाया गया")
    }

    fun saveInsurance(item: InsuranceEntity) = viewModelScope.launch {
        repository.saveInsurance(item.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("बीमा पॉलिसी सहेजी गई")
    }

    fun deleteInsurance(item: InsuranceEntity) = viewModelScope.launch {
        repository.deleteInsurance(item)
        postMessage("बीमा पॉलिसी हटाई गई")
    }

    fun saveGoal(goal: GoalEntity) = viewModelScope.launch {
        repository.saveGoal(goal.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("वित्तीय लक्ष्य सहेजा गया")
    }

    fun deleteGoal(goal: GoalEntity) = viewModelScope.launch {
        repository.deleteGoal(goal)
        postMessage("लक्ष्य हटाया गया")
    }

    // --- Diary & Panchang Reminders ---
    fun saveDiaryEntry(entry: DiaryEntryEntity) = viewModelScope.launch {
        repository.saveDiaryEntry(entry.copy(spaceId = uiState.value.activeSpaceId))
        postMessage("दैनिक डायरी सहेजी गई")
    }

    fun deleteDiaryEntry(entry: DiaryEntryEntity) = viewModelScope.launch {
        repository.deleteDiaryEntry(entry)
        postMessage("डायरी प्रविष्टि हटाई गई")
    }

    fun saveReminder(reminder: PanchangReminderEntity, sendTestAlert: Boolean = false) = viewModelScope.launch {
        repository.saveReminder(reminder.copy(spaceId = uiState.value.activeSpaceId))
        if (sendTestAlert) {
            ReminderNotificationHelper.showReminderNotification(
                getApplication(),
                (System.currentTimeMillis() % 100000).toInt(),
                "धनवर्षा रिमाइंडर: ${reminder.title}",
                "${reminder.category} • ${reminder.dateText} ${if (reminder.note.isNotBlank()) "- ${reminder.note}" else ""}"
            )
        }
        postMessage("रिमाइंडर सहेजा गया ✓")
    }

    fun deleteReminder(reminder: PanchangReminderEntity) = viewModelScope.launch {
        repository.deleteReminder(reminder)
        postMessage("रिमाइंडर हटाया गया")
    }

    // --- Backup, Drive Folder, Export, Restore & Manual Reset ---
    fun setDriveFolderRef(ref: String) = viewModelScope.launch {
        prefsManager.setDriveFolderRef(ref)
        repository.triggerAutoBackupIfEnabled()
        postMessage("Google Drive फ़ोल्डर पता सहेजा गया")
    }

    fun setSafBackupTreeUri(uriString: String) = viewModelScope.launch {
        prefsManager.setSafBackupTreeUri(uriString)
        val ok = repository.triggerAutoBackupIfEnabled()
        postMessage(if (ok) "ऑटो-सेव फ़ोल्डर जुड़ा और बैकअप सेव हुआ ✓" else "फ़ोल्डर सहेजा गया")
    }

    fun setAutoBackupEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsManager.setAutoBackupEnabled(enabled)
        if (enabled) repository.triggerAutoBackupIfEnabled()
    }

    fun runManualBackupNow() = viewModelScope.launch {
        val ok = repository.triggerAutoBackupIfEnabled()
        postMessage(if (ok) "तत्काल लोकल व फ़ोल्डर बैकअप पूर्ण ✓" else "बैकअप विफल")
    }

    fun shareJsonVault() = viewModelScope.launch {
        val json = repository.buildVaultJson()
        BackupExportManager.shareFileViaSheet(
            getApplication(),
            "dhanvarsha_2o_vault.json",
            "application/json",
            json
        )
    }

    fun shareEncryptedVault(passphrase: String) = viewModelScope.launch {
        if (passphrase.length < 4) {
            postMessage("कम से कम 4 अक्षरों का पासवर्ड दर्ज करें")
            return@launch
        }
        val json = repository.buildVaultJson()
        val encrypted = withContext(Dispatchers.Default) {
            CryptoVaultManager.encryptAes256Gcm(json, passphrase)
        }
        BackupExportManager.shareFileViaSheet(
            getApplication(),
            "dhanvarsha_2o_encrypted.dvault.json",
            "application/json",
            encrypted
        )
    }

    fun shareCsvReport() = viewModelScope.launch {
        val state = uiState.value
        val accMap = state.accounts.associate { it.id to it.name }
        val csv = BackupExportManager.buildTransactionsCsv(state.spaceTransactions, accMap)
        BackupExportManager.shareFileViaSheet(
            getApplication(),
            "dhanvarsha_2o_passbook.csv",
            "text/csv",
            csv
        )
    }

    fun shareMahalaxmiKripaaSync() = viewModelScope.launch {
        val json = BackupExportManager.buildMahalaxmiKripaaJson(uiState.value.spaceInvestments)
        BackupExportManager.shareFileViaSheet(
            getApplication(),
            "mahalaxmi_kripaa_investments_sync.json",
            "application/json",
            json
        )
    }

    fun writeExportToUri(uri: Uri, contentBuilder: suspend () -> String, successLabel: String) = viewModelScope.launch {
        try {
            val content = contentBuilder()
            withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }
            postMessage("$successLabel सहेजा गया ✓")
        } catch (e: Exception) {
            postMessage("एक्सपोर्ट त्रुटि: ${e.localizedMessage}")
        }
    }

    fun exportApkToUri(uri: Uri) = viewModelScope.launch {
        try {
            val bytes = withContext(Dispatchers.IO) {
                BackupExportManager.exportAppApkToUri(getApplication(), uri)
            }
            val mb = String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            postMessage("dhanvarsha-2-o.apk ($mb) सफलतापूर्वक डाउनलोड/सेव हुआ ✓")
        } catch (e: Exception) {
            postMessage("APK डाउनलोड त्रुटि: ${e.localizedMessage}")
        }
    }

    fun shareAppApk() = viewModelScope.launch {
        try {
            withContext(Dispatchers.IO) {
                BackupExportManager.shareAppApkViaSheet(getApplication())
            }
        } catch (e: Exception) {
            postMessage("APK शेयर त्रुटि: ${e.localizedMessage}")
        }
    }

    suspend fun generateVaultJsonString(): String = repository.buildVaultJson()

    suspend fun generateCsvString(): String {
        val state = uiState.value
        val accMap = state.accounts.associate { it.id to it.name }
        return BackupExportManager.buildTransactionsCsv(state.spaceTransactions, accMap)
    }

    suspend fun generateMahalaxmiString(): String {
        return BackupExportManager.buildMahalaxmiKripaaJson(uiState.value.spaceInvestments)
    }

    suspend fun generateEncryptedString(passphrase: String): String {
        val json = repository.buildVaultJson()
        return withContext(Dispatchers.Default) {
            CryptoVaultManager.encryptAes256Gcm(json, passphrase)
        }
    }

    fun restoreFromUri(uri: Uri, passphrase: String? = null, onNeedsPassphrase: (String) -> Unit) = viewModelScope.launch {
        try {
            val raw = withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }
            if (raw.isNullOrBlank()) {
                postMessage("फ़ाइल खाली है")
                return@launch
            }
            if (CryptoVaultManager.isEncryptedEnvelope(raw) && passphrase.isNullOrBlank()) {
                onNeedsPassphrase(raw)
                return@launch
            }
            restoreFromRawText(raw, passphrase)
        } catch (e: Exception) {
            postMessage("फ़ाइल पढ़ने में त्रुटि: ${e.localizedMessage}")
        }
    }

    fun restoreFromRawText(raw: String, passphrase: String? = null) = viewModelScope.launch {
        val result = repository.restoreFromRawContent(raw, passphrase)
        result.onSuccess { count ->
            postMessage("Safe Pre-Restore Backup सहित $count रिकॉर्ड्स सफलतापूर्वक रिस्टोर हुए ✓")
        }.onFailure { err ->
            postMessage("रिस्टोर विफल (डेटा सुरक्षित है): ${err.localizedMessage}")
        }
    }

    fun restoreLatestInternalVault() = viewModelScope.launch {
        val raw = withContext(Dispatchers.IO) {
            BackupExportManager.readLatestInternalVault(getApplication())
        }
        if (raw.isNullOrBlank()) {
            postMessage("कोई लोकल ऑटो-बैकअप उपलब्ध नहीं")
        } else {
            restoreFromRawText(raw)
        }
    }

    fun manualResetAllData() = viewModelScope.launch {
        repository.manualResetAllData()
        postMessage("डेटा मैनुअल रूप से रीसेट किया गया (सेफ्टी बैकअप वॉल्ट में सुरक्षित)")
    }
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
