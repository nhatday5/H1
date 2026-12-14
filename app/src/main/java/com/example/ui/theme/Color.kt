package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

// Obsidian Carbon Precision Palette (Linear × Apple Pro Control × Nothing OS)
val NavyBackground = Color(0xFF090A0F)
val NavySurface = Color(0xFF11131B)
val NavySurfaceVariant = Color(0xFF181B26)
val NavyOutline = Color(0xFF262B3A)

// Pure OLED Black Precision Palette
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0A0B10)
val AmoledSurfaceVariant = Color(0xFF13151E)
val AmoledOutline = Color(0xFF222633)

// Satin Graphite Studio Palette
val GraphiteBackground = Color(0xFF101218)
val GraphiteSurface = Color(0xFF181B24)
val GraphiteSurfaceVariant = Color(0xFF222632)
val GraphiteOutline = Color(0xFF313748)

// Minimalist Liquid Glass 2.0 & Hairline Specular Tokens
val NeonIndigo = Color(0xFF6E7BFF)
val NeonViolet = Color(0xFF8B7CFF)
val NeonMagenta = Color(0xFFD946EF)
val AmbientGlowTop = Color(0xFF273066)
val AmbientGlowSide = Color(0xFF1A2240)
val GlassBorderLight = Color(0x24FFFFFF)
val GlassBorderSubtle = Color(0x0EFFFFFF)
val GlassSurfaceTint = Color(0xEB11131B)
val GlassDockSurface = Color(0xF00F1119)
val RecessedWellSurface = Color(0xFF0B0D13)

// Crisp Semantic Telemetry Colors
val StatusPassGreen = Color(0xFF10E88A)
val StatusWarnAmber = Color(0xFFF5B041)
val StatusFailRed = Color(0xFFFF556E)
val TelemetryCyan = Color(0xFF22D3EE)

// High-Contrast Architectural Typography Hierarchy
val TextPrimaryDark = Color(0xFFF4F6FA)
val TextSecondaryDark = Color(0xFF8E97AD)
val TextOnAccentDark = Color(0xFF07090F)
val TextOnAccentLight = Color(0xFFFFFFFF)

fun AccentTheme.primaryColor(): Color = when (this) {
    AccentTheme.INDIGO -> NeonIndigo
    else -> Color(hex)
}

fun AccentTheme.onPrimaryColor(): Color = when (this) {
    AccentTheme.INDIGO, AccentTheme.PURPLE, AccentTheme.CRIMSON -> TextOnAccentLight
    AccentTheme.AMBER, AccentTheme.SKY, AccentTheme.EMERALD, AccentTheme.ORANGE -> TextOnAccentDark
}

fun AccentTheme.secondaryColor(): Color = when (this) {
    AccentTheme.INDIGO -> TelemetryCyan
    AccentTheme.AMBER -> TelemetryCyan
    AccentTheme.SKY -> NeonViolet
    AccentTheme.EMERALD -> TelemetryCyan
    AccentTheme.PURPLE -> TelemetryCyan
    AccentTheme.CRIMSON -> Color(0xFFFB923C)
    AccentTheme.ORANGE -> TelemetryCyan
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
