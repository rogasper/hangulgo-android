package com.hangulgo.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.PopVioletLight
import com.hangulgo.app.ui.theme.Volt300
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500

/**
 * Original HangulGO Brand Mascot 1:
 * Friendly Hangul Syllable Block Robot with signal antenna, terminal visor, and FinTech Won (₩) emblem.
 */
@Composable
fun MascotSyllableBot(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val s = size / 120f
    val stroke = (size * 0.03f).coerceAtLeast(1.8.dp)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Side ear nubs (PopSky)
        Row(
            modifier = Modifier.offset(y = s * 6f),
            horizontalArrangement = Arrangement.spacedBy(s * 74f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(s * 11f)
                    .height(s * 22f)
                    .background(PopSky, RoundedCornerShape(s * 5f))
                    .border(stroke * 0.9f, Onyx800, RoundedCornerShape(s * 5f))
            )
            Box(
                modifier = Modifier
                    .width(s * 11f)
                    .height(s * 22f)
                    .background(PopSky, RoundedCornerShape(s * 5f))
                    .border(stroke * 0.9f, Onyx800, RoundedCornerShape(s * 5f))
            )
        }

        // Geometric signal antenna
        Column(
            modifier = Modifier.offset(y = -s * 44f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(s * 15f)
                    .background(Volt500, CircleShape)
                    .border(stroke * 0.9f, Onyx800, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(s * 4f)
                    .height(s * 12f)
                    .background(Onyx800)
            )
        }

        // Main rounded syllable-block chassis (PopViolet gradient)
        Box(
            modifier = Modifier
                .offset(y = s * 6f)
                .width(s * 78f)
                .height(s * 74f)
                .background(
                    brush = Brush.linearGradient(colors = listOf(PopVioletLight, PopViolet)),
                    shape = RoundedCornerShape(s * 24f)
                )
                .border(stroke, Onyx800, RoundedCornerShape(s * 24f))
        )

        // Dark terminal visor face
        Box(
            modifier = Modifier
                .offset(y = -s * 2f)
                .width(s * 58f)
                .height(s * 34f)
                .background(Onyx800, RoundedCornerShape(s * 14f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(s * 4f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(s * 14f)) {
                    Box(
                        modifier = Modifier
                            .width(s * 9f)
                            .height(s * 11f)
                            .background(Volt400, RoundedCornerShape(s * 3f))
                    )
                    Box(
                        modifier = Modifier
                            .width(s * 9f)
                            .height(s * 11f)
                            .background(Volt400, RoundedCornerShape(s * 3f))
                    )
                }
                Canvas(
                    modifier = Modifier
                        .width(s * 16f)
                        .height(s * 6f)
                ) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        quadraticTo(
                            x1 = this@Canvas.size.width / 2f,
                            y1 = this@Canvas.size.height,
                            x2 = this@Canvas.size.width,
                            y2 = 0f
                        )
                    }
                    drawPath(
                        path = path,
                        color = Volt400,
                        style = Stroke(
                            width = (stroke * 0.72f).toPx().coerceAtLeast(1.4.dp.toPx()),
                            cap = StrokeCap.Round
                        )
                    )
                }
            }
        }

        // Bottom FinTech Won (₩) emblem pill
        Box(
            modifier = Modifier
                .offset(y = s * 35f)
                .width(s * 26f)
                .height(s * 20f)
                .background(Volt500, CircleShape)
                .border((stroke * 0.72f).coerceAtLeast(1.4.dp), Onyx800, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₩",
                fontSize = (size.value * 0.11f).sp,
                fontWeight = FontWeight.Black,
                color = Onyx800
            )
        }
    }
}

/**
 * Original HangulGO Brand Mascot 2:
 * Stacked Syllable + Batchim Foundation Companion (C+V tile resting on a PopCoral "받침" block).
 */
@Composable
fun MascotBatchimStack(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val s = size / 120f
    val stroke = (size * 0.03f).coerceAtLeast(1.8.dp)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Upper Volt Lime C+V syllable tile
        Box(
            modifier = Modifier
                .offset(y = -s * 14f)
                .width(s * 72f)
                .height(s * 52f)
                .background(
                    brush = Brush.linearGradient(colors = listOf(Volt300, Volt500)),
                    shape = RoundedCornerShape(s * 18f)
                )
                .border(stroke, Onyx800, RoundedCornerShape(s * 18f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(s * 4f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(s * 16f)) {
                    Box(modifier = Modifier.size(s * 8f).background(Onyx800, CircleShape))
                    Box(modifier = Modifier.size(s * 8f).background(Onyx800, CircleShape))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(s * 10f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(s * 7f)
                            .height(s * 5f)
                            .background(PopCoral.copy(alpha = 0.65f), CircleShape)
                    )
                    Canvas(
                        modifier = Modifier
                            .width(s * 14f)
                            .height(s * 6f)
                    ) {
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            quadraticTo(
                                x1 = this@Canvas.size.width / 2f,
                                y1 = this@Canvas.size.height,
                                x2 = this@Canvas.size.width,
                                y2 = 0f
                            )
                        }
                        drawPath(
                            path = path,
                            color = Onyx800,
                            style = Stroke(
                                width = (stroke * 0.78f).toPx().coerceAtLeast(1.4.dp.toPx()),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(s * 7f)
                            .height(s * 5f)
                            .background(PopCoral.copy(alpha = 0.65f), CircleShape)
                    )
                }
            }
        }

        // Lower PopCoral Batchim foundation block
        Box(
            modifier = Modifier
                .offset(y = s * 28f)
                .width(s * 78f)
                .height(s * 34f)
                .background(PopCoral, RoundedCornerShape(s * 14f))
                .border(stroke, Onyx800, RoundedCornerShape(s * 14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "받침",
                fontSize = (size.value * 0.135f).sp,
                fontWeight = FontWeight.Black,
                color = Paper50
            )
        }

        // Top-right PopSky geometric spark diamond
        Box(
            modifier = Modifier
                .offset(x = s * 36f, y = -s * 38f)
                .size(s * 14f)
                .rotate(45f)
                .background(PopSky, RoundedCornerShape(s * 3f))
                .border((stroke * 0.67f).coerceAtLeast(1.3.dp), Onyx800, RoundedCornerShape(s * 3f))
        )
    }
}

/**
 * Original HangulGO Brand Mascot 3:
 * Backend Spec Microchip Companion with 8 Volt Lime pins, Onyx display, and "한글" corner badge.
 */
@Composable
fun MascotSpecChip(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val s = size / 120f
    val stroke = (size * 0.028f).coerceAtLeast(1.7.dp)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Vertical circuit pins (top & bottom)
        Column(verticalArrangement = Arrangement.spacedBy(s * 68f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(s * 20f)) {
                ChipPin(width = s * 10f, height = s * 12f, stroke = stroke)
                ChipPin(width = s * 10f, height = s * 12f, stroke = stroke)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(s * 20f)) {
                ChipPin(width = s * 10f, height = s * 12f, stroke = stroke)
                ChipPin(width = s * 10f, height = s * 12f, stroke = stroke)
            }
        }

        // Horizontal circuit pins (left & right)
        Row(horizontalArrangement = Arrangement.spacedBy(s * 68f)) {
            Column(verticalArrangement = Arrangement.spacedBy(s * 20f)) {
                ChipPin(width = s * 12f, height = s * 10f, stroke = stroke)
                ChipPin(width = s * 12f, height = s * 10f, stroke = stroke)
            }
            Column(verticalArrangement = Arrangement.spacedBy(s * 20f)) {
                ChipPin(width = s * 12f, height = s * 10f, stroke = stroke)
                ChipPin(width = s * 12f, height = s * 10f, stroke = stroke)
            }
        }

        // Microchip chassis (PopViolet)
        Box(
            modifier = Modifier
                .size(s * 72f)
                .background(PopViolet, RoundedCornerShape(s * 20f))
                .border(stroke, Onyx800, RoundedCornerShape(s * 20f))
        )

        // Inner Onyx800 screen with friendly eyes & audio-wave smile
        Box(
            modifier = Modifier
                .width(s * 50f)
                .height(s * 46f)
                .background(Onyx800, RoundedCornerShape(s * 12f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(s * 5f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(s * 12f)) {
                    Box(modifier = Modifier.size(s * 8f).background(Volt400, CircleShape))
                    Box(modifier = Modifier.size(s * 8f).background(Volt400, CircleShape))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(s * 3f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(s * 3f).height(s * 6f).background(PopSky, CircleShape))
                    Box(modifier = Modifier.width(s * 3f).height(s * 10f).background(Volt400, CircleShape))
                    Box(modifier = Modifier.width(s * 3f).height(s * 7f).background(Volt400, CircleShape))
                    Box(modifier = Modifier.width(s * 3f).height(s * 6f).background(PopSky, CircleShape))
                }
            }
        }

        // Top-right "한글" sticker pill
        Box(
            modifier = Modifier
                .offset(x = s * 30f, y = -s * 34f)
                .rotate(8f)
                .background(Volt500, CircleShape)
                .border((stroke * 0.7f).coerceAtLeast(1.3.dp), Onyx800, CircleShape)
                .padding(horizontal = s * 7f, vertical = s * 3f)
        ) {
            Text(
                text = "한글",
                fontSize = (size.value * 0.095f).sp,
                fontWeight = FontWeight.Black,
                color = Onyx800
            )
        }
    }
}

@Composable
private fun ChipPin(width: Dp, height: Dp, stroke: Dp) {
    val corner = minOf(width, height) * 0.35f
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(Volt500, RoundedCornerShape(corner))
            .border(stroke * 0.85f, Onyx800, RoundedCornerShape(corner))
    )
}

@Preview(showBackground = true)
@Composable
private fun MascotsPreview() {
    Row(
        modifier = Modifier
            .background(Paper100)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MascotBatchimStack(size = 64.dp)
        MascotSyllableBot(size = 72.dp)
        MascotSpecChip(size = 64.dp)
    }
}
