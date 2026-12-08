package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.GaneshCoinEmblem
import com.example.ui.components.GoldenSurfaceCard
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState
import com.example.ui.viewmodel.SubModuleScreen

@Composable
fun MoreHubScreen(
    state: DhanvarshaUiState,
    onOpenSubModule: (SubModuleScreen) -> Unit,
    onTogglePrivacy: () -> Unit,
    onLockAppNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val prefs = state.preferences

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("more_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldenSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                borderColor = gold.goldAccent
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GaneshCoinEmblem(size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("धनवर्षा 2.o — Premium Golden", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "100% Offline-First • सक्रिय स्पेस: ${state.activeSpace?.name ?: "Personal"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "अंतिम ऑटो-बैकअप: ${IndianCurrencyFormatter.formatDateTime(prefs.lastAutoBackupTime)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            MoreModuleCard(
                icon = Icons.Filled.Savings,
                title = "9 मनी जार्स बजट • 9 Money Jars",
                subtitle = "आय को 9 स्वर्ण जार (आवश्यक, निवेश, आपातकाल, दान आदि) में बाँटें",
                onClick = { onOpenSubModule(SubModuleScreen.BUDGET_JARS) },
                testTag = "more_open_jars"
            )
        }

        item {
            MoreModuleCard(
                icon = Icons.Filled.AutoAwesome,
                title = "पंचांग, पुष्य नक्षत्र व दैनिक डायरी",
                subtitle = "आज: ${state.todayPanchang.tithiHindi} • ${state.todayPanchang.nakshatraHindi} • ${state.spaceDiary.size} डायरी लेख",
                onClick = { onOpenSubModule(SubModuleScreen.PANCHANG_DIARY) },
                testTag = "more_open_panchang_diary"
            )
        }

        item {
            MoreModuleCard(
                icon = Icons.Filled.Shield,
                title = "सेटिंग्स, सुरक्षा, थीम व बैकअप वॉल्ट",
                subtitle = "3 थीम • 3D Coin Rain • MPIN/Biometric • Google Drive/SAF Auto-Save • AES-256 Restore",
                onClick = { onOpenSubModule(SubModuleScreen.SETTINGS_VAULT) },
                testTag = "more_open_settings"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePrivacy,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        if (prefs.privacyShieldEnabled) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (prefs.privacyShieldEnabled) "राशि दिखाएं" else "Privacy Shield")
                }

                if (prefs.mpinHash.isNotBlank()) {
                    Button(
                        onClick = onLockAppNow,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ऐप लॉक करें")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun MoreModuleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val gold = LocalExtendedGoldColors.current
    GoldenSurfaceCard(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(gold.goldAccent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
