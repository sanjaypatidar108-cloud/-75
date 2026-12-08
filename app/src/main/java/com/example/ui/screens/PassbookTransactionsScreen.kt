package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.*
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState

@Composable
fun PassbookTransactionsScreen(
    state: DhanvarshaUiState,
    onAddTransactionClick: (TransactionType) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val privacy = state.preferences.privacyShieldEnabled
    val accNames = remember(state.accounts) { state.accounts.associate { it.id to it.name } }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("ALL") }
    var selectedAccountId by remember { mutableStateOf<Long?>(null) }
    var visibleMonthsCount by remember { mutableIntStateOf(3) } // Lazy monthly loading

    val filtered = remember(state.spaceTransactions, searchQuery, selectedTypeFilter, selectedAccountId) {
        state.spaceTransactions.filter { tx ->
            val matchesType = selectedTypeFilter == "ALL" || tx.type == selectedTypeFilter
            val matchesAcc = selectedAccountId == null || tx.accountId == selectedAccountId || tx.toAccountId == selectedAccountId
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                tx.category.lowercase().contains(q) ||
                tx.subcategory.lowercase().contains(q) ||
                tx.note.lowercase().contains(q) ||
                tx.paymentMethod.lowercase().contains(q)
            matchesType && matchesAcc && matchesQuery
        }
    }

    // Running Passbook balance computation (newest to oldest)
    val runningBalances = remember(filtered, state.totalAccountsBalance, selectedAccountId, state.spaceAccounts) {
        val map = mutableMapOf<Long, Double>()
        var cursorBal = if (selectedAccountId != null) {
            state.spaceAccounts.find { it.id == selectedAccountId }?.balance ?: 0.0
        } else {
            state.totalAccountsBalance
        }
        filtered.forEach { tx ->
            map[tx.id] = cursorBal
            when (tx.type) {
                TransactionType.INCOME.name -> cursorBal -= tx.amount
                TransactionType.EXPENSE.name -> cursorBal += tx.amount
                TransactionType.TRANSFER.name -> {
                    if (selectedAccountId != null) {
                        if (tx.accountId == selectedAccountId) cursorBal += tx.amount
                        else if (tx.toAccountId == selectedAccountId) cursorBal -= tx.amount
                    }
                }
            }
        }
        map
    }

    val groupedByMonth = remember(filtered) {
        filtered.groupBy { IndianCurrencyFormatter.formatMonthYear(it.dateMillis) }.entries.toList()
    }
    val visibleMonthGroups = groupedByMonth.take(visibleMonthsCount)

    val filteredIncome = filtered.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amount }
    val filteredExpense = filtered.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("passbook_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeaderRow(
                title = "पासबुक व लेनदेन • Passbook",
                subtitle = "${filtered.size} एंट्रीज़ • मासिक लेज़ी लोडिंग"
            )
        }

        // Summary Strip
        item {
            GoldenSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("कुल आय", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(filteredIncome, privacy, color = gold.incomeColor)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("कुल खर्च", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(filteredExpense, privacy, color = gold.expenseColor)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("शुद्ध बचत", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(
                            filteredIncome - filteredExpense,
                            privacy,
                            color = if (filteredIncome >= filteredExpense) gold.incomeColor else gold.expenseColor
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("कैटेगरी, नोट या भुगतान माध्यम खोजें...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("passbook_search_input")
            )
        }

        // Type Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val typeOptions = listOf("ALL" to "सभी", TransactionType.INCOME.name to "आय", TransactionType.EXPENSE.name to "खर्च", TransactionType.TRANSFER.name to "ट्रांसफर")
                items(typeOptions) { (key, label) ->
                    FilterChip(
                        selected = selectedTypeFilter == key,
                        onClick = { selectedTypeFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Account Filter Chips
        if (state.spaceAccounts.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedAccountId == null,
                            onClick = { selectedAccountId = null },
                            label = { Text("All Accounts") }
                        )
                    }
                    items(state.spaceAccounts, key = { it.id }) { acc ->
                        FilterChip(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = if (selectedAccountId == acc.id) null else acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyGoldenState(
                    icon = Icons.Filled.MenuBook,
                    title = "कोई पासबुक रिकॉर्ड नहीं मिला",
                    subtitle = "नई आय, खर्च या ट्रांसफर एंट्री जोड़ने के लिए नीचे बटन दबाएं।",
                    actionLabel = "+ नई एंट्री जोड़ें",
                    onAction = { onAddTransactionClick(TransactionType.EXPENSE) }
                )
            }
        } else {
            visibleMonthGroups.forEach { (monthTitle, monthTxs) ->
                val monthInc = monthTxs.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amount }
                val monthExp = monthTxs.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }
                item(key = "header_$monthTitle") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "+${IndianCurrencyFormatter.formatCompact(monthInc, privacy)}  −${IndianCurrencyFormatter.formatCompact(monthExp, privacy)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(monthTxs, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        accountName = accNames[tx.accountId] ?: "Account",
                        toAccountName = tx.toAccountId?.let { accNames[it] },
                        privacyHidden = privacy,
                        runningBalance = runningBalances[tx.id],
                        onDelete = { onDeleteTransaction(tx) }
                    )
                }
            }

            if (groupedByMonth.size > visibleMonthsCount) {
                item {
                    OutlinedButton(
                        onClick = { visibleMonthsCount += 3 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("load_more_months_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("पिछले और महीने लोड करें (${groupedByMonth.size - visibleMonthsCount} शेष)")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(84.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    state: DhanvarshaUiState,
    initialType: TransactionType,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var txType by remember { mutableStateOf(initialType) }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var selectedAccountId by remember { mutableStateOf(state.spaceAccounts.firstOrNull()?.id ?: 0L) }
    var toAccountId by remember { mutableStateOf(state.spaceAccounts.getOrNull(1)?.id ?: state.spaceAccounts.firstOrNull()?.id ?: 0L) }
    var selectedMethod by remember { mutableStateOf(state.paymentMethods.firstOrNull()?.name ?: "UPI") }

    val matchingCategories = remember(state.categories, txType) {
        val target = if (txType == TransactionType.INCOME) TransactionType.INCOME.name else TransactionType.EXPENSE.name
        state.categories.filter { it.type == target }
    }
    var selectedCategory by remember(txType) { mutableStateOf(matchingCategories.firstOrNull()?.name ?: if (txType == TransactionType.TRANSFER) "Account Transfer" else "General") }
    var selectedSubcategory by remember { mutableStateOf("") }
    var selectedJarCode by remember(selectedCategory) {
        mutableStateOf(matchingCategories.find { it.name == selectedCategory }?.jarCode ?: "NECESSITIES")
    }
    var note by remember { mutableStateOf("") }

    val activeCatObj = matchingCategories.find { it.name == selectedCategory }
    val subcats = remember(activeCatObj) {
        activeCatObj?.subcategoriesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "नई लेनदेन एंट्री • Add Transaction",
                style = MaterialTheme.typography.headlineSmall
            )

            // Type Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TransactionType.entries.forEach { t ->
                    FilterChip(
                        selected = txType == t,
                        onClick = { txType = t },
                        label = { Text("${t.hindiLabel} / ${t.label}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Universal Golden Calculator Amount Field
            GoldenAmountField(
                label = "राशि • Amount (₹)",
                value = amount,
                onValueChange = { amount = it },
                allowNegative = false,
                testTag = "tx_amount_field"
            )

            // Account Selector
            Text("खाता चुनें • From Account", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.spaceAccounts, key = { it.id }) { acc ->
                    FilterChip(
                        selected = selectedAccountId == acc.id,
                        onClick = { selectedAccountId = acc.id },
                        label = { Text(acc.name) }
                    )
                }
            }

            if (txType == TransactionType.TRANSFER && state.spaceAccounts.size > 1) {
                Text("लक्ष्य खाता • To Account", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.spaceAccounts.filter { it.id != selectedAccountId }, key = { it.id }) { acc ->
                        FilterChip(
                            selected = toAccountId == acc.id,
                            onClick = { toAccountId = acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            }

            // Payment Method Selector
            Text("भुगतान माध्यम • Payment Method", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.paymentMethods, key = { it.id }) { m ->
                    FilterChip(
                        selected = selectedMethod == m.name,
                        onClick = { selectedMethod = m.name },
                        label = { Text(m.name) }
                    )
                }
            }

            // Category & Subcategory (for Income / Expense)
            if (txType != TransactionType.TRANSFER) {
                Text("कैटेगरी • Category", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchingCategories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = {
                                selectedCategory = cat.name
                                selectedSubcategory = ""
                                selectedJarCode = cat.jarCode
                            },
                            label = { Text(cat.name) }
                        )
                    }
                }

                if (subcats.isNotEmpty()) {
                    Text("सबकैटेगरी • Subcategory", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subcats) { sub ->
                            FilterChip(
                                selected = selectedSubcategory == sub,
                                onClick = { selectedSubcategory = if (selectedSubcategory == sub) "" else sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                }

                if (txType == TransactionType.EXPENSE && state.spaceJars.isNotEmpty()) {
                    Text("9 मनी जार लिंक • Money Jar", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.spaceJars, key = { it.id }) { jar ->
                            FilterChip(
                                selected = selectedJarCode == jar.code,
                                onClick = { selectedJarCode = jar.code },
                                label = { Text(jar.hindiName) }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("विवरण / नोट (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (amount > 0.0 && selectedAccountId != 0L) {
                        onSave(
                            TransactionEntity(
                                spaceId = state.activeSpaceId,
                                type = txType.name,
                                amount = amount,
                                accountId = selectedAccountId,
                                toAccountId = if (txType == TransactionType.TRANSFER) toAccountId else null,
                                paymentMethod = selectedMethod,
                                category = if (txType == TransactionType.TRANSFER) "Self Transfer" else selectedCategory,
                                subcategory = selectedSubcategory,
                                jarCode = selectedJarCode,
                                note = note.trim()
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = amount > 0.0 && selectedAccountId != 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("एंट्री सेव करें (Auto-Backup)")
            }
        }
    }
}
