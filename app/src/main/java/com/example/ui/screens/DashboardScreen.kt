package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.*
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.*
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState
import com.example.ui.viewmodel.MainNavTab
import com.example.ui.viewmodel.SubModuleScreen

@Composable
fun DashboardScreen(
    state: DhanvarshaUiState,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onNavigateTab: (MainNavTab) -> Unit,
    onOpenSubModule: (SubModuleScreen) -> Unit,
    onSelectSpace: (Long) -> Unit,
    onTogglePrivacy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val privacy = state.preferences.privacyShieldEnabled
    var showSpaceMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand & Space Switcher Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GaneshCoinEmblem(size = 44.dp)
                    Column {
                        Text(
                            text = "धनवर्षा 2.o",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showSpaceMenu = true }
                                    .padding(vertical = 2.dp)
                                    .testTag("space_switcher_btn")
                            ) {
                                Text(
                                    text = state.activeSpace?.name ?: "Personal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Switch Member Space",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showSpaceMenu,
                                onDismissRequest = { showSpaceMenu = false }
                            ) {
                                state.spaces.forEach { sp ->
                                    DropdownMenuItem(
                                        text = { Text("${sp.name} (${sp.role})") },
                                        leadingIcon = {
                                            Icon(
                                                if (sp.id == state.activeSpaceId) Icons.Filled.CheckCircle else Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {
                                            onSelectSpace(sp.id)
                                            showSpaceMenu = false
                                        }
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Manage Family Spaces") },
                                    leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null) },
                                    onClick = {
                                        showSpaceMenu = false
                                        onOpenSubModule(SubModuleScreen.SETTINGS_VAULT)
                                    }
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onTogglePrivacy,
                        modifier = Modifier.testTag("privacy_shield_toggle")
                    ) {
                        Icon(
                            imageVector = if (privacy) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle Privacy Shield",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { onOpenSubModule(SubModuleScreen.SETTINGS_VAULT) },
                        modifier = Modifier.testTag("dashboard_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Settings and Vault",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Hero Net Worth Golden Heritage Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, gold.goldAccent.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                    .testTag("hero_net_worth_card")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_golden_wealth_banner_1796710302293),
                    contentDescription = "Golden Heritage Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xD81D1303),
                                    Color(0xA6291A04),
                                    Color(0x4D3D2705)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "कुल शुद्ध संपत्ति • NET WORTH",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                            color = gold.goldHighlight.copy(alpha = 0.9f)
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.35f),
                            border = BorderStroke(0.8.dp, gold.goldAccent.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = gold.goldAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (state.preferences.lastAutoBackupTime > 0) "Auto-Saved" else "Offline Vault",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = gold.goldHighlight
                                )
                            }
                        }
                    }

                    Text(
                        text = IndianCurrencyFormatter.format(state.netWorth, privacyHidden = privacy),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = gold.goldHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    HorizontalDivider(color = gold.goldAccent.copy(alpha = 0.35f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetricItem(
                            label = "माह की आय",
                            value = IndianCurrencyFormatter.formatCompact(state.thisMonthIncome, privacy),
                            valueColor = Color(0xFF6EF0AD)
                        )
                        HeroMetricItem(
                            label = "माह का खर्च",
                            value = IndianCurrencyFormatter.formatCompact(state.thisMonthExpense, privacy),
                            valueColor = Color(0xFFFF8E99)
                        )
                        HeroMetricItem(
                            label = "खाता शेष",
                            value = IndianCurrencyFormatter.formatCompact(state.totalAccountsBalance, privacy),
                            valueColor = gold.goldHighlight
                        )
                    }
                }
            }
        }

        // Quick Actions Strip (Income / Expense / Transfer / 9 Jars)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "+ आय",
                    sub = "Income",
                    icon = Icons.Filled.ArrowDownward,
                    tint = gold.incomeColor,
                    onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                    modifier = Modifier.weight(1f).testTag("quick_add_income_btn")
                )
                QuickActionTile(
                    label = "− खर्च",
                    sub = "Expense",
                    icon = Icons.Filled.ArrowUpward,
                    tint = gold.expenseColor,
                    onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                    modifier = Modifier.weight(1f).testTag("quick_add_expense_btn")
                )
                QuickActionTile(
                    label = "ट्रांसफर",
                    sub = "Transfer",
                    icon = Icons.Filled.SwapHoriz,
                    tint = gold.transferColor,
                    onClick = { onQuickAddTransaction(TransactionType.TRANSFER) },
                    modifier = Modifier.weight(1f).testTag("quick_add_transfer_btn")
                )
                QuickActionTile(
                    label = "9 जार्स",
                    sub = "Budget",
                    icon = Icons.Filled.Savings,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenSubModule(SubModuleScreen.BUDGET_JARS) },
                    modifier = Modifier.weight(1f).testTag("quick_open_jars_btn")
                )
            }
        }

        // Synchronized Investment Portfolio Snapshot (Dashboard <-> Investments sync)
        item {
            GoldenSurfaceCard(
                onClick = { onNavigateTab(MainNavTab.WEALTH) },
                borderColor = gold.goldAccent.copy(alpha = 0.8f),
                modifier = Modifier.testTag("dashboard_investments_sync_card")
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(gold.goldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                contentDescription = "Investments",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text("निवेश पोर्टफोलियो (ETF • MF • Gold • NPS)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.spaceInvestments.size} होल्डिंग्स • लाइव सिंक",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("निवेशित (Invested)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(state.totalInvestmentsInvested, privacy)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("वर्तमान मूल्य", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(state.totalInvestmentsCurrent, privacy, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("लाभ / हानि", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        CurrencyText(
                            state.totalInvestmentsPnl,
                            privacy,
                            showPlusSign = true,
                            color = if (state.totalInvestmentsPnl >= 0) gold.incomeColor else gold.expenseColor
                        )
                    }
                }
            }
        }

        // Accounts Horizontal Strip (Overdraft-aware for Current A/c)
        item {
            SectionHeaderRow(
                title = "खाते व बैलेंस • Accounts",
                subtitle = "Current Account में Overdraft (-ve) समर्थित",
                actionText = "सभी देखें",
                onActionClick = { onNavigateTab(MainNavTab.ACCOUNTS) }
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(state.spaceAccounts, key = { it.id }) { acc ->
                    val accType = AccountType.entries.find { it.name == acc.type } ?: AccountType.SAVINGS
                    val isOverdraft = acc.balance < 0.0
                    Surface(
                        onClick = { onNavigateTab(MainNavTab.ACCOUNTS) },
                        modifier = Modifier.width(176.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isOverdraft) gold.overdraftColor else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = accType.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isOverdraft) gold.overdraftColor else MaterialTheme.colorScheme.primary
                                )
                                if (isOverdraft) {
                                    Text(
                                        text = "OD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(gold.overdraftColor)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = acc.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            CurrencyText(
                                amount = acc.balance,
                                privacyHidden = privacy,
                                color = if (isOverdraft) gold.overdraftColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Panchang & Pushya Nakshatra Auspicious Wealth Banner
        item {
            val panchang = state.todayPanchang
            val nextPushya = state.upcomingPushya.firstOrNull()
            GoldenSurfaceCard(
                onClick = { onOpenSubModule(SubModuleScreen.PANCHANG_DIARY) },
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                borderColor = gold.goldAccent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(gold.goldAccent.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Panchang",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "आज का पंचांग • ${panchang.tithiHindi} (${panchang.nakshatraHindi})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = nextPushya?.let { "अगला पुष्य नक्षत्र: ${it.dateFormatted} (${it.daysAway} दिन शेष)" }
                                ?: panchang.auspiciousTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Recent Passbook Transactions
        item {
            SectionHeaderRow(
                title = "हाल के लेनदेन • Recent Entries",
                actionText = "पासबुक",
                onActionClick = { onNavigateTab(MainNavTab.LEDGER) }
            )
        }

        if (state.spaceTransactions.isEmpty()) {
            item {
                EmptyGoldenState(
                    icon = Icons.Filled.ReceiptLong,
                    title = "कोई लेनदेन नहीं — अभी शुरू करें",
                    subtitle = "ऊपर '+ आय' या '− खर्च' दबाकर स्वर्ण कैलकुलेटर से अपनी पहली एंट्री जोड़ें।",
                    actionLabel = "+ पहली एंट्री जोड़ें",
                    onAction = { onQuickAddTransaction(TransactionType.EXPENSE) }
                )
            }
        } else {
            val accNames = state.accounts.associate { it.id to it.name }
            items(state.spaceTransactions.take(6), key = { it.id }) { tx ->
                TransactionRowCard(
                    tx = tx,
                    accountName = accNames[tx.accountId] ?: "Account",
                    toAccountName = tx.toAccountId?.let { accNames[it] },
                    privacyHidden = privacy,
                    onDelete = null
                )
            }
        }

        item { Spacer(Modifier.height(76.dp)) }
    }
}

@Composable
private fun HeroMetricItem(label: String, value: String, valueColor: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFF5E1AE).copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    sub: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 78.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = sub, tint = tint, modifier = Modifier.size(19.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TransactionRowCard(
    tx: TransactionEntity,
    accountName: String,
    toAccountName: String?,
    privacyHidden: Boolean,
    runningBalance: Double? = null,
    onDelete: (() -> Unit)? = null
) {
    val gold = LocalExtendedGoldColors.current
    val isIncome = tx.type == TransactionType.INCOME.name
    val isTransfer = tx.type == TransactionType.TRANSFER.name
    val accent = when {
        isIncome -> gold.incomeColor
        isTransfer -> gold.transferColor
        else -> gold.expenseColor
    }
    val icon = when {
        isIncome -> Icons.Filled.SouthWest
        isTransfer -> Icons.Filled.SwapHoriz
        else -> Icons.Filled.NorthEast
    }

    GoldenSurfaceCard(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = tx.type, tint = accent, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = buildString {
                        append(tx.category)
                        if (tx.subcategory.isNotBlank()) append(" • ${tx.subcategory}")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(if (isTransfer && toAccountName != null) "$accountName → $toAccountName" else accountName)
                        append(" • ${tx.paymentMethod}")
                        append(" • ${IndianCurrencyFormatter.formatDate(tx.dateMillis)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tx.note.isNotBlank()) {
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                CurrencyText(
                    amount = if (isIncome) tx.amount else if (isTransfer) tx.amount else -tx.amount,
                    privacyHidden = privacyHidden,
                    color = accent,
                    showPlusSign = isIncome
                )
                if (runningBalance != null) {
                    Text(
                        text = "Bal: ${IndianCurrencyFormatter.formatCompact(runningBalance, privacyHidden)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (runningBalance < 0) gold.overdraftColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete transaction",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
