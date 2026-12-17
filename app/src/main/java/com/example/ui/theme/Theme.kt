package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

// Sharp Technical Esports Cockpit Geometry
val TouchSwitchShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TouchSwitchTheme(
    accentTheme: AccentTheme = AccentTheme.SKY,
    backgroundStyle: BackgroundStyle = BackgroundStyle.AMOLED,
    content: @Composable () -> Unit
) {
    val (bg, surface, surfaceVariant) = backgroundStyle.palette()
    val outline = backgroundStyle.outlineColor()
    val primary = accentTheme.primaryColor()
    val onPrimary = accentTheme.onPrimaryColor()
    val secondary = accentTheme.secondaryColor()

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primary.copy(alpha = 0.20f),
        onPrimaryContainer = primary,
        secondary = secondary,
        onSecondary = TextOnAccentDark,
        secondaryContainer = secondary.copy(alpha = 0.18f),
        onSecondaryContainer = secondary,
        tertiary = StatusPassGreen,
        onTertiary = TextOnAccentDark,
        background = bg,
        onBackground = TextPrimaryDark,
        surface = surface,
        onSurface = TextPrimaryDark,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = TextSecondaryDark,
        outline = outline,
        outlineVariant = outline.copy(alpha = 0.65f),
        error = StatusFailRed,
        onError = TextPrimaryDark,
        errorContainer = StatusFailRed.copy(alpha = 0.18f),
        onErrorContainer = StatusFailRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TouchSwitchTypography,
        shapes = TouchSwitchShapes,
        content = content
    )
}
