package com.hangulgo.app.ui.icons

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Volt400

enum class HangulGoIconKind(val usesSolidFill: Boolean = false) {
    HOME,
    BLOCKS,
    BOOK_CODE,
    USER_CHART,
    BOLT(usesSolidFill = true),
    FLAME(usesSolidFill = true),
    SPEAKER,
    WAVEFORM,
    SEARCH,
    CHECK,
    CLOSE,
    ARROW_RIGHT,
    BACKSPACE,
    EYE_OFF,
    EYE,
    TURTLE,
    SPARKLES,
    SNOWFLAKE,
    LIGHTBULB,
    LAYERS
}

/**
 * Custom 24x24 neo-brutalist vector icon library (2px-stroke feel, zero system emojis).
 */
object HangulGoIcons {
    private val cache = mutableMapOf<HangulGoIconKind, ImageVector>()

    fun imageVector(kind: HangulGoIconKind): ImageVector {
        return cache.getOrPut(kind) { buildVector(kind) }
    }

    private fun buildVector(kind: HangulGoIconKind): ImageVector {
        val builder = ImageVector.Builder(
            name = "HangulGo_${kind.name}",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        )

        val fillBrush = if (kind.usesSolidFill) SolidColor(Color.Black) else null
        val strokeBrush = SolidColor(Color.Black)
        val strokeWidth = if (kind.usesSolidFill) 1.4f else 2.2f

        builder.addPath(
            pathData = buildPath(kind).nodes,
            fill = fillBrush,
            stroke = strokeBrush,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )

        return builder.build()
    }

    private fun buildPath(kind: HangulGoIconKind): PathBuilder {
        val p = PathBuilder()
        when (kind) {
            HangulGoIconKind.HOME -> {
                p.moveTo(3f, 10.5f)
                p.lineTo(12f, 3f)
                p.lineTo(21f, 10.5f)
                p.lineTo(21f, 20f)
                p.quadTo(21f, 21f, 20f, 21f)
                p.lineTo(14.5f, 21f)
                p.lineTo(14.5f, 14.5f)
                p.lineTo(9.5f, 14.5f)
                p.lineTo(9.5f, 21f)
                p.lineTo(4f, 21f)
                p.quadTo(3f, 21f, 3f, 20f)
                p.close()
            }

            HangulGoIconKind.BLOCKS -> {
                p.addRoundedRect(3f, 3f, 7.5f, 7.5f, 2f)
                p.addRoundedRect(13.5f, 3f, 7.5f, 7.5f, 2f)
                p.addRoundedRect(3f, 13.5f, 18f, 7.5f, 2f)
            }

            HangulGoIconKind.BOOK_CODE -> {
                p.moveTo(4f, 5.5f)
                p.quadTo(4f, 3f, 6.5f, 3f)
                p.lineTo(20f, 3f)
                p.lineTo(20f, 19f)
                p.lineTo(6.5f, 19f)
                p.quadTo(4f, 19f, 4f, 21.5f)
                p.close()

                p.moveTo(4f, 19.5f)
                p.quadTo(4f, 17f, 6.5f, 17f)
                p.lineTo(20f, 17f)

                p.moveTo(10f, 8f)
                p.lineTo(8f, 10f)
                p.lineTo(10f, 12f)

                p.moveTo(14f, 8f)
                p.lineTo(16f, 10f)
                p.lineTo(14f, 12f)
            }

            HangulGoIconKind.USER_CHART -> {
                p.addCircle(cx = 12f, cy = 8f, r = 3.5f)
                p.moveTo(5f, 19.5f)
                p.curveTo(7f, 15.2f, 17f, 15.2f, 19f, 19.5f)
                p.addLine(18.5f, 4.5f, 18.5f, 7.5f)
                p.addLine(17f, 6f, 20f, 6f)
            }

            HangulGoIconKind.BOLT -> {
                p.moveTo(13f, 2f)
                p.lineTo(4.5f, 13.5f)
                p.lineTo(11f, 13.5f)
                p.lineTo(10f, 22f)
                p.lineTo(19.5f, 10.5f)
                p.lineTo(13f, 10.5f)
                p.close()
            }

            HangulGoIconKind.FLAME -> {
                p.moveTo(12.5f, 2.5f)
                p.curveTo(13.2f, 7f, 7f, 10.5f, 7f, 15f)
                p.curveTo(7f, 21.5f, 18f, 21.5f, 18f, 15f)
                p.curveTo(18f, 11.3f, 15.4f, 8.8f, 13.9f, 6.8f)
                p.curveTo(13.4f, 8.3f, 12.3f, 9.1f, 11.5f, 9.1f)
                p.curveTo(12.0f, 7.0f, 12.9f, 4.9f, 12.5f, 2.5f)
                p.close()
            }

            HangulGoIconKind.SPEAKER -> {
                p.moveTo(11f, 5f)
                p.lineTo(6f, 9f)
                p.lineTo(3f, 9f)
                p.lineTo(3f, 15f)
                p.lineTo(6f, 15f)
                p.lineTo(11f, 19f)
                p.close()

                p.moveTo(15.5f, 8.5f)
                p.quadTo(18.5f, 12f, 15.5f, 15.5f)
                p.moveTo(18.5f, 5.5f)
                p.quadTo(23f, 12f, 18.5f, 18.5f)
            }

            HangulGoIconKind.WAVEFORM -> {
                p.addLine(4f, 9f, 4f, 15f)
                p.addLine(8f, 5f, 8f, 19f)
                p.addLine(12f, 3f, 12f, 21f)
                p.addLine(16f, 6f, 16f, 18f)
                p.addLine(20f, 9f, 20f, 15f)
            }

            HangulGoIconKind.SEARCH -> {
                p.addCircle(cx = 11f, cy = 11f, r = 7f)
                p.addLine(16.5f, 16.5f, 20f, 20f)
            }

            HangulGoIconKind.CHECK -> {
                p.moveTo(5f, 12.5f)
                p.lineTo(9.5f, 17f)
                p.lineTo(19f, 7.5f)
            }

            HangulGoIconKind.CLOSE -> {
                p.addLine(6f, 6f, 18f, 18f)
                p.addLine(18f, 6f, 6f, 18f)
            }

            HangulGoIconKind.ARROW_RIGHT -> {
                p.addLine(5f, 12f, 19f, 12f)
                p.moveTo(13f, 6f)
                p.lineTo(19f, 12f)
                p.lineTo(13f, 18f)
            }

            HangulGoIconKind.BACKSPACE -> {
                p.moveTo(9f, 5f)
                p.lineTo(20f, 5f)
                p.quadTo(21f, 5f, 21f, 6f)
                p.lineTo(21f, 18f)
                p.quadTo(21f, 19f, 20f, 19f)
                p.lineTo(9f, 19f)
                p.lineTo(3f, 12f)
                p.close()
                p.addLine(12f, 9.5f, 17f, 14.5f)
                p.addLine(17f, 9.5f, 12f, 14.5f)
            }

            HangulGoIconKind.EYE_OFF -> {
                p.addLine(3f, 3f, 21f, 21f)
                p.moveTo(2.5f, 12f)
                p.quadTo(6f, 5f, 12f, 5f)
                p.quadTo(18f, 5f, 21.5f, 12f)
                p.moveTo(2.5f, 12f)
                p.quadTo(6f, 19f, 12f, 19f)
                p.quadTo(18f, 19f, 21.5f, 12f)
                p.addCircle(cx = 12f, cy = 12f, r = 2.5f)
            }

            HangulGoIconKind.EYE -> {
                p.moveTo(2.5f, 12f)
                p.quadTo(6f, 5f, 12f, 5f)
                p.quadTo(18f, 5f, 21.5f, 12f)
                p.quadTo(18f, 19f, 12f, 19f)
                p.quadTo(6f, 19f, 2.5f, 12f)
                p.close()
                p.addCircle(cx = 12f, cy = 12f, r = 3f)
            }

            HangulGoIconKind.TURTLE -> {
                p.moveTo(5f, 14f)
                p.curveTo(5f, 6f, 19f, 6f, 19f, 14f)
                p.close()
                p.moveTo(19f, 13f)
                p.lineTo(21.5f, 13f)
                p.quadTo(23.5f, 14.5f, 21.5f, 16f)
                p.lineTo(19f, 16f)
                p.addLine(7f, 14f, 7f, 17f)
                p.addLine(16f, 14f, 16f, 17f)
                p.addLine(3f, 15f, 5f, 15f)
            }

            HangulGoIconKind.SPARKLES -> {
                p.moveTo(12f, 3f)
                p.lineTo(13.8f, 7.8f)
                p.lineTo(18.5f, 9.5f)
                p.lineTo(13.8f, 11.2f)
                p.lineTo(12f, 16f)
                p.lineTo(10.2f, 11.2f)
                p.lineTo(5.5f, 9.5f)
                p.lineTo(10.2f, 7.8f)
                p.close()

                p.moveTo(19f, 16f)
                p.lineTo(19.8f, 18.2f)
                p.lineTo(22f, 19f)
                p.lineTo(19.8f, 19.8f)
                p.lineTo(19f, 22f)
                p.lineTo(18.2f, 19.8f)
                p.lineTo(16f, 19f)
                p.lineTo(18.2f, 18.2f)
                p.close()
            }

            HangulGoIconKind.SNOWFLAKE -> {
                p.addLine(12f, 2f, 12f, 22f)
                p.addLine(2f, 12f, 22f, 12f)
                p.addLine(4.9f, 4.9f, 19.1f, 19.1f)
                p.addLine(19.1f, 4.9f, 4.9f, 19.1f)
            }

            HangulGoIconKind.LIGHTBULB -> {
                p.addLine(9f, 18f, 15f, 18f)
                p.addLine(10f, 21f, 14f, 21f)
                p.moveTo(8.5f, 14.5f)
                p.curveTo(7f, 13.3f, 6f, 11.5f, 6f, 9.5f)
                p.curveTo(6f, 2f, 18f, 2f, 18f, 9.5f)
                p.curveTo(18f, 11.5f, 17f, 13.3f, 15.5f, 14.5f)
                p.lineTo(14.5f, 16.5f)
                p.lineTo(9.5f, 16.5f)
                p.close()
            }

            HangulGoIconKind.LAYERS -> {
                p.moveTo(12f, 3f)
                p.lineTo(21f, 7.5f)
                p.lineTo(12f, 12f)
                p.lineTo(3f, 7.5f)
                p.close()

                p.moveTo(3f, 12f)
                p.lineTo(12f, 16.5f)
                p.lineTo(21f, 12f)

                p.moveTo(3f, 16.5f)
                p.lineTo(12f, 21f)
                p.lineTo(21f, 16.5f)
            }
        }
        return p
    }

    private fun PathBuilder.addLine(x1: Float, y1: Float, x2: Float, y2: Float) {
        moveTo(x1, y1)
        lineTo(x2, y2)
    }

    private fun PathBuilder.addCircle(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcTo(
            horizontalEllipseRadius = r,
            verticalEllipseRadius = r,
            theta = 0f,
            isMoreThanHalf = true,
            isPositiveArc = true,
            x1 = cx + r,
            y1 = cy
        )
        arcTo(
            horizontalEllipseRadius = r,
            verticalEllipseRadius = r,
            theta = 0f,
            isMoreThanHalf = true,
            isPositiveArc = true,
            x1 = cx - r,
            y1 = cy
        )
    }

    private fun PathBuilder.addRoundedRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
        moveTo(x + r, y)
        lineTo(x + w - r, y)
        quadTo(x + w, y, x + w, y + r)
        lineTo(x + w, y + h - r)
        quadTo(x + w, y + h, x + w - r, y + h)
        lineTo(x + r, y + h)
        quadTo(x, y + h, x, y + h - r)
        lineTo(x, y + r)
        quadTo(x, y, x + r, y)
        close()
    }
}

@Composable
fun HangulGoIcon(
    kind: HangulGoIconKind,
    contentDescription: String? = null,
    size: Dp = 16.dp,
    tint: Color = Onyx800,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = HangulGoIcons.imageVector(kind),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun AnimatedWaveformIcon(
    isAnimating: Boolean,
    size: Dp = 16.dp,
    color: Color = Volt400,
    modifier: Modifier = Modifier
) {
    val baseHeights = listOf(0.42f, 0.78f, 1.0f, 0.68f, 0.42f)
    val barWidth = (size * 0.12f).coerceAtLeast(1.6.dp)
    val spacing = (size * 0.12f).coerceAtLeast(1.5.dp)

    val transition = rememberInfiniteTransition(label = "waveform")
    val fractions = baseHeights.mapIndexed { index, base ->
        if (isAnimating) {
            val anim by transition.animateFloat(
                initialValue = if (index % 2 == 0) 0.35f else 0.9f,
                targetValue = if (index % 2 == 0) 0.95f else 0.42f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 450,
                        delayMillis = index * 90,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "wave_bar_$index"
            )
            anim
        } else {
            base
        }
    }

    Row(
        modifier = modifier.size(size),
        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        fractions.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(size * frac)
                    .background(color = color, shape = CircleShape)
            )
        }
    }
}
