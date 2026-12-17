package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

// Esports Tactical Cockpit — Pure OLED Pitch Black (Default)
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF090B10)
val AmoledSurfaceVariant = Color(0xFF111520)
val AmoledOutline = Color(0xFF23293A)

// Obsidian Carbon Night Palette
val NavyBackground = Color(0xFF07090F)
val NavySurface = Color(0xFF0E111A)
val NavySurfaceVariant = Color(0xFF161B28)
val NavyOutline = Color(0xFF262E42)

// Satin Graphite Studio Palette
val GraphiteBackground = Color(0xFF0E1016)
val GraphiteSurface = Color(0xFF161922)
val GraphiteSurfaceVariant = Color(0xFF1F2430)
val GraphiteOutline = Color(0xFF30374A)

// Esports Telemetry Accents & Semantic Cockpit Surfaces
val ElectricCyan = Color(0xFF00E5FF)
val HyperViolet = Color(0xFFB366FF)
val NeonIndigo = Color(0xFF6E7BFF)
val NeonViolet = HyperViolet
val NeonMagenta = Color(0xFFD946EF)
val AmbientGlowTop = Color(0xFF17274A)
val AmbientGlowSide = Color(0xFF151C36)

// Razor-Sharp Cockpit Borders & Recessed Instrument Wells
val GlassBorderLight = Color(0x28FFFFFF)
val GlassBorderSubtle = Color(0x14FFFFFF)
val GlassSurfaceTint = Color(0xF2090B10)
val GlassDockSurface = Color(0xF507090E)
val RecessedWellSurface = Color(0xFF06080D)
val CockpitWellSurface = Color(0xFF05070B)
val CockpitActiveTile = Color(0xFF131826)
val CockpitPillSurface = Color(0xFF10141F)

// Crisp Semantic Telemetry Colors
val StatusPassGreen = Color(0xFF14F195)
val StatusWarnAmber = Color(0xFFFFB020)
val StatusFailRed = Color(0xFFFF3B5C)
val TelemetryCyan = ElectricCyan

// High-Contrast Architectural Typography Hierarchy
val TextPrimaryDark = Color(0xFFF5F8FF)
val TextSecondaryDark = Color(0xFF8C97B0)
val TextOnAccentDark = Color(0xFF05070C)
val TextOnAccentLight = Color(0xFFFFFFFF)

fun AccentTheme.primaryColor(): Color = when (this) {
    AccentTheme.SKY -> ElectricCyan
    AccentTheme.PURPLE -> HyperViolet
    AccentTheme.INDIGO -> NeonIndigo
    else -> Color(hex)
}

fun AccentTheme.onPrimaryColor(): Color = when (this) {
    AccentTheme.INDIGO, AccentTheme.PURPLE, AccentTheme.CRIMSON -> TextOnAccentLight
    AccentTheme.AMBER, AccentTheme.SKY, AccentTheme.EMERALD, AccentTheme.ORANGE -> TextOnAccentDark
}

fun AccentTheme.secondaryColor(): Color = when (this) {
    AccentTheme.SKY -> HyperViolet
    AccentTheme.INDIGO -> ElectricCyan
    AccentTheme.AMBER -> ElectricCyan
    AccentTheme.EMERALD -> ElectricCyan
    AccentTheme.PURPLE -> ElectricCyan
    AccentTheme.CRIMSON -> StatusWarnAmber
    AccentTheme.ORANGE -> ElectricCyan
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
