package com.example.ui.screens

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.GaneshCoinEmblem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedGoldColors

@Composable
fun LockScreen(
    title: String = "धनवर्षा 2.o सुरक्षित वॉल्ट",
    subtitle: String = "6-अंकों का MPIN दर्ज करें",
    biometricEnabled: Boolean,
    onVerifyMpin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val gold = LocalExtendedGoldColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun triggerBiometric() {
        launchNativeBiometricPrompt(
            context = context,
            title = "धनवर्षा 2.o बायोमेट्रिक अनलॉक",
            subtitle = "अपनी उंगली या चेहरे से वॉल्ट अनलॉक करें",
            onSuccess = onUnlocked,
            onError = { msg -> errorMessage = msg }
        )
    }

    LaunchedEffect(biometricEnabled) {
        if (biometricEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            triggerBiometric()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(gold.heroStart, Color(0xFF150E03))
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            GaneshCoinEmblem(size = 82.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = gold.goldHighlight,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = gold.goldHighlight.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }

            // 6-digit PIN dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                repeat(6) { idx ->
                    val filled = idx < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) gold.goldAccent else Color.Transparent)
                            .border(1.5.dp, gold.goldAccent, CircleShape)
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFF7A85),
                    textAlign = TextAlign.Center
                )
            }

            // Numeric Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(if (biometricEnabled) "BIO" else "", "0", "DEL")
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
                    ) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(72.dp))
                            } else {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (key) {
                                            "DEL" -> {
                                                errorMessage = null
                                                if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                            }
                                            "BIO" -> triggerBiometric()
                                            else -> {
                                                errorMessage = null
                                                if (enteredPin.length < 6) {
                                                    val next = enteredPin + key
                                                    enteredPin = next
                                                    if (next.length == 6) {
                                                        if (onVerifyMpin(next)) {
                                                            onUnlocked()
                                                        } else {
                                                            errorMessage = "गलत MPIN — कृपया पुनः प्रयास करें"
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(72.dp)
                                        .testTag("mpin_key_$key"),
                                    shape = CircleShape,
                                    color = Color(0xFF2B1E09),
                                    border = BorderStroke(1.dp, gold.goldAccent.copy(alpha = 0.55f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when (key) {
                                            "DEL" -> Icon(
                                                Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Delete",
                                                tint = gold.goldHighlight
                                            )
                                            "BIO" -> Icon(
                                                Icons.Filled.Fingerprint,
                                                contentDescription = "Biometric Unlock",
                                                tint = gold.goldAccent,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            else -> Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 22.sp
                                                ),
                                                color = gold.goldHighlight
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (onCancel != null) {
                TextButton(onClick = onCancel) {
                    Text("वापस जाएं / Cancel", color = gold.goldHighlight.copy(alpha = 0.8f))
                }
            }
        }
    }
}

private fun launchNativeBiometricPrompt(
    context: Context,
    title: String,
    subtitle: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("इस डिवाइस पर MPIN उपयोग करें")
        return
    }
    try {
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton("MPIN उपयोग करें", executor) { _, _ -> }
            .build()

        prompt.authenticate(
            CancellationSignal(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        onError(errString?.toString() ?: "Biometric unavailable — use MPIN")
                    }
                }
            }
        )
    } catch (_: Exception) {
        onError("बायोमेट्रिक उपलब्ध नहीं — MPIN दर्ज करें")
    }
}
