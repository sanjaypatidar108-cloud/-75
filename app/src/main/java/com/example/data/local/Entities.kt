package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppThemeMode(val displayName: String, val hindiName: String) {
    GOLDEN("Premium Golden", "प्रीमियम गोल्डन"),
    DARK("Royal Dark", "रॉयल डार्क"),
    LIGHT("Pearl Light", "पर्ल लाइट")
}

enum class AccountType(
    val label: String,
    val hindiLabel: String,
    val allowsNegativeOverdraft: Boolean = false
) {
    SAVINGS("Savings", "बचत खाता"),
    CASH("Cash", "नकद"),
    WALLET("Wallet", "वॉलेट"),
    UPI_LINKED("UPI Linked", "UPI लिंक्ड"),
    CURRENT("Current A/c", "चालू खाता (OD)", allowsNegativeOverdraft = true),
    CREDIT_CARD("Credit Card", "क्रेडिट कार्ड", allowsNegativeOverdraft = true),
    UDHAR("Udhar / Borrowed", "उधार खाता", allowsNegativeOverdraft = true)
}

enum class TransactionType(val label: String, val hindiLabel: String) {
    INCOME("Income", "आय"),
    EXPENSE("Expense", "खर्च"),
    TRANSFER("Transfer", "ट्रांसफर")
}

enum class InvestmentType(val label: String, val hindiLabel: String) {
    ETF("ETF", "ईटीएफ"),
    MUTUAL_FUND("Mutual Fund", "म्यूचुअल फंड"),
    EQUITY("Equity", "शेयर / इक्विटी"),
    NPS("NPS", "एनपीएस"),
    GOLD("Gold", "सोना / गोल्ड")
}

enum class AssetKind(val label: String, val hindiLabel: String) {
    ASSET("Asset", "संपत्ति"),
    LIABILITY("Liability", "दायित्व")
}

enum class LoanDirection(val label: String, val hindiLabel: String) {
    TAKEN("Loan Taken", "लिया हुआ ऋण"),
    GIVEN("Loan Given", "दिया हुआ उधार")
}

@Entity(tableName = "member_spaces")
data class MemberSpaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String = "Primary",
    val iconTag: String = "person",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val name: String,
    val type: String, // AccountType.name
    val balance: Double = 0.0, // Current Account can go negative (Overdraft)
    val openingBalance: Double = 0.0,
    val creditLimit: Double = 0.0,
    val bankName: String = "",
    val accountNumberLast4: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // INCOME or EXPENSE
    val subcategoriesCsv: String = "", // comma-separated subcategories
    val jarCode: String = "NECESSITIES",
    val isDefault: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val type: String, // TransactionType.name
    val amount: Double,
    val accountId: Long,
    val toAccountId: Long? = null,
    val paymentMethod: String = "UPI",
    val category: String,
    val subcategory: String = "",
    val jarCode: String = "NECESSITIES",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "money_jars")
data class MoneyJarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val code: String,
    val name: String,
    val hindiName: String,
    val allocationPercent: Double,
    val monthlyBudgetLimit: Double = 0.0,
    val description: String = ""
)

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val title: String,
    val partyName: String,
    val direction: String = LoanDirection.TAKEN.name,
    val principalAmount: Double,
    val paidAmount: Double = 0.0,
    val interestRate: Double = 0.0,
    val emiAmount: Double = 0.0,
    val dueDayOfMonth: Int = 5,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "assets_liabilities")
data class AssetLiabilityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val name: String,
    val kind: String = AssetKind.ASSET.name,
    val category: String = "Property",
    val currentValue: Double,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "insurances")
data class InsuranceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val policyName: String,
    val insurer: String,
    val policyType: String = "Term Life",
    val policyNumber: String = "",
    val sumAssured: Double,
    val premiumAmount: Double,
    val frequency: String = "Yearly",
    val renewalDateText: String = "",
    val notes: String = ""
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val targetDateText: String = "",
    val priority: String = "High",
    val notes: String = ""
)

@Entity(tableName = "investments")
data class InvestmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val name: String,
    val symbol: String = "",
    val type: String = InvestmentType.MUTUAL_FUND.name,
    val units: Double = 1.0,
    val avgBuyPrice: Double = 0.0,
    val currentPrice: Double = 0.0,
    val investedAmount: Double,
    val currentValue: Double,
    val platform: String = "",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val title: String,
    val content: String,
    val mood: String = "शुभ / Grateful",
    val amountHighlight: Double = 0.0,
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "panchang_reminders")
data class PanchangReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spaceId: Long = 1L,
    val title: String,
    val category: String = "Pushya Nakshatra",
    val dateText: String,
    val amount: Double = 0.0,
    val note: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
