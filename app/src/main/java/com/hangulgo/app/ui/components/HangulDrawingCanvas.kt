package com.hangulgo.app.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.hangul.GuidedStroke
import com.hangulgo.app.core.hangul.HangulStrokeGuide
import com.hangulgo.app.core.hangul.StrokeEvalResult
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate400
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object HangulStrokeEvaluator {
    private const val GRID_SIZE = 96

    /**
     * Evaluates user touchscreen strokes against an offscreen rendered glyph template (100% offline).
     */
    fun evaluate(
        glyph: String,
        strokes: List<List<Offset>>,
        canvasSizePx: Float
    ): StrokeEvalResult {
        if (glyph.isBlank() || strokes.isEmpty() || canvasSizePx <= 0f) {
            return StrokeEvalResult(0, 0, 0, false)
        }

        val coreMask = renderGlyphMask(glyph = glyph, strokeExtraWidth = 0f)
        val toleranceMask = renderGlyphMask(glyph = glyph, strokeExtraWidth = 10f)
        val userMask = renderUserStrokesMask(strokes = strokes, canvasSizePx = canvasSizePx)

        return HangulStrokeGuide.evaluateStrokeCoverage(
            templateCore = coreMask,
            templateTolerance = toleranceMask,
            userInk = userMask
        )
    }

    private fun renderGlyphMask(glyph: String, strokeExtraWidth: Float): BooleanArray {
        val bitmap = Bitmap.createBitmap(GRID_SIZE, GRID_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = GRID_SIZE * 0.62f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            style = if (strokeExtraWidth > 0f) Paint.Style.FILL_AND_STROKE else Paint.Style.FILL
            strokeWidth = strokeExtraWidth
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        val fm = paint.fontMetrics
        val baseline = (GRID_SIZE / 2f) - ((fm.ascent + fm.descent) / 2f)
        canvas.drawText(glyph, GRID_SIZE / 2f, baseline, paint)

        val pixels = IntArray(GRID_SIZE * GRID_SIZE)
        bitmap.getPixels(pixels, 0, GRID_SIZE, 0, 0, GRID_SIZE, GRID_SIZE)
        bitmap.recycle()
        return BooleanArray(pixels.size) { idx -> AndroidColor.alpha(pixels[idx]) > 40 }
    }

    private fun renderUserStrokesMask(
        strokes: List<List<Offset>>,
        canvasSizePx: Float
    ): BooleanArray {
        val bitmap = Bitmap.createBitmap(GRID_SIZE, GRID_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val scale = GRID_SIZE / canvasSizePx
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 10f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        strokes.forEach { stroke ->
            if (stroke.size == 1) {
                val p = stroke.first()
                canvas.drawCircle(p.x * scale, p.y * scale, 5f, paint.apply { style = Paint.Style.FILL })
                paint.style = Paint.Style.STROKE
            } else if (stroke.size > 1) {
                val path = android.graphics.Path()
                path.moveTo(stroke.first().x * scale, stroke.first().y * scale)
                for (i in 1 until stroke.size) {
                    path.lineTo(stroke[i].x * scale, stroke[i].y * scale)
                }
                canvas.drawPath(path, paint)
            }
        }

        val pixels = IntArray(GRID_SIZE * GRID_SIZE)
        bitmap.getPixels(pixels, 0, GRID_SIZE, 0, 0, GRID_SIZE, GRID_SIZE)
        bitmap.recycle()
        return BooleanArray(pixels.size) { idx -> AndroidColor.alpha(pixels[idx]) > 40 }
    }
}

@Composable
fun HangulDrawingCanvas(
    glyph: String,
    strokes: List<List<Offset>>,
    guidedStrokes: List<GuidedStroke>,
    showGuide: Boolean,
    showStrokeOrder: Boolean,
    onAddStroke: (List<Offset>) -> Unit,
    onCanvasSizeChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    canvasSize: Dp = 236.dp
) {
    var activeStroke by remember(glyph) { mutableStateOf<List<Offset>>(emptyList()) }
    val shape = RoundedCornerShape(20.dp)
    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    Box(
        modifier = modifier
            .size(canvasSize)
            .clip(shape)
            .background(Paper100)
            .border(1.dp, Slate200, shape)
            .onSizeChanged { size ->
                if (size.width > 0) onCanvasSizeChanged(size.width.toFloat())
            }
            .pointerInput(glyph) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        activeStroke = listOf(startOffset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        activeStroke = activeStroke + change.position
                    },
                    onDragEnd = {
                        if (activeStroke.isNotEmpty()) {
                            onAddStroke(activeStroke)
                        }
                        activeStroke = emptyList()
                    },
                    onDragCancel = {
                        activeStroke = emptyList()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Ghost template letter (Level 1 tracing guide)
        if (showGuide) {
            Text(
                text = glyph,
                fontSize = 136.sp,
                fontWeight = FontWeight.Bold,
                color = Onyx800.copy(alpha = 0.09f)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 4-quadrant dashed practice grid
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            drawLine(
                color = Slate200,
                start = Offset(w / 2f, 12.dp.toPx()),
                end = Offset(w / 2f, h - 12.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
            drawLine(
                color = Slate200,
                start = Offset(12.dp.toPx(), h / 2f),
                end = Offset(w - 12.dp.toPx(), h / 2f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )

            // Level 2: Guided stroke order arrows + step badges
            if (showStrokeOrder && guidedStrokes.isNotEmpty()) {
                val activeStepIdx = strokes.size
                guidedStrokes.forEachIndexed { idx, guided ->
                    if (guided.points.size >= 2) {
                        val isCurrentStep = idx == activeStepIdx
                        val isDoneStep = idx < activeStepIdx
                        val guideColor = when {
                            isCurrentStep -> PopViolet
                            isDoneStep -> Slate400.copy(alpha = 0.35f)
                            else -> Slate400.copy(alpha = 0.65f)
                        }

                        val pts = guided.points.map { Offset(it.x * w, it.y * h) }
                        if (guided.isCircle) {
                            val top = pts[0]
                            val left = pts[1]
                            val bottom = pts[2]
                            val right = pts[3]
                            val center = Offset((left.x + right.x) / 2f, (top.y + bottom.y) / 2f)
                            val radius = (right.x - left.x) / 2f
                            drawCircle(
                                color = guideColor,
                                radius = radius,
                                center = center,
                                style = Stroke(
                                    width = if (isCurrentStep) 2.5.dp.toPx() else 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )
                        } else {
                            val path = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                for (i in 1 until pts.size) {
                                    lineTo(pts[i].x, pts[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = guideColor,
                                style = Stroke(
                                    width = if (isCurrentStep) 2.5.dp.toPx() else 1.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )

                            // Arrowhead at end of stroke
                            val prev = pts[pts.size - 2]
                            val end = pts.last()
                            if (hypot((end.x - prev.x).toDouble(), (end.y - prev.y).toDouble()) > 6.0) {
                                val angle = atan2((end.y - prev.y).toDouble(), (end.x - prev.x).toDouble())
                                val arrowLen = 8.dp.toPx()
                                val leftWing = Offset(
                                    x = end.x - (arrowLen * cos(angle - 0.55)).toFloat(),
                                    y = end.y - (arrowLen * sin(angle - 0.55)).toFloat()
                                )
                                val rightWing = Offset(
                                    x = end.x - (arrowLen * cos(angle + 0.55)).toFloat(),
                                    y = end.y - (arrowLen * sin(angle + 0.55)).toFloat()
                                )
                                drawLine(guideColor, end, leftWing, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                                drawLine(guideColor, end, rightWing, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                            }
                        }

                        // Number badge at start point
                        val startPt = pts.first()
                        val badgeRadius = 9.dp.toPx()
                        drawCircle(
                            color = if (isCurrentStep) PopViolet else Color.White,
                            radius = badgeRadius,
                            center = startPt
                        )
                        drawCircle(
                            color = guideColor,
                            radius = badgeRadius,
                            center = startPt,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        badgePaint.textSize = 10.sp.toPx()
                        badgePaint.color = if (isCurrentStep) AndroidColor.WHITE else AndroidColor.DKGRAY
                        val textY = startPt.y - (badgePaint.ascent() + badgePaint.descent()) / 2f
                        drawContext.canvas.nativeCanvas.drawText("${idx + 1}", startPt.x, textY, badgePaint)
                    }
                }
            }

            // Completed user strokes
            val inkWidth = 10.dp.toPx()
            val inkStyle = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

            fun drawUserStroke(points: List<Offset>) {
                if (points.size == 1) {
                    drawCircle(color = Onyx800, radius = inkWidth / 2f, center = points.first())
                } else if (points.size > 1) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(path = path, color = Onyx800, style = inkStyle)
                }
            }

            strokes.forEach { drawUserStroke(it) }
            if (activeStroke.isNotEmpty()) {
                drawUserStroke(activeStroke)
            }
        }
    }
}
