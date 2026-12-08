package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DhanvarshaDao {

    // Member Spaces
    @Query("SELECT * FROM member_spaces ORDER BY id ASC")
    fun observeSpaces(): Flow<List<MemberSpaceEntity>>

    @Query("SELECT * FROM member_spaces ORDER BY id ASC")
    suspend fun getAllSpacesSnapshot(): List<MemberSpaceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpace(space: MemberSpaceEntity): Long

    @Delete
    suspend fun deleteSpace(space: MemberSpaceEntity)

    // Accounts
    @Query("SELECT * FROM accounts ORDER BY id ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts ORDER BY id ASC")
    suspend fun getAllAccountsSnapshot(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Long): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccountEntity): Long

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Delete
    suspend fun deleteAccount(account: AccountEntity)

    // Payment Methods
    @Query("SELECT * FROM payment_methods ORDER BY id ASC")
    fun observePaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods ORDER BY id ASC")
    suspend fun getAllPaymentMethodsSnapshot(): List<PaymentMethodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaymentMethod(method: PaymentMethodEntity): Long

    @Delete
    suspend fun deletePaymentMethod(method: PaymentMethodEntity)

    // Categories
    @Query("SELECT * FROM categories ORDER BY type ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getAllCategoriesSnapshot(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity): Long

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllTransactionsSnapshot(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: TransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(tx: TransactionEntity)

    // 9 Money Jars
    @Query("SELECT * FROM money_jars ORDER BY id ASC")
    fun observeMoneyJars(): Flow<List<MoneyJarEntity>>

    @Query("SELECT * FROM money_jars ORDER BY id ASC")
    suspend fun getAllMoneyJarsSnapshot(): List<MoneyJarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMoneyJar(jar: MoneyJarEntity): Long

    // Loans
    @Query("SELECT * FROM loans ORDER BY id DESC")
    fun observeLoans(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans ORDER BY id DESC")
    suspend fun getAllLoansSnapshot(): List<LoanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoan(loan: LoanEntity): Long

    @Delete
    suspend fun deleteLoan(loan: LoanEntity)

    // Assets & Liabilities
    @Query("SELECT * FROM assets_liabilities ORDER BY kind ASC, currentValue DESC")
    fun observeAssetsLiabilities(): Flow<List<AssetLiabilityEntity>>

    @Query("SELECT * FROM assets_liabilities ORDER BY id ASC")
    suspend fun getAllAssetsLiabilitiesSnapshot(): List<AssetLiabilityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssetLiability(item: AssetLiabilityEntity): Long

    @Delete
    suspend fun deleteAssetLiability(item: AssetLiabilityEntity)

    // Insurance
    @Query("SELECT * FROM insurances ORDER BY id DESC")
    fun observeInsurances(): Flow<List<InsuranceEntity>>

    @Query("SELECT * FROM insurances ORDER BY id ASC")
    suspend fun getAllInsurancesSnapshot(): List<InsuranceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInsurance(item: InsuranceEntity): Long

    @Delete
    suspend fun deleteInsurance(item: InsuranceEntity)

    // Goals
    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY id ASC")
    suspend fun getAllGoalsSnapshot(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: GoalEntity): Long

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    // Investments
    @Query("SELECT * FROM investments ORDER BY currentValue DESC")
    fun observeInvestments(): Flow<List<InvestmentEntity>>

    @Query("SELECT * FROM investments ORDER BY id ASC")
    suspend fun getAllInvestmentsSnapshot(): List<InvestmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInvestment(investment: InvestmentEntity): Long

    @Delete
    suspend fun deleteInvestment(investment: InvestmentEntity)

    // Diary
    @Query("SELECT * FROM diary_entries ORDER BY dateMillis DESC, id DESC")
    fun observeDiaryEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries ORDER BY dateMillis DESC")
    suspend fun getAllDiarySnapshot(): List<DiaryEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiaryEntry(entry: DiaryEntryEntity): Long

    @Delete
    suspend fun deleteDiaryEntry(entry: DiaryEntryEntity)

    // Panchang & Reminders
    @Query("SELECT * FROM panchang_reminders ORDER BY isCompleted ASC, id DESC")
    fun observeReminders(): Flow<List<PanchangReminderEntity>>

    @Query("SELECT * FROM panchang_reminders ORDER BY id ASC")
    suspend fun getAllRemindersSnapshot(): List<PanchangReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: PanchangReminderEntity): Long

    @Delete
    suspend fun deleteReminder(reminder: PanchangReminderEntity)

    // Bulk clear for explicit manual reset or verified restore
    @Query("DELETE FROM transactions") suspend fun clearTransactions()
    @Query("DELETE FROM accounts") suspend fun clearAccounts()
    @Query("DELETE FROM payment_methods") suspend fun clearPaymentMethods()
    @Query("DELETE FROM categories") suspend fun clearCategories()
    @Query("DELETE FROM money_jars") suspend fun clearMoneyJars()
    @Query("DELETE FROM loans") suspend fun clearLoans()
    @Query("DELETE FROM assets_liabilities") suspend fun clearAssetsLiabilities()
    @Query("DELETE FROM insurances") suspend fun clearInsurances()
    @Query("DELETE FROM goals") suspend fun clearGoals()
    @Query("DELETE FROM investments") suspend fun clearInvestments()
    @Query("DELETE FROM diary_entries") suspend fun clearDiary()
    @Query("DELETE FROM panchang_reminders") suspend fun clearReminders()
    @Query("DELETE FROM member_spaces") suspend fun clearSpaces()
}
