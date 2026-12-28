package ai.antigem.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

enum class OriginGlassTier { HIGH, BALANCED, SOLID }

/** Falls back to solid when battery saver is on or on Android below 12 (no RenderEffect/AGSL path). */
@Composable
fun rememberOriginGlassTier(): OriginGlassTier {
    val context = LocalContext.current
    val power = remember(context) { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    var saving by remember { mutableStateOf(power?.isPowerSaveMode == true) }
    DisposableEffect(context, power) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                saving = power?.isPowerSaveMode == true
            }
        }
        ContextCompat.registerReceiver(
            context, receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return when {
        saving || Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> OriginGlassTier.SOLID
        else -> OriginGlassTier.HIGH
    }
}

private fun Outline.asPath(): Path = Path().apply {
    when (this@asPath) {
        is Outline.Rectangle -> addRect(rect)
        is Outline.Rounded -> addRoundRect(roundRect)
        is Outline.Generic -> addPath(path)
    }
}

/**
 * Our own OriginOS 7-style Liquid Glass surface: translucent tint, lens-like colour refraction, top specular rim and
 * dispersion edge, drawn in Compose. No vivo shaders, fonts or proprietary assets are used.
 *
 * Drawn in one drawWithCache pass without clip/shadow modifiers: custom-shape graphics layers rendered the radial
 * refraction as hard-edged patches on the target device.
 */
@Composable
fun Modifier.originLiquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color = MaterialTheme.colorScheme.surface,
    tier: OriginGlassTier = rememberOriginGlassTier(),
    shadowElevation: Dp = 8.dp,
): Modifier {
    val dark = isAppInDarkTheme()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val background = MaterialTheme.colorScheme.background
    val white = Color.White
    val alpha = when (tier) {
        OriginGlassTier.HIGH -> if (dark) 0.58f else 0.66f
        OriginGlassTier.BALANCED -> if (dark) 0.90f else 0.92f
        OriginGlassTier.SOLID -> 0.94f
    }
    val bottomAlpha = (alpha + 0.06f).coerceAtMost(0.98f)
    val bottom = lerp(tint, background, if (dark) 0.35f else 0.18f).copy(alpha = bottomAlpha)
    val rim = Brush.linearGradient(
        colors = listOf(
            white.copy(alpha = if (dark) 0.38f else 0.88f),
            white.copy(alpha = if (dark) 0.08f else 0.22f),
            primary.copy(alpha = if (dark) 0.30f else 0.22f),
            white.copy(alpha = if (dark) 0.10f else 0.30f)
        )
    )
    return drawWithCache {
        val w = size.width
        val h = size.height
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = outline.asPath()
        val backgroundBrush = Brush.verticalGradient(
            colors = listOf(tint.copy(alpha = alpha), bottom),
            startY = 0f,
            endY = h
        )
        val highlight = if (tier == OriginGlassTier.SOLID) null else Brush.radialGradient(
            colorStops = arrayOf(0f to white.copy(alpha = if (dark) 0.18f else 0.40f), 1f to Color.Transparent),
            center = Offset(w * 0.14f, -h * 0.05f),
            radius = w * 0.85f
        )
        val cool = if (tier == OriginGlassTier.SOLID) null else Brush.radialGradient(
            colorStops = arrayOf(
                0f to primary.copy(alpha = if (dark) 0.26f else 0.18f),
                1f to Color.Transparent
            ),
            center = Offset(w * 0.96f, h * 1.06f),
            radius = w * 0.9f
        )
        val warm = if (tier == OriginGlassTier.HIGH) Brush.radialGradient(
            colorStops = arrayOf(
                0f to secondary.copy(alpha = if (dark) 0.18f else 0.14f),
                1f to Color.Transparent
            ),
            center = Offset(w * 0.78f, h * 0.12f),
            radius = w * 0.55f
        ) else null
        val shadowPx = shadowElevation.toPx()
        val shadowLayers = if (shadowPx > 0f) {
            val layers = 3
            val baseAlpha = if (dark) 0.16f else 0.055f
            (1..layers).map { i ->
                val spread = shadowPx * (i / layers.toFloat()) * 0.8f
                val shadowOutline = shape.createOutline(
                    Size(w + spread * 2f, h + spread * 2f), layoutDirection, this
                )
                Triple(spread, shadowOutline.asPath(), baseAlpha)
            }
        } else emptyList()
        val stroke = Stroke(width = 1.dp.toPx())
        val shadowOffsetY = shadowPx * 0.3f
        onDrawBehind {
            for ((spread, shadowPath, layerAlpha) in shadowLayers) {
                translate(left = -spread, top = -spread + shadowOffsetY) {
                    drawPath(shadowPath, Color.Black.copy(alpha = layerAlpha))
                }
            }
            clipPath(path) {
                drawRect(brush = backgroundBrush)
                if (highlight != null) drawRect(brush = highlight)
                if (cool != null) drawRect(brush = cool)
                if (warm != null) drawRect(brush = warm)
            }
            drawPath(path, rim, style = stroke)
        }
    }
}
