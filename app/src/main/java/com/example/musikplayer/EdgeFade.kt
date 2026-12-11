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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Höhe des weichen Übergangs am oberen Listenrand */
private val TOP_FADE_HEIGHT = 32.dp

/**
 * Um so viel reicht die Liste nach oben über ihren Platz hinaus (in den Abstand unter den Chips), damit der Übergang
 * direkt unter den Symbolen beginnt. Damit die Einträge trotzdem an ihrer Stelle bleiben, bekommt die Liste oben
 * genauso viel Innenabstand ([withFadeInset]).
 */
private val FADE_EXTEND = 8.dp

/** Innenabstand der Liste plus die Strecke, um die sie nach oben reicht */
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
    // Die Liste beginnt FADE_EXTEND höher, ihr Platz im Layout bleibt gleich
    .layout { measurable, constraints ->
        val e = FADE_EXTEND.roundToPx()
        val c = constraints.copy(
            minHeight = if (constraints.minHeight > 0) constraints.minHeight + e else 0,
            maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + e else constraints.maxHeight
        )
        val placeable = measurable.measure(c)
        layout(placeable.width, (placeable.height - e).coerceAtLeast(0)) { placeable.place(0, -e) }
    }
    // eigene Ebene, damit der Verlauf den Inhalt ausblendet und nicht den Hintergrund dahinter einfärbt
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
