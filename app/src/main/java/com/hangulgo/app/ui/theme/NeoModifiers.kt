package com.hangulgo.app.ui.theme

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class NeoShadowSize(val offsetDp: Dp) {
    SMALL(1.dp),
    REGULAR(3.dp),
    LARGE(6.dp)
}

/**
 * Calm Minimal elevated card with hairline border and soft ambient shadow.
 */
fun Modifier.neoStickerCard(
    fill: Color = Paper50,
    borderColor: Color = Slate200,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.dp,
    shadow: NeoShadowSize = NeoShadowSize.REGULAR
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = shadow.offsetDp,
            shape = shape,
            ambientColor = Onyx800.copy(alpha = 0.08f),
            spotColor = Onyx800.copy(alpha = 0.08f)
        )
        .background(color = fill, shape = shape)
        .border(
            width = borderWidth,
            color = borderColor,
            shape = shape
        )
}

/**
 * Calm Minimal pill surface with optional subtle elevation and hairline border.
 */
fun Modifier.neoStickerPill(
    fill: Color,
    borderColor: Color = Slate200,
    borderWidth: Dp = 1.dp,
    shadow: NeoShadowSize? = null
): Modifier {
    val base = if (shadow != null) {
        this.shadow(
            elevation = shadow.offsetDp,
            shape = CircleShape,
            ambientColor = Onyx800.copy(alpha = 0.08f),
            spotColor = Onyx800.copy(alpha = 0.08f)
        )
    } else {
        this
    }
    return base
        .background(color = fill, shape = CircleShape)
        .border(
            width = borderWidth,
            color = borderColor,
            shape = CircleShape
        )
}

/**
 * Renders romanization text that automatically blurs/obscures when No-Romanization
 * ("Buta Latin") mode is active, and supports tap or long-press to peek.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PeekableRomanizationText(
    text: String,
    noRomanizationActive: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp
    ),
    color: Color = Slate500,
    showUnderlineWhenActive: Boolean = true
) {
    var isPeeked by remember { mutableStateOf(false) }
    val blurred = noRomanizationActive && !isPeeked
    val supportsNativeBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (noRomanizationActive) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { isPeeked = !isPeeked },
            onLongClick = { isPeeked = true }
        )
    } else {
        Modifier
    }

    val blurModifier = when {
        blurred && supportsNativeBlur -> Modifier.blur(5.dp).alpha(0.35f)
        blurred -> Modifier
            .background(Paper200, RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
            .alpha(0.15f)
        else -> Modifier
    }

    Box(modifier = modifier.then(clickModifier)) {
        Text(
            text = text,
            color = color,
            style = style.copy(
                textDecoration = if (noRomanizationActive && showUnderlineWhenActive) {
                    TextDecoration.Underline
                } else {
                    TextDecoration.None
                }
            ),
            modifier = blurModifier
        )
    }
}
