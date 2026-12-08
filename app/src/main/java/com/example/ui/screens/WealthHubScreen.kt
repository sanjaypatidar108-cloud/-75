package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.*
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState

@Composable
fun WealthHubScreen(
    state: DhanvarshaUiState,
    onSaveInvestment: (InvestmentEntity) -> Unit,
    onDeleteInvestment: (InvestmentEntity) -> Unit,
    onExportMahalaxmiKripaa: () -> Unit,
    onSaveLoan: (LoanEntity) -> Unit,
    onDeleteLoan: (LoanEntity) -> Unit,
    onSaveAssetLiability: (AssetLiabilityEntity) -> Unit,
    onDeleteAssetLiability: (AssetLiabilityEntity) -> Unit,
    onSaveInsurance: (InsuranceEntity) -> Unit,
    onDeleteInsurance: (InsuranceEntity) -> Unit,
    onSaveGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val privacy = state.preferences.privacyShieldEnabled
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("निवेश", "ऋण", "संपत्ति", "बीमा", "लक्ष्य")

    var showInvDialog by remember { mutableStateOf(false) }
    var editingInv by remember { mutableStateOf<InvestmentEntity?>(null) }

    var showLoanDialog by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<LoanEntity?>(null) }

    var showAssetDialog by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<AssetLiabilityEntity?>(null) }

    var showInsDialog by remember { mutableStateOf(false) }
    var editingIns by remember { mutableStateOf<InsuranceEntity?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    Column(modifier = modifier.fillMaxSize().testTag("wealth_hub_screen")) {
        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }, text = { Text(label) })
            }
        }

        when (tabIndex) {
            // 0: Investments (ETF, Mutual Fund, Equity, NPS, Gold + Mahalaxmi Kripaa export)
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
                            Text("निवेश पोर्टफोलियो • ETF • MF • Equity • NPS • Gold", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("निवेशित", style = MaterialTheme.typography.labelMedium)
                                    CurrencyText(state.totalInvestmentsInvested, privacy)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("वर्तमान मूल्य", style = MaterialTheme.typography.labelMedium)
                                    CurrencyText(state.totalInvestmentsCurrent, privacy, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("कुल लाभ/हानि", style = MaterialTheme.typography.labelMedium)
                                    CurrencyText(
                                        state.totalInvestmentsPnl,
                                        privacy,
                                        showPlusSign = true,
                                        color = if (state.totalInvestmentsPnl >= 0) gold.incomeColor else gold.expenseColor
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { editingInv = null; showInvDialog = true },
                                    modifier = Modifier.weight(1f).testTag("add_investment_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("निवेश जोड़ें")
                                }
                                OutlinedButton(
                                    onClick = onExportMahalaxmiKripaa,
                                    modifier = Modifier.weight(1f).testTag("export_mahalaxmi_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("महालक्ष्मी कृपा")
                                }
                            }
                        }
                    }

                    if (state.spaceInvestments.isEmpty()) {
                        item {
                            EmptyGoldenState(
                                icon = Icons.AutoMirrored.Filled.ShowChart,
                                title = "कोई निवेश रिकॉर्ड नहीं",
                                subtitle = "ETF, Mutual Fund, Equity, NPS या Gold जोड़ें — यह डैशबोर्ड पर स्वतः सिंक होगा।",
                                actionLabel = "+ पहला निवेश जोड़ें",
                                onAction = { editingInv = null; showInvDialog = true }
                            )
                        }
                    } else {
                        items(state.spaceInvestments, key = { it.id }) { inv ->
                            val pnl = inv.currentValue - inv.investedAmount
                            val pct = if (inv.investedAmount > 0.0) (pnl / inv.investedAmount) * 100.0 else 0.0
                            val invType = InvestmentType.entries.find { it.name == inv.type } ?: InvestmentType.MUTUAL_FUND
                            GoldenSurfaceCard(onClick = { editingInv = inv; showInvDialog = true }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${inv.name} ${if (inv.symbol.isNotBlank()) "(${inv.symbol})" else ""}", style = MaterialTheme.typography.titleMedium)
                                        Text("${invType.label} • ${inv.units} units ${if (inv.platform.isNotBlank()) "• ${inv.platform}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        CurrencyText(inv.currentValue, privacy)
                                        Text(
                                            text = "${IndianCurrencyFormatter.format(pnl, privacy, showPlusSign = true)} (${String.format(java.util.Locale.US, "%.1f", pct)}%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (pnl >= 0) gold.incomeColor else gold.expenseColor
                                        )
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { editingInv = inv; showInvDialog = true }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteInvestment(inv) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            // 1: Loans
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "ऋण व उधार • Loans Tracker",
                            subtitle = "EMI, बकाया राशि और भुगतान ट्रैकिंग",
                            actionText = "+ ऋण जोड़ें",
                            onActionClick = { editingLoan = null; showLoanDialog = true }
                        )
                    }
                    if (state.spaceLoans.isEmpty()) {
                        item {
                            EmptyGoldenState(
                                icon = Icons.Filled.AccountBalance,
                                title = "कोई ऋण रिकॉर्ड नहीं",
                                subtitle = "होम लोन, गोल्ड लोन, या दिया/लिया गया उधार ट्रैक करें।",
                                actionLabel = "+ ऋण जोड़ें",
                                onAction = { editingLoan = null; showLoanDialog = true }
                            )
                        }
                    } else {
                        items(state.spaceLoans, key = { it.id }) { loan ->
                            val remaining = (loan.principalAmount - loan.paidAmount).coerceAtLeast(0.0)
                            val prog = if (loan.principalAmount > 0) (loan.paidAmount / loan.principalAmount).toFloat().coerceIn(0f, 1f) else 0f
                            val isTaken = loan.direction == LoanDirection.TAKEN.name
                            GoldenSurfaceCard(onClick = { editingLoan = loan; showLoanDialog = true }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(loan.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${if (isTaken) "लिया हुआ" else "दिया हुआ"} • ${loan.partyName} • EMI: ${IndianCurrencyFormatter.format(loan.emiAmount, privacy)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    CurrencyText(remaining, privacy, color = if (isTaken) gold.expenseColor else gold.incomeColor)
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("चुकाया: ${IndianCurrencyFormatter.format(loan.paidAmount, privacy)} / ${IndianCurrencyFormatter.format(loan.principalAmount, privacy)}", style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { onDeleteLoan(loan) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete loan", modifier = Modifier.size(18.dp)) }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            // 2: Assets & Liabilities
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "संपत्ति व दायित्व • Assets & Liabilities",
                            subtitle = "शुद्ध संपत्ति (Net Worth) में स्वतः शामिल",
                            actionText = "+ जोड़ें",
                            onActionClick = { editingAsset = null; showAssetDialog = true }
                        )
                    }
                    if (state.spaceAssetsLiabilities.isEmpty()) {
                        item {
                            EmptyGoldenState(
                                icon = Icons.Filled.Diamond,
                                title = "संपत्ति या दायित्व जोड़ें",
                                subtitle = "प्रॉपर्टी, सोना, FD, वाहन या अन्य दायित्व यहाँ दर्ज करें।",
                                actionLabel = "+ नया रिकॉर्ड",
                                onAction = { editingAsset = null; showAssetDialog = true }
                            )
                        }
                    } else {
                        items(state.spaceAssetsLiabilities, key = { it.id }) { item ->
                            val isAsset = item.kind == AssetKind.ASSET.name
                            GoldenSurfaceCard(onClick = { editingAsset = item; showAssetDialog = true }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${if (isAsset) "संपत्ति (Asset)" else "दायित्व (Liability)"} • ${item.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CurrencyText(item.currentValue, privacy, color = if (isAsset) gold.incomeColor else gold.expenseColor)
                                        IconButton(onClick = { onDeleteAssetLiability(item) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp)) }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            // 3: Insurance
            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "बीमा पॉलिसी • Insurance Vault",
                            subtitle = "टर्म, हेल्थ, मोटर और रिन्यूअल जानकारी",
                            actionText = "+ पॉलिसी",
                            onActionClick = { editingIns = null; showInsDialog = true }
                        )
                    }
                    if (state.spaceInsurances.isEmpty()) {
                        item {
                            EmptyGoldenState(
                                icon = Icons.Filled.HealthAndSafety,
                                title = "कोई बीमा पॉलिसी नहीं",
                                subtitle = "परिवार की टर्म लाइफ, हेल्थ और वाहन बीमा पॉलिसी सुरक्षित रखें।",
                                actionLabel = "+ पॉलिसी जोड़ें",
                                onAction = { editingIns = null; showInsDialog = true }
                            )
                        }
                    } else {
                        items(state.spaceInsurances, key = { it.id }) { ins ->
                            GoldenSurfaceCard(onClick = { editingIns = ins; showInsDialog = true }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(ins.policyName, style = MaterialTheme.typography.titleMedium)
                                        Text("${ins.policyType} • ${ins.insurer} ${if (ins.policyNumber.isNotBlank()) "• #${ins.policyNumber}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("कवर: ${IndianCurrencyFormatter.formatCompact(ins.sumAssured, privacy)} • प्रीमियम: ${IndianCurrencyFormatter.format(ins.premiumAmount, privacy)} (${ins.frequency})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        if (ins.renewalDateText.isNotBlank()) {
                                            Text("रिन्यूअल: ${ins.renewalDateText}", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteInsurance(ins) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete policy", modifier = Modifier.size(18.dp)) }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }

            // 4: Financial Goals
            4 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderRow(
                            title = "वित्तीय लक्ष्य • Financial Goals",
                            subtitle = "सपनों का घर, शिक्षा, स्वर्ण संचय या रिटायरमेंट",
                            actionText = "+ लक्ष्य",
                            onActionClick = { editingGoal = null; showGoalDialog = true }
                        )
                    }
                    if (state.spaceGoals.isEmpty()) {
                        item {
                            EmptyGoldenState(
                                icon = Icons.Filled.Flag,
                                title = "अपना पहला वित्तीय लक्ष्य बनाएं",
                                subtitle = "हर लक्ष्य की प्रगति प्रतिशत और बची हुई राशि लाइव देखें।",
                                actionLabel = "+ लक्ष्य जोड़ें",
                                onAction = { editingGoal = null; showGoalDialog = true }
                            )
                        }
                    } else {
                        items(state.spaceGoals, key = { it.id }) { goal ->
                            val prog = if (goal.targetAmount > 0.0) (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                            val pct = (prog * 100).toInt()
                            GoldenSurfaceCard(onClick = { editingGoal = goal; showGoalDialog = true }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                        Text("लक्ष्य तिथि: ${goal.targetDateText.ifBlank { "Flexible" }} • प्राथमिकता: ${goal.priority}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("$pct%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("बचत: ${IndianCurrencyFormatter.format(goal.savedAmount, privacy)} / ${IndianCurrencyFormatter.format(goal.targetAmount, privacy)}", style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { onDeleteGoal(goal) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete goal", modifier = Modifier.size(18.dp)) }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showInvDialog) {
        InvestmentDialog(editingInv, onDismiss = { showInvDialog = false }) {
            onSaveInvestment(it); showInvDialog = false
        }
    }
    if (showLoanDialog) {
        LoanDialog(editingLoan, onDismiss = { showLoanDialog = false }) {
            onSaveLoan(it); showLoanDialog = false
        }
    }
    if (showAssetDialog) {
        AssetLiabilityDialog(editingAsset, onDismiss = { showAssetDialog = false }) {
            onSaveAssetLiability(it); showAssetDialog = false
        }
    }
    if (showInsDialog) {
        InsuranceDialog(editingIns, onDismiss = { showInsDialog = false }) {
            onSaveInsurance(it); showInsDialog = false
        }
    }
    if (showGoalDialog) {
        GoalDialog(editingGoal, onDismiss = { showGoalDialog = false }) {
            onSaveGoal(it); showGoalDialog = false
        }
    }
}

@Composable
private fun InvestmentDialog(initial: InvestmentEntity?, onDismiss: () -> Unit, onSave: (InvestmentEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var symbol by remember { mutableStateOf(initial?.symbol ?: "") }
    var type by remember { mutableStateOf(InvestmentType.entries.find { it.name == initial?.type } ?: InvestmentType.ETF) }
    var invested by remember { mutableDoubleStateOf(initial?.investedAmount ?: 0.0) }
    var currentVal by remember { mutableDoubleStateOf(initial?.currentValue ?: 0.0) }
    var platform by remember { mutableStateOf(initial?.platform ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नया निवेश जोड़ें" else "निवेश संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("निवेश का नाम (उदा. Nifty Bees / Gold)") }, singleLine = true)
                OutlinedTextField(value = symbol, onValueChange = { symbol = it }, label = { Text("टिकर / कोड (Optional)") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(InvestmentType.entries) { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
                    }
                }
                GoldenAmountField("निवेशित राशि • Invested (₹)", invested, { invested = it; if (currentVal == 0.0) currentVal = it }, testTag = "inv_invested_field")
                GoldenAmountField("वर्तमान मूल्य • Current Value (₹)", currentVal, { currentVal = it }, testTag = "inv_current_field")
                OutlinedTextField(value = platform, onValueChange = { platform = it }, label = { Text("प्लेटफ़ॉर्म (Zerodha / Groww / SGB)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave((initial ?: InvestmentEntity(name = name, investedAmount = invested, currentValue = currentVal)).copy(
                            name = name.trim(), symbol = symbol.trim(), type = type.name,
                            investedAmount = invested, currentValue = currentVal, platform = platform.trim()
                        ))
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun LoanDialog(initial: LoanEntity?, onDismiss: () -> Unit, onSave: (LoanEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var party by remember { mutableStateOf(initial?.partyName ?: "") }
    var direction by remember { mutableStateOf(initial?.direction ?: LoanDirection.TAKEN.name) }
    var principal by remember { mutableDoubleStateOf(initial?.principalAmount ?: 0.0) }
    var paid by remember { mutableDoubleStateOf(initial?.paidAmount ?: 0.0) }
    var emi by remember { mutableDoubleStateOf(initial?.emiAmount ?: 0.0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नया ऋण / उधार" else "ऋण संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("ऋण शीर्षक (उदा. Home Loan)") }, singleLine = true)
                OutlinedTextField(value = party, onValueChange = { party = it }, label = { Text("बैंक / व्यक्ति का नाम") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = direction == LoanDirection.TAKEN.name, onClick = { direction = LoanDirection.TAKEN.name }, label = { Text("लिया हुआ") })
                    FilterChip(selected = direction == LoanDirection.GIVEN.name, onClick = { direction = LoanDirection.GIVEN.name }, label = { Text("दिया हुआ") })
                }
                GoldenAmountField("मूल राशि • Principal (₹)", principal, { principal = it }, testTag = "loan_principal_field")
                GoldenAmountField("चुकाई गई राशि • Paid (₹)", paid, { paid = it }, testTag = "loan_paid_field")
                GoldenAmountField("मासिक EMI (₹)", emi, { emi = it }, testTag = "loan_emi_field")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave((initial ?: LoanEntity(title = title, partyName = party, principalAmount = principal)).copy(
                            title = title.trim(), partyName = party.trim(), direction = direction,
                            principalAmount = principal, paidAmount = paid, emiAmount = emi
                        ))
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun AssetLiabilityDialog(initial: AssetLiabilityEntity?, onDismiss: () -> Unit, onSave: (AssetLiabilityEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var kind by remember { mutableStateOf(initial?.kind ?: AssetKind.ASSET.name) }
    var category by remember { mutableStateOf(initial?.category ?: "Property") }
    var value by remember { mutableDoubleStateOf(initial?.currentValue ?: 0.0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "संपत्ति / दायित्व जोड़ें" else "संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("नाम (उदा. घर, सोना, FD)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = kind == AssetKind.ASSET.name, onClick = { kind = AssetKind.ASSET.name }, label = { Text("संपत्ति / Asset") })
                    FilterChip(selected = kind == AssetKind.LIABILITY.name, onClick = { kind = AssetKind.LIABILITY.name }, label = { Text("दायित्व / Liability") })
                }
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("श्रेणी") }, singleLine = true)
                GoldenAmountField("वर्तमान मूल्य (₹)", value, { value = it }, testTag = "asset_value_field")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave((initial ?: AssetLiabilityEntity(name = name, currentValue = value)).copy(
                            name = name.trim(), kind = kind, category = category.trim(), currentValue = value
                        ))
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun InsuranceDialog(initial: InsuranceEntity?, onDismiss: () -> Unit, onSave: (InsuranceEntity) -> Unit) {
    var policyName by remember { mutableStateOf(initial?.policyName ?: "") }
    var insurer by remember { mutableStateOf(initial?.insurer ?: "") }
    var policyType by remember { mutableStateOf(initial?.policyType ?: "Health") }
    var policyNumber by remember { mutableStateOf(initial?.policyNumber ?: "") }
    var sumAssured by remember { mutableDoubleStateOf(initial?.sumAssured ?: 0.0) }
    var premium by remember { mutableDoubleStateOf(initial?.premiumAmount ?: 0.0) }
    var renewal by remember { mutableStateOf(initial?.renewalDateText ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नई बीमा पॉलिसी" else "पॉलिसी संपादित करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = policyName, onValueChange = { policyName = it }, label = { Text("पॉलिसी नाम") }, singleLine = true)
                OutlinedTextField(value = insurer, onValueChange = { insurer = it }, label = { Text("बीमा कंपनी (LIC / HDFC Ergo)") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Term Life", "Health", "Motor", "Home", "Endowment")) { pt ->
                        FilterChip(selected = policyType == pt, onClick = { policyType = pt }, label = { Text(pt) })
                    }
                }
                OutlinedTextField(value = policyNumber, onValueChange = { policyNumber = it }, label = { Text("पॉलिसी संख्या") }, singleLine = true)
                GoldenAmountField("बीमा कवर • Sum Assured (₹)", sumAssured, { sumAssured = it }, testTag = "ins_cover_field")
                GoldenAmountField("प्रीमियम राशि (₹)", premium, { premium = it }, testTag = "ins_premium_field")
                OutlinedTextField(value = renewal, onValueChange = { renewal = it }, label = { Text("रिन्यूअल तारीख (उदा. 15 Oct 2027)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (policyName.isNotBlank()) {
                        onSave((initial ?: InsuranceEntity(policyName = policyName, insurer = insurer, sumAssured = sumAssured, premiumAmount = premium)).copy(
                            policyName = policyName.trim(), insurer = insurer.trim(), policyType = policyType,
                            policyNumber = policyNumber.trim(), sumAssured = sumAssured, premiumAmount = premium, renewalDateText = renewal.trim()
                        ))
                    }
                },
                enabled = policyName.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}

@Composable
private fun GoalDialog(initial: GoalEntity?, onDismiss: () -> Unit, onSave: (GoalEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var target by remember { mutableDoubleStateOf(initial?.targetAmount ?: 0.0) }
    var saved by remember { mutableDoubleStateOf(initial?.savedAmount ?: 0.0) }
    var targetDate by remember { mutableStateOf(initial?.targetDateText ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "नया वित्तीय लक्ष्य" else "लक्ष्य अपडेट करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("लक्ष्य नाम (उदा. स्वर्ण कोष / नया घर)") }, singleLine = true)
                GoldenAmountField("लक्ष्य राशि • Target (₹)", target, { target = it }, testTag = "goal_target_field")
                GoldenAmountField("अब तक संचित • Saved (₹)", saved, { saved = it }, testTag = "goal_saved_field")
                OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("लक्ष्य तिथि (उदा. Dec 2028)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave((initial ?: GoalEntity(title = title, targetAmount = target)).copy(
                            title = title.trim(), targetAmount = target, savedAmount = saved, targetDateText = targetDate.trim()
                        ))
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("सहेजें") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } }
    )
}
