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
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TelemetryCyan

/**
 * Ultra-clean Obsidian Carbon studio backdrop with an architectural micro-dot matrix
 * and whisper-subtle zenith lighting (zero noisy glow blobs, zero decorative photos).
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

                // Whisper-subtle zenith rim light at top center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.085f),
                            accentColor.copy(alpha = 0.025f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, -h * 0.04f),
                        radius = w * 0.95f
                    ),
                    radius = w * 0.95f,
                    center = Offset(w * 0.5f, -h * 0.04f)
                )

                // Precision micro-dot grid (Linear / Teenage Engineering hardware finish)
                val step = 28.dp.toPx()
                val dotRadius = 0.8.dp.toPx()
                val dotColor = Color.White.copy(alpha = 0.04f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            },
        content = content
    )
}

/**
 * Minimalist Carbon Bento Surface with Liquid Glass 2.0 top-edge specular hairline refraction.
 */
@Composable
fun GamingGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    accentBorder: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderBrush = if (accentBorder != null) {
        Brush.verticalGradient(
            colors = listOf(
                accentBorder.copy(alpha = 0.42f),
                GlassBorderSubtle
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                GlassBorderLight,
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
                        surfaceColor.copy(alpha = 0.96f),
                        surfaceColor.copy(alpha = 0.88f)
                    )
                )
            )
            .border(width = 0.85.dp, brush = borderBrush, shape = shape)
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
 * Pure minimalist hardware signature pill for "by @nhatday05" — zero cartoon raster avatars.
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
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFF141722),
        border = BorderStroke(
            width = 0.85.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    primary.copy(alpha = 0.35f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 12.dp,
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
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE6EAF2)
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
