package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.PanchangReminderEntity
import com.example.domain.util.IndianCurrencyFormatter
import com.example.domain.util.ReminderNotificationHelper
import com.example.ui.components.*
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState

@Composable
fun PanchangDiaryScreen(
    state: DhanvarshaUiState,
    onSaveDiary: (DiaryEntryEntity) -> Unit,
    onDeleteDiary: (DiaryEntryEntity) -> Unit,
    onSaveReminder: (PanchangReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (PanchangReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val context = LocalContext.current
    val privacy = state.preferences.privacyShieldEnabled
    var tab by remember { mutableIntStateOf(0) }

    var showDiaryDialog by remember { mutableStateOf(false) }
    var editingDiary by remember { mutableStateOf<DiaryEntryEntity?>(null) }

    var showReminderDialog by remember { mutableStateOf(false) }
    var pendingNotifReminder by remember { mutableStateOf<PanchangReminderEntity?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val rem = pendingNotifReminder
        if (rem != null) {
            onSaveReminder(rem, granted)
            pendingNotifReminder = null
        }
    }

    fun saveReminderWithPermissionCheck(rem: PanchangReminderEntity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderNotificationHelper.hasNotificationPermission(context)
        ) {
            pendingNotifReminder = rem
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSaveReminder(rem, true)
        }
    }

    Column(modifier = modifier.fillMaxSize().testTag("panchang_diary_screen")) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("पंचांग व पुष्य नक्षत्र") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("दैनिक डायरी (${state.spaceDiary.size})") })
        }

        if (tab == 0) {
            val today = state.todayPanchang
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GoldenSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        borderColor = gold.goldAccent
                    ) {
                        Text("आज का वैदिक पंचांग • ${today.dateLabel}", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(8.dp))
                        Text("वार: ${today.varaHindi}", style = MaterialTheme.typography.bodyMedium)
                        Text("पक्ष व तिथि: ${today.pakshaHindi} • ${today.tithiHindi}", style = MaterialTheme.typography.bodyMedium)
                        Text("नक्षत्र: ${today.nakshatraHindi}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("अभिजित मुहूर्त: ${today.abhijitMuhurat}", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = today.auspiciousTip,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = "आगामी पुष्य नक्षत्र तिथियाँ ★",
                        subtitle = "स्वर्ण खरीद व दीर्घकालिक निवेश हेतु शुभ योग"
                    )
                }

                items(state.upcomingPushya, key = { it.dateMillis }) { pushya ->
                    GoldenSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${pushya.dateFormatted} • ${pushya.dayName}", style = MaterialTheme.typography.titleMedium)
                                Text(pushya.specialYoga, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (pushya.daysAway == 0) "आज है!" else "${pushya.daysAway} दिन शेष",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                onClick = {
                                    saveReminderWithPermissionCheck(
                                        PanchangReminderEntity(
                                            title = "पुष्य नक्षत्र स्वर्ण/निवेश शुभ दिन",
                                            category = "Pushya Nakshatra",
                                            dateText = pushya.dateFormatted,
                                            note = pushya.specialYoga
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("रिमाइंडर")
                            }
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = "मेरे रिमाइंडर • Reminders",
                        subtitle = "पुष्य नक्षत्र, बिल, EMI व बीमा अलर्ट",
                        actionText = "+ नया",
                        onActionClick = { showReminderDialog = true }
                    )
                }

                if (state.spaceReminders.isEmpty()) {
                    item {
                        EmptyGoldenState(
                            icon = Icons.Filled.NotificationsNone,
                            title = "कोई रिमाइंडर सेट नहीं",
                            subtitle = "ऊपर किसी भी पुष्य नक्षत्र तिथि या '+ नया' से रिमाइंडर जोड़ें।",
                            actionLabel = "+ रिमाइंडर जोड़ें",
                            onAction = { showReminderDialog = true }
                        )
                    }
                } else {
                    items(state.spaceReminders, key = { it.id }) { rem ->
                        GoldenSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(
                                        checked = rem.isCompleted,
                                        onCheckedChange = { checked -> onSaveReminder(rem.copy(isCompleted = checked), false) }
                                    )
                                    Column {
                                        Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${rem.category} • ${rem.dateText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (rem.amount > 0.0) {
                                            Text(IndianCurrencyFormatter.format(rem.amount, privacy), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                IconButton(onClick = { onDeleteReminder(rem) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete reminder")
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        } else {
            // Daily Diary Tab
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeaderRow(
                        title = "दैनिक वित्तीय व आभार डायरी",
                        subtitle = "Daily Financial Journal & Notes",
                        actionText = "+ लिखें",
                        onActionClick = { editingDiary = null; showDiaryDialog = true }
                    )
                }
                if (state.spaceDiary.isEmpty()) {
                    item {
                        EmptyGoldenState(
                            icon = Icons.Filled.AutoStories,
                            title = "आज की डायरी लिखें",
                            subtitle = "आर्थिक विचार, व्यापारिक नोट्स या दैनिक आभार यहाँ सुरक्षित रखें।",
                            actionLabel = "+ पहली प्रविष्टि",
                            onAction = { editingDiary = null; showDiaryDialog = true }
                        )
                    }
                } else {
                    items(state.spaceDiary, key = { it.id }) { entry ->
                        GoldenSurfaceCard(onClick = { editingDiary = entry; showDiaryDialog = true }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${IndianCurrencyFormatter.formatDate(entry.dateMillis)} • ${entry.mood}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteDiary(entry) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete diary", modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(entry.content, style = MaterialTheme.typography.bodyMedium)
                            if (entry.amountHighlight > 0.0) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "प्रमुख राशि: ${IndianCurrencyFormatter.format(entry.amountHighlight, privacy)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = gold.incomeColor
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showDiaryDialog) {
        var title by remember { mutableStateOf(editingDiary?.title ?: "") }
        var content by remember { mutableStateOf(editingDiary?.content ?: "") }
        var mood by remember { mutableStateOf(editingDiary?.mood ?: "शुभ / Grateful") }
        var amt by remember { mutableDoubleStateOf(editingDiary?.amountHighlight ?: 0.0) }

        AlertDialog(
            onDismissRequest = { showDiaryDialog = false },
            title = { Text(if (editingDiary == null) "नई डायरी प्रविष्टि" else "डायरी संपादित करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("शीर्षक") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("शुभ / Grateful", "Focused", "Milestone", "Planning")) { m ->
                            FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                        }
                    }
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("विवरण लिखें...") }, minLines = 3)
                    GoldenAmountField("संबंधित राशि (Optional ₹)", amt, { amt = it }, testTag = "diary_amount_field")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSaveDiary((editingDiary ?: DiaryEntryEntity(title = title, content = content)).copy(
                                title = title.trim(), content = content.trim(), mood = mood, amountHighlight = amt
                            ))
                            showDiaryDialog = false
                        }
                    },
                    enabled = title.isNotBlank()
                ) { Text("सहेजें") }
            },
            dismissButton = { TextButton(onClick = { showDiaryDialog = false }) { Text("रद्द करें") } }
        )
    }

    if (showReminderDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Bill / EMI") }
        var dateText by remember { mutableStateOf("") }
        var amount by remember { mutableDoubleStateOf(0.0) }

        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            title = { Text("नया रिमाइंडर जोड़ें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("रिमाइंडर शीर्षक") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Pushya Nakshatra", "Bill / EMI", "Insurance", "Loan Due", "SIP")) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("तिथि (उदा. 05 Jan 2027)") }, singleLine = true)
                    GoldenAmountField("राशि (Optional ₹)", amount, { amount = it }, testTag = "reminder_amount_field")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            saveReminderWithPermissionCheck(
                                PanchangReminderEntity(
                                    title = title.trim(),
                                    category = category,
                                    dateText = dateText.ifBlank { state.todayPanchang.dateLabel },
                                    amount = amount
                                )
                            )
                            showReminderDialog = false
                        }
                    },
                    enabled = title.isNotBlank()
                ) { Text("सेव व अलर्ट करें") }
            },
            dismissButton = { TextButton(onClick = { showReminderDialog = false }) { Text("रद्द करें") } }
        )
    }
}
