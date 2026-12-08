package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// --- Premium Golden Palette (Default Heritage Luxury) ---
val GoldPrimary = Color(0xFFB3820B)          // Burnished 24K Gold
val GoldBright = Color(0xFFD4AF37)           // Royal Metallic Gold
val GoldShimmer = Color(0xFFF5E1AE)          // Warm Champagne Gold
val GoldParchment = Color(0xFFFDF8EB)        // Ivory Gold Canvas
val GoldCardSurface = Color(0xFFFFFCF4)      // Warm Silk Card
val GoldCardVariant = Color(0xFFF6E9C8)      // Soft Honey Surface
val GoldDeepBronze = Color(0xFF2B1E08)       // Deep Royal Espresso Ink
val GoldMutedBronze = Color(0xFF6B5326)      // Secondary Warm Bronze Text
val GoldMaroonAccent = Color(0xFF7A1F2B)     // Auspicious Kumkum Maroon
val GoldBorder = Color(0xFFE0C683)           // Embossed Gold Hairline

// --- Semantic Finance Colors ---
val EmeraldIncome = Color(0xFF0E7A4B)
val EmeraldIncomeLight = Color(0xFF3FD68E)
val CrimsonExpense = Color(0xFFB82634)
val CrimsonExpenseLight = Color(0xFFFF6B7A)
val OverdraftWarning = Color(0xFFD95B00)
val TransferBlue = Color(0xFF1D62A8)

// --- Royal Dark Gold Palette ---
val DarkObsidianBg = Color(0xFF0F0D0A)
val DarkCardSurface = Color(0xFF1B1711)
val DarkCardElevated = Color(0xFF262016)
val DarkGoldText = Color(0xFFF6ECD4)
val DarkGoldMuted = Color(0xFFBBA984)
val DarkGoldBorder = Color(0xFF3E321B)

// --- Pearl Light Palette ---
val LightPearlBg = Color(0xFFF8F7F4)
val LightCardSurface = Color(0xFFFFFFFF)
val LightCardVariant = Color(0xFFF1EEE6)
val LightInk = Color(0xFF1F1A12)
val LightMuted = Color(0xFF696154)
val LightBorder = Color(0xFFE4DDD0)

val GoldenColorScheme = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldShimmer,
    onPrimaryContainer = GoldDeepBronze,
    secondary = GoldMaroonAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8DCE0),
    onSecondaryContainer = Color(0xFF450B14),
    tertiary = EmeraldIncome,
    onTertiary = Color.White,
    background = GoldParchment,
    onBackground = GoldDeepBronze,
    surface = GoldCardSurface,
    onSurface = GoldDeepBronze,
    surfaceVariant = GoldCardVariant,
    onSurfaceVariant = GoldMutedBronze,
    outline = GoldBorder,
    outlineVariant = Color(0xFFECDAA8),
    error = CrimsonExpense,
    onError = Color.White
)

val DarkGoldColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = Color(0xFF1A1304),
    primaryContainer = Color(0xFF3B2E0D),
    onPrimaryContainer = GoldShimmer,
    secondary = Color(0xFFE07A86),
    onSecondary = Color(0xFF2B090E),
    secondaryContainer = Color(0xFF4B1820),
    onSecondaryContainer = Color(0xFFFFD9DE),
    tertiary = EmeraldIncomeLight,
    onTertiary = Color(0xFF042917),
    background = DarkObsidianBg,
    onBackground = DarkGoldText,
    surface = DarkCardSurface,
    onSurface = DarkGoldText,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = DarkGoldMuted,
    outline = DarkGoldBorder,
    outlineVariant = Color(0xFF2E2514),
    error = CrimsonExpenseLight,
    onError = Color(0xFF3D060D)
)

val LightGoldColorScheme = lightColorScheme(
    primary = Color(0xFF9C700A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6E7BE),
    onPrimaryContainer = LightInk,
    secondary = GoldMaroonAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8E0E3),
    onSecondaryContainer = Color(0xFF4A0D16),
    tertiary = EmeraldIncome,
    onTertiary = Color.White,
    background = LightPearlBg,
    onBackground = LightInk,
    surface = LightCardSurface,
    onSurface = LightInk,
    surfaceVariant = LightCardVariant,
    onSurfaceVariant = LightMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFEBE5DA),
    error = CrimsonExpense,
    onError = Color.White
)

@Immutable
data class ExtendedGoldColors(
    val goldAccent: Color,
    val goldHighlight: Color,
    val incomeColor: Color,
    val expenseColor: Color,
    val overdraftColor: Color,
    val transferColor: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val calcBackground: Color,
    val calcKeySurface: Color,
    val calcOpSurface: Color,
    val isDark: Boolean
)

val GoldenExtendedColors = ExtendedGoldColors(
    goldAccent = GoldBright,
    goldHighlight = GoldShimmer,
    incomeColor = EmeraldIncome,
    expenseColor = CrimsonExpense,
    overdraftColor = OverdraftWarning,
    transferColor = TransferBlue,
    heroStart = Color(0xFF2E1F06),
    heroEnd = Color(0xFF5A3E0C),
    calcBackground = Color(0xFF221706),
    calcKeySurface = Color(0xFF35260C),
    calcOpSurface = Color(0xFF543B11),
    isDark = false
)

val DarkExtendedColors = ExtendedGoldColors(
    goldAccent = GoldBright,
    goldHighlight = Color(0xFFFFE599),
    incomeColor = EmeraldIncomeLight,
    expenseColor = CrimsonExpenseLight,
    overdraftColor = Color(0xFFFF9B42),
    transferColor = Color(0xFF69B1FF),
    heroStart = Color(0xFF1F1809),
    heroEnd = Color(0xFF423110),
    calcBackground = Color(0xFF120F0A),
    calcKeySurface = Color(0xFF231D13),
    calcOpSurface = Color(0xFF3E3116),
    isDark = true
)

val LightExtendedColors = ExtendedGoldColors(
    goldAccent = Color(0xFFB3820B),
    goldHighlight = Color(0xFFF3DE9E),
    incomeColor = EmeraldIncome,
    expenseColor = CrimsonExpense,
    overdraftColor = OverdraftWarning,
    transferColor = TransferBlue,
    heroStart = Color(0xFF2C200A),
    heroEnd = Color(0xFF5E4312),
    calcBackground = Color(0xFF1E170A),
    calcKeySurface = Color(0xFF2F2513),
    calcOpSurface = Color(0xFF4D3B18),
    isDark = false
)
