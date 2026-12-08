package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.*
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState

@Composable
fun AccountsAndMethodsScreen(
    state: DhanvarshaUiState,
    onSaveAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onSaveMethod: (name: String, code: String, id: Long) -> Unit,
    onDeleteMethod: (PaymentMethodEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val privacy = state.preferences.privacyShieldEnabled
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }

    var editingMethod by remember { mutableStateOf<PaymentMethodEntity?>(null) }
    var showMethodDialog by remember { mutableStateOf(false) }

    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("accounts_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("खाते (${state.spaceAccounts.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("भुगतान माध्यम") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("कैटेगरी") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldenSurfaceCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            borderColor = gold.goldAccent
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("कुल खाता शेष • Total Liquid Balance", style = MaterialTheme.typography.labelLarge)
                                    CurrencyText(
                                        amount = state.totalAccountsBalance,
                                        privacyHidden = privacy,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (state.totalAccountsBalance < 0) gold.overdraftColor else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "Current Account, Credit Card व Udhar में -ve Overdraft समर्थित",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        editingAccount = null
                                        showAccountDialog = true
                                    },
                                    modifier = Modifier.testTag("add_account_btn")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add Account")
                                }
                            }
                        }
                    }

                    items(state.spaceAccounts, key = { it.id }) { acc ->
                        val typeEnum = AccountType.entries.find { it.name == acc.type } ?: AccountType.SAVINGS
                        val isOverdraft = acc.balance < 0.0
                        GoldenSurfaceCard(
                            borderColor = if (isOverdraft) gold.overdraftColor else MaterialTheme.colorScheme.outline,
                            onClick = {
                                editingAccount = acc
                                showAccountDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(acc.name, style = MaterialTheme.typography.titleMedium)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = typeEnum.hindiLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (isOverdraft) {
                                            Text(
                                                text = "OVERDRAFT",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(gold.overdraftColor)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (acc.bankName.isNotBlank() || acc.accountNumberLast4.isNotBlank()) {
                                        Text(
                                            text = "${acc.bankName} ${if (acc.accountNumberLast4.isNotBlank()) "••${acc.accountNumberLast4}" else ""}".trim(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (acc.creditLimit > 0.0) {
                                        Text(
                                            text = "Limit: ${com.example.domain.util.IndianCurrencyFormatter.format(acc.creditLimit, privacy)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    CurrencyText(
                                        amount = acc.balance,
                                        privacyHidden = privacy,
                                        color = if (isOverdraft) gold.overdraftColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Row {
                                        IconButton(onClick = { editingAccount = acc; showAccountDialog = true }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit account", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteAccount(acc) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete account", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "भुगतान माध्यम • Payment Methods",
                            subtitle = "Payment Accounts से अलग स्वतंत्र CRUD प्रबंधन",
                            actionText = "+ नया जोड़ें",
                            onActionClick = { editingMethod = null; showMethodDialog = true }
                        )
                    }
                    items(state.paymentMethods, key = { it.id }) { m ->
                        GoldenSurfaceCard(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(m.name, style = MaterialTheme.typography.titleMedium)
                                        Text("Code: ${m.code}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingMethod = m; showMethodDialog = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit method")
                                    }
                                    IconButton(onClick = { onDeleteMethod(m) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete method")
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "कैटेगरी व सबकैटेगरी",
                            subtitle = "आय और खर्च श्रेणियों का पूर्ण प्रबंधन",
                            actionText = "+ कैटेगरी",
                            onActionClick = { editingCategory = null; showCategoryDialog = true }
                        )
                    }
                    items(state.categories, key = { it.id }) { cat ->
                        val isInc = cat.type == TransactionType.INCOME.name
                        GoldenSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = if (isInc) "आय" else "खर्च",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isInc) gold.incomeColor else gold.expenseColor
                                        )
                                    }
                                    if (cat.subcategoriesCsv.isNotBlank()) {
                                        Text(
                                            text = cat.subcategoriesCsv,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingCategory = cat; showCategoryDialog = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit category")
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete category")
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showAccountDialog) {
        AccountEditorDialog(
            initial = editingAccount,
            onDismiss = { showAccountDialog = false },
            onSave = {
                onSaveAccount(it)
                showAccountDialog = false
            }
        )
    }

    if (showMethodDialog) {
        PaymentMethodDialog(
            initial = editingMethod,
            onDismiss = { showMethodDialog = false },
            onSave = { name, code ->
                onSaveMethod(name, code, editingMethod?.id ?: 0L)
                showMethodDialog = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            jars = state.spaceJars,
            onDismiss = { showCategoryDialog = false },
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            }
        )
    }
}

@Composable
private fun AccountEditorDialog(
    initial: AccountEntity?,
    onDismiss: () -> Unit,
    onSave: (AccountEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var selectedType by remember {
        mutableStateOf(AccountType.entries.find { it.name == initial?.type } ?: AccountType.SAVINGS)
    }
    var balance by remember { mutableDoubleStateOf(initial?.balance ?: 0.0) }
    var creditLimit by remember { mutableDoubleStateOf(initial?.creditLimit ?: 0.0) }
    var bankName by remember { mutableStateOf(initial?.bankName ?: "") }
    var last4 by remember { mutableStateOf(initial?.accountNumberLast4 ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नया खाता जोड़ें" else "खाता संपादित करें") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("खाते का नाम (उदा. HDFC Current)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("खाते का प्रकार • Account Type", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AccountType.entries) { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.label) }
                        )
                    }
                }
                if (selectedType.allowsNegativeOverdraft) {
                    Text(
                        text = "✓ Overdraft (-ve) बैलेंस अनुमत है (कैलकुलेटर में +/- OD बटन उपयोग करें)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                GoldenAmountField(
                    label = "वर्तमान बैलेंस (₹)",
                    value = balance,
                    onValueChange = { balance = it },
                    allowNegative = selectedType.allowsNegativeOverdraft,
                    testTag = "account_balance_field"
                )
                if (selectedType == AccountType.CREDIT_CARD || selectedType == AccountType.CURRENT) {
                    GoldenAmountField(
                        label = if (selectedType == AccountType.CURRENT) "Overdraft Limit (₹)" else "Credit Limit (₹)",
                        value = creditLimit,
                        onValueChange = { creditLimit = it },
                        testTag = "account_limit_field"
                    )
                }
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("बैंक / संस्थान का नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = last4,
                    onValueChange = { if (it.length <= 4) last4 = it },
                    label = { Text("अंतिम 4 अंक (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            (initial ?: AccountEntity(name = name, type = selectedType.name)).copy(
                                name = name.trim(),
                                type = selectedType.name,
                                balance = balance,
                                openingBalance = initial?.openingBalance ?: balance,
                                creditLimit = creditLimit,
                                bankName = bankName.trim(),
                                accountNumberLast4 = last4.trim()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun PaymentMethodDialog(
    initial: PaymentMethodEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var code by remember { mutableStateOf(initial?.code ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नया भुगतान माध्यम" else "माध्यम संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("नाम (उदा. PhonePe UPI, RuPay)") }, singleLine = true)
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("शॉर्ट कोड (उदा. UPI)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, code) }, enabled = name.isNotBlank()) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun CategoryEditorDialog(
    initial: CategoryEntity?,
    jars: List<MoneyJarEntity>,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: TransactionType.EXPENSE.name) }
    var subcats by remember { mutableStateOf(initial?.subcategoriesCsv ?: "") }
    var jarCode by remember { mutableStateOf(initial?.jarCode ?: "NECESSITIES") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नई कैटेगरी" else "कैटेगरी संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("कैटेगरी का नाम") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == TransactionType.EXPENSE.name, onClick = { type = TransactionType.EXPENSE.name }, label = { Text("खर्च / Expense") })
                    FilterChip(selected = type == TransactionType.INCOME.name, onClick = { type = TransactionType.INCOME.name }, label = { Text("आय / Income") })
                }
                OutlinedTextField(
                    value = subcats,
                    onValueChange = { subcats = it },
                    label = { Text("सबकैटेगरी (कॉमा से अलग करें)") },
                    placeholder = { Text("उदा. दूध, सब्ज़ी, राशन") }
                )
                if (jars.isNotEmpty()) {
                    Text("डिफ़ॉल्ट मनी जार", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(jars) { j ->
                            FilterChip(selected = jarCode == j.code, onClick = { jarCode = j.code }, label = { Text(j.hindiName) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            (initial ?: CategoryEntity(name = name, type = type)).copy(
                                name = name.trim(),
                                type = type,
                                subcategoriesCsv = subcats.trim(),
                                jarCode = jarCode
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}
