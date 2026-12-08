package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.domain.util.BackupExportManager
import com.example.domain.util.CryptoVaultManager
import com.example.domain.util.VaultSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DhanvarshaRepository(
    private val context: Context,
    private val dao: DhanvarshaDao,
    val preferences: PreferencesManager
) {
    val spaces: Flow<List<MemberSpaceEntity>> = dao.observeSpaces()
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val paymentMethods: Flow<List<PaymentMethodEntity>> = dao.observePaymentMethods()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val moneyJars: Flow<List<MoneyJarEntity>> = dao.observeMoneyJars()
    val loans: Flow<List<LoanEntity>> = dao.observeLoans()
    val assetsLiabilities: Flow<List<AssetLiabilityEntity>> = dao.observeAssetsLiabilities()
    val insurances: Flow<List<InsuranceEntity>> = dao.observeInsurances()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val investments: Flow<List<InvestmentEntity>> = dao.observeInvestments()
    val diaryEntries: Flow<List<DiaryEntryEntity>> = dao.observeDiaryEntries()
    val reminders: Flow<List<PanchangReminderEntity>> = dao.observeReminders()

    /**
     * Runs strictly once on first launch. Never overwrites or resets existing user data.
     */
    suspend fun ensureInitializedOnce() = withContext(Dispatchers.IO) {
        val prefs = preferences.getSnapshot()
        if (prefs.hasSeededDefaults && dao.getAllSpacesSnapshot().isNotEmpty()) return@withContext

        if (dao.getAllSpacesSnapshot().isEmpty()) {
            val primaryId = dao.upsertSpace(
                MemberSpaceEntity(id = 1L, name = "मेरा परिवार / Personal", role = "Primary", iconTag = "home")
            )
            preferences.setActiveSpaceId(primaryId)
        }

        if (dao.getAllAccountsSnapshot().isEmpty()) {
            val defaultAccounts = listOf(
                AccountEntity(spaceId = 1L, name = "Cash Wallet", type = AccountType.CASH.name, balance = 0.0),
                AccountEntity(spaceId = 1L, name = "Primary Savings Bank", type = AccountType.SAVINGS.name, balance = 0.0),
                AccountEntity(spaceId = 1L, name = "UPI Linked Bank", type = AccountType.UPI_LINKED.name, balance = 0.0),
                AccountEntity(spaceId = 1L, name = "Business Current A/c", type = AccountType.CURRENT.name, balance = 0.0, notes = "Overdraft (-ve) supported")
            )
            defaultAccounts.forEach { dao.upsertAccount(it) }
        }

        if (dao.getAllPaymentMethodsSnapshot().isEmpty()) {
            listOf(
                PaymentMethodEntity(name = "UPI", code = "UPI", isDefault = true),
                PaymentMethodEntity(name = "Cash", code = "CASH", isDefault = true),
                PaymentMethodEntity(name = "Debit Card", code = "DEBIT", isDefault = true),
                PaymentMethodEntity(name = "Credit Card", code = "CREDIT", isDefault = true),
                PaymentMethodEntity(name = "Net Banking / IMPS", code = "NETBANK", isDefault = true),
                PaymentMethodEntity(name = "Cheque / Auto-Debit", code = "CHEQUE", isDefault = true)
            ).forEach { dao.upsertPaymentMethod(it) }
        }

        if (dao.getAllCategoriesSnapshot().isEmpty()) {
            listOf(
                CategoryEntity(name = "Salary & Income", type = TransactionType.INCOME.name, subcategoriesCsv = "Monthly Salary,Bonus,Incentive", jarCode = "NECESSITIES", isDefault = true),
                CategoryEntity(name = "Business Profit", type = TransactionType.INCOME.name, subcategoriesCsv = "Sales,Consulting,Commission", jarCode = "FREEDOM", isDefault = true),
                CategoryEntity(name = "Dividends & Interest", type = TransactionType.INCOME.name, subcategoriesCsv = "Bank Interest,ETF Dividend,Rent", jarCode = "FREEDOM", isDefault = true),
                CategoryEntity(name = "Groceries & Home", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Vegetables,Ration,Milk,Utilities", jarCode = "NECESSITIES", isDefault = true),
                CategoryEntity(name = "Bills & Recharge", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Electricity,Mobile,Broadband,Gas", jarCode = "NECESSITIES", isDefault = true),
                CategoryEntity(name = "Transport & Fuel", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Petrol,Metro,Cab,Service", jarCode = "NECESSITIES", isDefault = true),
                CategoryEntity(name = "Health & Medical", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Medicine,Doctor,Lab Test", jarCode = "EMERGENCY", isDefault = true),
                CategoryEntity(name = "Education & Books", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Fees,Courses,Books", jarCode = "EDUCATION", isDefault = true),
                CategoryEntity(name = "Family & Festivals", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Puja,Gifts,Events,Clothes", jarCode = "FESTIVALS", isDefault = true),
                CategoryEntity(name = "Investment & Gold", type = TransactionType.EXPENSE.name, subcategoriesCsv = "SIP,ETF,Gold Coin,NPS", jarCode = "FREEDOM", isDefault = true),
                CategoryEntity(name = "EMI & Loan Payment", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Home EMI,Car EMI,Udhar Return", jarCode = "LONG_TERM", isDefault = true),
                CategoryEntity(name = "Charity & Daan", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Temple,Donation,Seva", jarCode = "GIVE", isDefault = true),
                CategoryEntity(name = "Lifestyle & Dining", type = TransactionType.EXPENSE.name, subcategoriesCsv = "Dining,Movies,Travel", jarCode = "PLAY", isDefault = true)
            ).forEach { dao.upsertCategory(it) }
        }

        if (dao.getAllMoneyJarsSnapshot().isEmpty()) {
            seedNineMoneyJars(1L)
        }

        preferences.markDefaultsSeeded(true)
        triggerAutoBackupIfEnabled()
    }

    private suspend fun seedNineMoneyJars(spaceId: Long) {
        val jars = listOf(
            MoneyJarEntity(spaceId = spaceId, code = "NECESSITIES", name = "Necessities", hindiName = "आवश्यक खर्च", allocationPercent = 40.0, description = "Home, groceries, bills & daily living"),
            MoneyJarEntity(spaceId = spaceId, code = "FREEDOM", name = "Financial Freedom", hindiName = "वित्तीय स्वतंत्रता", allocationPercent = 15.0, description = "SIP, ETF, Equity & Gold wealth creation"),
            MoneyJarEntity(spaceId = spaceId, code = "LONG_TERM", name = "Long-Term Savings", hindiName = "दीर्घकालिक बचत", allocationPercent = 10.0, description = "Big purchases, home & future reserve"),
            MoneyJarEntity(spaceId = spaceId, code = "EMERGENCY", name = "Emergency & Health", hindiName = "आपातकालीन निधि", allocationPercent = 10.0, description = "Medical buffer & 6-month safety fund"),
            MoneyJarEntity(spaceId = spaceId, code = "EDUCATION", name = "Education & Growth", hindiName = "शिक्षा व कौशल", allocationPercent = 5.0, description = "Courses, books, children's learning"),
            MoneyJarEntity(spaceId = spaceId, code = "PLAY", name = "Play & Lifestyle", hindiName = "मनोरंजन व जीवनशैली", allocationPercent = 5.0, description = "Guilt-free dining, travel & joy"),
            MoneyJarEntity(spaceId = spaceId, code = "FESTIVALS", name = "Family & Festivals", hindiName = "परिवार व त्यौहार", allocationPercent = 5.0, description = "Diwali, gifts, family celebrations"),
            MoneyJarEntity(spaceId = spaceId, code = "GIVE", name = "Give & Seva", hindiName = "दान व सेवा", allocationPercent = 5.0, description = "Charity, temple & helping others"),
            MoneyJarEntity(spaceId = spaceId, code = "WEALTH_RESERVE", name = "Golden Reserve", hindiName = "स्वर्ण संचय", allocationPercent = 5.0, description = "Pushya Nakshatra gold & opportunity fund")
        )
        jars.forEach { dao.upsertMoneyJar(it) }
    }

    // --- Spaces ---
    suspend fun saveSpace(space: MemberSpaceEntity) = withContext(Dispatchers.IO) {
        val newId = dao.upsertSpace(space)
        if (space.id == 0L) {
            seedNineMoneyJars(newId)
        }
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteSpace(space: MemberSpaceEntity) = withContext(Dispatchers.IO) {
        if (dao.getAllSpacesSnapshot().size > 1) {
            dao.deleteSpace(space)
            val remaining = dao.getAllSpacesSnapshot().firstOrNull()
            if (remaining != null) preferences.setActiveSpaceId(remaining.id)
            triggerAutoBackupIfEnabled()
        }
    }

    // --- Accounts ---
    suspend fun saveAccount(account: AccountEntity) = withContext(Dispatchers.IO) {
        dao.upsertAccount(account)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteAccount(account: AccountEntity) = withContext(Dispatchers.IO) {
        dao.deleteAccount(account)
        triggerAutoBackupIfEnabled()
    }

    // --- Payment Methods & Categories ---
    suspend fun savePaymentMethod(method: PaymentMethodEntity) = withContext(Dispatchers.IO) {
        dao.upsertPaymentMethod(method)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deletePaymentMethod(method: PaymentMethodEntity) = withContext(Dispatchers.IO) {
        dao.deletePaymentMethod(method)
        triggerAutoBackupIfEnabled()
    }

    suspend fun saveCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        dao.upsertCategory(category)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        dao.deleteCategory(category)
        triggerAutoBackupIfEnabled()
    }

    // --- Transactions with Ledger Balance Synchronization (Overdraft supported on Current/CC/Udhar) ---
    suspend fun addTransaction(tx: TransactionEntity) = withContext(Dispatchers.IO) {
        dao.upsertTransaction(tx)
        applyBalanceDelta(tx, multiplier = 1.0)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteTransaction(tx: TransactionEntity) = withContext(Dispatchers.IO) {
        dao.deleteTransaction(tx)
        applyBalanceDelta(tx, multiplier = -1.0)
        triggerAutoBackupIfEnabled()
    }

    private suspend fun applyBalanceDelta(tx: TransactionEntity, multiplier: Double) {
        val fromAcc = dao.getAccountById(tx.accountId) ?: return
        when (tx.type) {
            TransactionType.INCOME.name -> {
                dao.updateAccount(fromAcc.copy(balance = fromAcc.balance + tx.amount * multiplier))
            }
            TransactionType.EXPENSE.name -> {
                // Current Account, Credit Card, and Udhar freely support negative/overdraft balances
                dao.updateAccount(fromAcc.copy(balance = fromAcc.balance - tx.amount * multiplier))
            }
            TransactionType.TRANSFER.name -> {
                dao.updateAccount(fromAcc.copy(balance = fromAcc.balance - tx.amount * multiplier))
                val toId = tx.toAccountId
                if (toId != null) {
                    val toAcc = dao.getAccountById(toId)
                    if (toAcc != null) {
                        dao.updateAccount(toAcc.copy(balance = toAcc.balance + tx.amount * multiplier))
                    }
                }
            }
        }
    }

    // --- Money Jars ---
    suspend fun saveMoneyJar(jar: MoneyJarEntity) = withContext(Dispatchers.IO) {
        dao.upsertMoneyJar(jar)
        triggerAutoBackupIfEnabled()
    }

    // --- Loans ---
    suspend fun saveLoan(loan: LoanEntity) = withContext(Dispatchers.IO) {
        dao.upsertLoan(loan)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteLoan(loan: LoanEntity) = withContext(Dispatchers.IO) {
        dao.deleteLoan(loan)
        triggerAutoBackupIfEnabled()
    }

    // --- Assets & Liabilities ---
    suspend fun saveAssetLiability(item: AssetLiabilityEntity) = withContext(Dispatchers.IO) {
        dao.upsertAssetLiability(item)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteAssetLiability(item: AssetLiabilityEntity) = withContext(Dispatchers.IO) {
        dao.deleteAssetLiability(item)
        triggerAutoBackupIfEnabled()
    }

    // --- Insurances ---
    suspend fun saveInsurance(item: InsuranceEntity) = withContext(Dispatchers.IO) {
        dao.upsertInsurance(item)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteInsurance(item: InsuranceEntity) = withContext(Dispatchers.IO) {
        dao.deleteInsurance(item)
        triggerAutoBackupIfEnabled()
    }

    // --- Goals ---
    suspend fun saveGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        dao.upsertGoal(goal)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        dao.deleteGoal(goal)
        triggerAutoBackupIfEnabled()
    }

    // --- Investments ---
    suspend fun saveInvestment(investment: InvestmentEntity) = withContext(Dispatchers.IO) {
        dao.upsertInvestment(investment)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteInvestment(investment: InvestmentEntity) = withContext(Dispatchers.IO) {
        dao.deleteInvestment(investment)
        triggerAutoBackupIfEnabled()
    }

    // --- Diary ---
    suspend fun saveDiaryEntry(entry: DiaryEntryEntity) = withContext(Dispatchers.IO) {
        dao.upsertDiaryEntry(entry)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteDiaryEntry(entry: DiaryEntryEntity) = withContext(Dispatchers.IO) {
        dao.deleteDiaryEntry(entry)
        triggerAutoBackupIfEnabled()
    }

    // --- Reminders ---
    suspend fun saveReminder(reminder: PanchangReminderEntity) = withContext(Dispatchers.IO) {
        dao.upsertReminder(reminder)
        triggerAutoBackupIfEnabled()
    }

    suspend fun deleteReminder(reminder: PanchangReminderEntity) = withContext(Dispatchers.IO) {
        dao.deleteReminder(reminder)
        triggerAutoBackupIfEnabled()
    }

    // --- Vault Snapshot, Auto-Backup, Safe Pre-Restore & Manual Reset ---
    suspend fun buildFullSnapshot(): VaultSnapshot = withContext(Dispatchers.IO) {
        VaultSnapshot(
            spaces = dao.getAllSpacesSnapshot(),
            accounts = dao.getAllAccountsSnapshot(),
            paymentMethods = dao.getAllPaymentMethodsSnapshot(),
            categories = dao.getAllCategoriesSnapshot(),
            transactions = dao.getAllTransactionsSnapshot(),
            moneyJars = dao.getAllMoneyJarsSnapshot(),
            loans = dao.getAllLoansSnapshot(),
            assetsLiabilities = dao.getAllAssetsLiabilitiesSnapshot(),
            insurances = dao.getAllInsurancesSnapshot(),
            goals = dao.getAllGoalsSnapshot(),
            investments = dao.getAllInvestmentsSnapshot(),
            diaryEntries = dao.getAllDiarySnapshot(),
            reminders = dao.getAllRemindersSnapshot()
        )
    }

    suspend fun buildVaultJson(): String = withContext(Dispatchers.IO) {
        BackupExportManager.serializeVaultToJson(buildFullSnapshot())
    }

    suspend fun triggerAutoBackupIfEnabled(): Boolean = withContext(Dispatchers.IO) {
        val prefs = preferences.getSnapshot()
        if (!prefs.autoBackupEnabled) return@withContext false
        return@withContext try {
            val json = buildVaultJson()
            BackupExportManager.saveInternalAutoBackup(context, json)
            var targetLabel = "Local Vault"
            if (prefs.safBackupTreeUri.isNotBlank()) {
                val safOk = BackupExportManager.writeToSafFolderIfConfigured(
                    context,
                    prefs.safBackupTreeUri,
                    "dhanvarsha_2o_auto_backup.json",
                    json
                )
                if (safOk) {
                    targetLabel = if (prefs.driveFolderRef.isNotBlank()) {
                        "Local + Synced Folder (${prefs.driveFolderRef.take(18)})"
                    } else {
                        "Local + Synced Folder"
                    }
                }
            }
            preferences.recordAutoBackup(System.currentTimeMillis(), targetLabel)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Restores a JSON or AES-256-GCM encrypted vault with automatic Safe Pre-Restore Backup first.
     */
    suspend fun restoreFromRawContent(rawContent: String, passphrase: String? = null): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val jsonText = if (CryptoVaultManager.isEncryptedEnvelope(rawContent)) {
                require(!passphrase.isNullOrBlank()) { "Passphrase required for AES-256 encrypted vault" }
                CryptoVaultManager.decryptAes256Gcm(rawContent, passphrase)
            } else {
                rawContent
            }
            val parsed = BackupExportManager.deserializeVaultFromJson(jsonText)

            // Mandatory Safe Pre-Restore Backup before touching live DB
            val currentJson = buildVaultJson()
            BackupExportManager.savePreRestoreSafetyBackup(context, currentJson)

            clearAllTablesInternal()

            parsed.spaces.forEach { dao.upsertSpace(it) }
            parsed.accounts.forEach { dao.upsertAccount(it) }
            parsed.paymentMethods.forEach { dao.upsertPaymentMethod(it) }
            parsed.categories.forEach { dao.upsertCategory(it) }
            parsed.transactions.forEach { dao.upsertTransaction(it) }
            parsed.moneyJars.forEach { dao.upsertMoneyJar(it) }
            parsed.loans.forEach { dao.upsertLoan(it) }
            parsed.assetsLiabilities.forEach { dao.upsertAssetLiability(it) }
            parsed.insurances.forEach { dao.upsertInsurance(it) }
            parsed.goals.forEach { dao.upsertGoal(it) }
            parsed.investments.forEach { dao.upsertInvestment(it) }
            parsed.diaryEntries.forEach { dao.upsertDiaryEntry(it) }
            parsed.reminders.forEach { dao.upsertReminder(it) }

            val firstSpaceId = parsed.spaces.firstOrNull()?.id ?: 1L
            preferences.setActiveSpaceId(firstSpaceId)
            preferences.markDefaultsSeeded(true)
            triggerAutoBackupIfEnabled()

            parsed.transactions.size + parsed.accounts.size + parsed.investments.size
        }
    }

    /**
     * Explicit Manual Data Reset (only triggered after user 2-step confirmation).
     */
    suspend fun manualResetAllData() = withContext(Dispatchers.IO) {
        // Save a final safety backup in internal vault even on manual reset
        val currentJson = buildVaultJson()
        BackupExportManager.savePreRestoreSafetyBackup(context, currentJson)

        clearAllTablesInternal()
        preferences.markDefaultsSeeded(false)
        ensureInitializedOnce()
    }

    private suspend fun clearAllTablesInternal() {
        dao.clearTransactions()
        dao.clearAccounts()
        dao.clearPaymentMethods()
        dao.clearCategories()
        dao.clearMoneyJars()
        dao.clearLoans()
        dao.clearAssetsLiabilities()
        dao.clearInsurances()
        dao.clearGoals()
        dao.clearInvestments()
        dao.clearDiary()
        dao.clearReminders()
        dao.clearSpaces()
    }
}
