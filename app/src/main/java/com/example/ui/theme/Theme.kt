package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

val TouchSwitchShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TouchSwitchTheme(
    accentTheme: AccentTheme = AccentTheme.INDIGO,
    backgroundStyle: BackgroundStyle = BackgroundStyle.NAVY,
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
        primaryContainer = primary.copy(alpha = 0.22f),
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
        outlineVariant = outline.copy(alpha = 0.55f),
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
