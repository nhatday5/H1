package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

// Navy Dark Gaming Palette
val NavyBackground = Color(0xFF0A0F1E)
val NavySurface = Color(0xFF11192E)
val NavySurfaceVariant = Color(0xFF1A2542)
val NavyOutline = Color(0xFF283659)

// AMOLED Pure Black Gaming Palette
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0B0F17)
val AmoledSurfaceVariant = Color(0xFF141B29)
val AmoledOutline = Color(0xFF232E42)

// Graphite Industrial Palette
val GraphiteBackground = Color(0xFF121418)
val GraphiteSurface = Color(0xFF1A1E25)
val GraphiteSurfaceVariant = Color(0xFF242A34)
val GraphiteOutline = Color(0xFF343C4A)

// Semantic Status Colors
val StatusPassGreen = Color(0xFF22C55E)
val StatusWarnAmber = Color(0xFFF59E0B)
val StatusFailRed = Color(0xFFEF4444)
val TelemetryCyan = Color(0xFF38BDF8)

// Text Hierarchy
val TextPrimaryDark = Color(0xFFF1F5F9)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextOnAccentDark = Color(0xFF090D16)

fun AccentTheme.primaryColor(): Color = Color(hex)

fun AccentTheme.secondaryColor(): Color = when (this) {
    AccentTheme.AMBER -> Color(0xFF38BDF8)
    AccentTheme.SKY -> Color(0xFFF59E0B)
    AccentTheme.EMERALD -> Color(0xFF38BDF8)
    AccentTheme.PURPLE -> Color(0xFF22D3EE)
    AccentTheme.CRIMSON -> Color(0xFFFB923C)
    AccentTheme.ORANGE -> Color(0xFF38BDF8)
}

fun BackgroundStyle.palette(): Triple<Color, Color, Color> = when (this) {
    BackgroundStyle.NAVY -> Triple(NavyBackground, NavySurface, NavySurfaceVariant)
    BackgroundStyle.AMOLED -> Triple(AmoledBackground, AmoledSurface, AmoledSurfaceVariant)
    BackgroundStyle.GRAPHITE -> Triple(GraphiteBackground, GraphiteSurface, GraphiteSurfaceVariant)
}

fun BackgroundStyle.outlineColor(): Color = when (this) {
    BackgroundStyle.NAVY -> NavyOutline
    BackgroundStyle.AMOLED -> AmoledOutline
    BackgroundStyle.GRAPHITE -> GraphiteOutline
}
