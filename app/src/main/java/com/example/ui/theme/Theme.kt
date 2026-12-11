package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.model.AccentTheme
import com.example.model.BackgroundStyle

val TouchSwitchShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TouchSwitchTheme(
    accentTheme: AccentTheme = AccentTheme.AMBER,
    backgroundStyle: BackgroundStyle = BackgroundStyle.NAVY,
    content: @Composable () -> Unit
) {
    val (bg, surface, surfaceVariant) = backgroundStyle.palette()
    val outline = backgroundStyle.outlineColor()
    val primary = accentTheme.primaryColor()
    val secondary = accentTheme.secondaryColor()

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = TextOnAccentDark,
        primaryContainer = primary.copy(alpha = 0.16f),
        onPrimaryContainer = primary,
        secondary = secondary,
        onSecondary = TextOnAccentDark,
        secondaryContainer = secondary.copy(alpha = 0.15f),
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
        errorContainer = StatusFailRed.copy(alpha = 0.16f),
        onErrorContainer = StatusFailRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TouchSwitchTypography,
        shapes = TouchSwitchShapes,
        content = content
    )
}
