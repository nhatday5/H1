package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CockpitPillSurface
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.HyperViolet
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextPrimaryDark

/**
 * Esports Tactical Cockpit OLED backdrop: pure pitch-black base, subtle precision
 * telemetry cross-grid, and sharp razor zenith edge lighting (zero decorative photos).
 */
@Composable
fun MidnightAmbientBackdrop(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit
) {
    val bgBase = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBase)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Razor-subtle Esports zenith scan light (Cyan left + Hyper Violet right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.08f),
                            accentColor.copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.25f, -h * 0.04f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.25f, -h * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HyperViolet.copy(alpha = 0.055f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.06f),
                        radius = w * 0.7f
                    ),
                    radius = w * 0.7f,
                    center = Offset(w * 0.85f, h * 0.06f)
                )

                // Precision cockpit telemetry crosshair ticks
                val step = 36.dp.toPx()
                val arm = 2.dp.toPx()
                val tickColor = Color.White.copy(alpha = 0.045f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        drawLine(tickColor, Offset(x - arm, y), Offset(x + arm, y), strokeWidth = 1f)
                        drawLine(tickColor, Offset(x, y - arm), Offset(x, y + arm), strokeWidth = 1f)
                        x += step
                    }
                    y += step
                }
            },
        content = content
    )
}

/**
 * Esports Tactical Cockpit Carbon Panel with razor-sharp 1dp perimeter border
 * and crisp top-edge specular telemetry highlight.
 */
@Composable
fun GamingGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    accentBorder: Color? = null,
    contentPadding: Dp = 15.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val borderBrush = if (accentBorder != null) {
        Brush.verticalGradient(
            colors = listOf(
                accentBorder.copy(alpha = 0.65f),
                accentBorder.copy(alpha = 0.22f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                GlassBorderLight,
                outlineColor.copy(alpha = 0.85f),
                GlassBorderSubtle
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        surfaceColor.copy(alpha = 0.98f),
                        surfaceColor.copy(alpha = 0.94f)
                    )
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

/**
 * Minimalist Esports hardware signature badge for "by @nhatday05".
 */
@Composable
fun CreatorBylinePill(
    modifier: Modifier = Modifier,
    showAvatar: Boolean = false,
    compact: Boolean = false
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = CockpitPillSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    primary.copy(alpha = 0.55f),
                    HyperViolet.copy(alpha = 0.45f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 9.dp else 12.dp,
                vertical = if (compact) 4.dp else 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 6.dp else 7.dp)
                    .clip(CircleShape)
                    .background(TelemetryCyan)
            )
            Text(
                text = "by @nhatday05",
                fontFamily = MonoFontFamily,
                style = if (compact) {
                    MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp)
                } else {
                    MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp)
                },
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "Verified creator",
                tint = TelemetryCyan,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
        }
    }
}
