package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.util.IndianCurrencyFormatter
import com.example.domain.util.SafeExpressionParser
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalExtendedGoldColors
import kotlin.math.abs

/**
 * Custom Amount Field that completely blocks the default Android soft keyboard
 * and opens the Universal Premium Golden Calculator Keyboard on tap.
 */
@Composable
fun GoldenAmountField(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    allowNegative: Boolean = false,
    testTag: String = "golden_amount_field"
) {
    var showCalculator by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val gold = LocalExtendedGoldColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    keyboardController?.hide()
                    showCalculator = true
                }
                .testTag(testTag),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.2.dp, gold.goldAccent.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = IndianCurrencyFormatter.format(value, showDecimals = value % 1.0 != 0.0),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = if (value < 0) gold.overdraftColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "गोल्डन कैलकुलेटर खोलने के लिए टैप करें",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(gold.goldAccent, gold.goldHighlight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = "Open Golden Calculator",
                        tint = Color(0xFF231705),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showCalculator) {
        GoldenCalculatorDialog(
            title = label,
            initialAmount = value,
            allowNegative = allowNegative,
            onDismiss = { showCalculator = false },
            onConfirm = { result ->
                onValueChange(result)
                showCalculator = false
            }
        )
    }
}

@Composable
fun GoldenCalculatorDialog(
    title: String,
    initialAmount: Double,
    allowNegative: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val gold = LocalExtendedGoldColors.current
    val haptic = LocalHapticFeedback.current

    var expression by remember {
        val initStr = when {
            abs(initialAmount) < 0.001 -> ""
            initialAmount % 1.0 == 0.0 -> initialAmount.toLong().toString()
            else -> String.format(java.util.Locale.US, "%.2f", initialAmount)
        }
        mutableStateOf(initStr)
    }

    val evaluatedValue = remember(expression) {
        SafeExpressionParser.evaluate(expression) ?: 0.0
    }
    val finalClampedValue = if (!allowNegative && evaluatedValue < 0.0) 0.0 else evaluatedValue

    fun appendToken(token: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val ops = setOf("+", "−", "×", "÷")
        if (token in ops) {
            if (expression.isEmpty()) {
                if (token == "−" && allowNegative) expression = "-"
                return
            }
            val last = expression.last().toString()
            expression = if (last in ops || last == "-") {
                expression.dropLast(1) + token
            } else {
                expression + token
            }
        } else {
            if (expression.length < 28) {
                expression += token
            }
        }
    }

    fun applyQuickPreset(delta: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = evaluatedValue + delta
        expression = if (next % 1.0 == 0.0) next.toLong().toString() else String.format(java.util.Locale.US, "%.2f", next)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clickable(enabled = false) {}
                    .testTag("golden_calculator_sheet"),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = gold.calcBackground,
                border = BorderStroke(1.5.dp, gold.goldAccent.copy(alpha = 0.8f)),
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "स्वर्ण कैलकुलेटर • $title",
                                style = MaterialTheme.typography.titleSmall,
                                color = gold.goldHighlight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (allowNegative) "Overdraft (-ve) Allowed" else "Indian Currency (₹) Safe Parser",
                                style = MaterialTheme.typography.labelMedium,
                                color = gold.goldHighlight.copy(alpha = 0.65f)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("calc_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close calculator",
                                tint = gold.goldHighlight
                            )
                        }
                    }

                    // Display Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF140D03))
                            .border(1.dp, gold.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = expression.ifEmpty { "0" },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 16.sp
                                ),
                                color = gold.goldHighlight.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = IndianCurrencyFormatter.format(
                                    finalClampedValue,
                                    showDecimals = finalClampedValue % 1.0 != 0.0
                                ),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp
                                ),
                                color = gold.goldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("calc_display_result")
                            )
                        }
                    }

                    // Quick amount presets
                    val presets = listOf(100, 500, 1000, 5000, 10000)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (allowNegative) {
                            item {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val toggled = -evaluatedValue
                                        expression = if (toggled % 1.0 == 0.0) toggled.toLong().toString() else String.format(java.util.Locale.US, "%.2f", toggled)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = gold.overdraftColor.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, gold.overdraftColor)
                                ) {
                                    Text(
                                        text = "+/- OD",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = gold.goldHighlight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        items(presets) { amount ->
                            Surface(
                                onClick = { applyQuickPreset(amount) },
                                shape = RoundedCornerShape(10.dp),
                                color = gold.calcOpSurface,
                                border = BorderStroke(0.8.dp, gold.goldAccent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "+₹$amount",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = gold.goldHighlight,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Keypad Rows
                    val rows = listOf(
                        listOf("C", "⌫", "%", "÷"),
                        listOf("7", "8", "9", "×"),
                        listOf("4", "5", "6", "−"),
                        listOf("1", "2", "3", "+"),
                        listOf("00", "0", ".", "=")
                    )

                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                val isOp = key in listOf("C", "⌫", "%", "÷", "×", "−", "+", "=")
                                val isEquals = key == "="
                                val isClear = key == "C"
                                Surface(
                                    onClick = {
                                        when (key) {
                                            "C" -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                expression = ""
                                            }
                                            "⌫" -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                            }
                                            "=" -> {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                expression = if (finalClampedValue % 1.0 == 0.0) {
                                                    finalClampedValue.toLong().toString()
                                                } else {
                                                    String.format(java.util.Locale.US, "%.2f", finalClampedValue)
                                                }
                                            }
                                            else -> appendToken(key)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("calc_key_$key"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isEquals -> gold.goldAccent
                                        isClear -> Color(0xFF6E2028)
                                        isOp -> gold.calcOpSurface
                                        else -> gold.calcKeySurface
                                    },
                                    border = BorderStroke(
                                        width = 0.8.dp,
                                        color = if (isEquals) gold.goldHighlight else gold.goldAccent.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "⌫") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Backspace",
                                                tint = gold.goldHighlight,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 19.sp
                                                ),
                                                color = if (isEquals) Color(0xFF1F1403) else gold.goldHighlight,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Apply / Confirm Metallic Gold CTA
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirm(finalClampedValue)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("calc_confirm_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gold.goldAccent,
                            contentColor = Color(0xFF1E1404)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Confirm amount",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "लागू करें • Apply ${IndianCurrencyFormatter.format(finalClampedValue)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
