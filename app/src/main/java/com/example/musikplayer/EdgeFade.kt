package com.example.musikplayer

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Höhe des weichen Übergangs am oberen Listenrand */
private val TOP_FADE_HEIGHT = 32.dp

/**
 * Abstand zwischen Chips und Liste, der zur Liste gehört: Die Liste beginnt direkt unter den Chips, damit der
 * Übergang dort anfängt. Die Einträge behalten ihren Platz, weil die Liste oben genauso viel Innenabstand
 * bekommt ([withFadeInset]); beim Scrollen verschwindet er mit dem Inhalt.
 */
private val FADE_EXTEND = 8.dp

/** Innenabstand der Liste plus der Abstand, der früher unter den Chips lag */
@Composable
fun PaddingValues.withFadeInset(): PaddingValues {
    val dir = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(dir),
        top = calculateTopPadding() + FADE_EXTEND,
        end = calculateEndPadding(dir),
        bottom = calculateBottomPadding()
    )
}

/**
 * Weicher Übergang am oberen Rand einer Liste: Was nach oben wegscrollt, blendet aus, statt hart abgeschnitten zu werden.
 * Steht die Liste ganz oben, passiert nichts. Je weiter gescrollt, desto stärker der Übergang (Stärke wird nur beim Zeichnen gelesen).
 */
fun Modifier.topEdgeFade(state: LazyListState, height: Dp = TOP_FADE_HEIGHT): Modifier =
    topEdgeFade(height) { fadePx ->
        if (state.firstVisibleItemIndex > 0) 1f else (state.firstVisibleItemScrollOffset / fadePx).coerceIn(0f, 1f)
    }

fun Modifier.topEdgeFade(state: LazyGridState, height: Dp = TOP_FADE_HEIGHT): Modifier =
    topEdgeFade(height) { fadePx ->
        if (state.firstVisibleItemIndex > 0) 1f else (state.firstVisibleItemScrollOffset / fadePx).coerceIn(0f, 1f)
    }

private fun Modifier.topEdgeFade(height: Dp, strength: (fadePx: Float) -> Float): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val h = height.toPx()
        val s = strength(h)
        if (s > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(0f to Color.Black.copy(alpha = 1f - s), 1f to Color.Black),
                    startY = 0f,
                    endY = h
                ),
                topLeft = Offset.Zero,
                size = Size(size.width, h),
                blendMode = BlendMode.DstIn
            )
        }
    }
