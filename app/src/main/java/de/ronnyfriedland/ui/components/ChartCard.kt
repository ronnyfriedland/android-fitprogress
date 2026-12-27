package de.ronnyfriedland.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.ui.theme.Muted
import de.ronnyfriedland.ui.theme.Surface
import de.ronnyfriedland.ui.theme.Surface2
import de.ronnyfriedland.ui.theme.TextMain
import de.ronnyfriedland.ui.util.formatDateTime
import de.ronnyfriedland.ui.util.localized
import de.ronnyfriedland.ui.util.parseDate

private val ChartGreenLight = Color(0xFF8BC6A0)
private val ChartGreenDark = Color(0xFF1E5C3B)
private const val CHART_HEIGHT_FRACTION = 0.72f

private data class DailyChartPoint(
    val label: String,
    val volume: Double,
    val intensity: Double,
)

private data class BarRect(
    val centerX: Float,
    val topY: Float,
    val left: Float,
    val right: Float,
)

private data class BarChartGeometry(
    val bars: List<BarRect>,
    val padX: Float,
    val slotWidth: Float,
    val baselineY: Float,
)

private fun computeBarRects(
    chartPoints: List<DailyChartPoint>,
    width: Float,
    height: Float,
    padX: Float,
    maxBarWidthPx: Float,
): BarChartGeometry {
    val pointCount = chartPoints.size
    if (pointCount == 0) return BarChartGeometry(emptyList(), padX, 0f, height)
    val maxVolume = chartPoints.maxOf { it.volume }.toFloat().coerceAtLeast(1f)
    val usableWidth = (width - (2f * padX)).coerceAtLeast(1f)
    val usableHeight = height * CHART_HEIGHT_FRACTION
    val baselineY = height
    val slotWidth = usableWidth / pointCount
    val barWidth = (slotWidth * 0.6f).coerceAtMost(maxBarWidthPx)

    val bars = chartPoints.mapIndexed { i, point ->
        val slotLeft = padX + slotWidth * i
        val centerX = slotLeft + slotWidth / 2f
        val barHeight = usableHeight * (point.volume.toFloat() / maxVolume)
        val topY = baselineY - barHeight
        BarRect(
            centerX = centerX,
            topY = topY,
            left = centerX - barWidth / 2f,
            right = centerX + barWidth / 2f,
        )
    }
    return BarChartGeometry(bars, padX, slotWidth, baselineY)
}

private fun findHoveredBarIndex(
    position: Offset,
    geometry: BarChartGeometry,
    hitRadiusPx: Float,
): Int? {
    val bars = geometry.bars
    if (bars.isEmpty() || geometry.slotWidth <= 0f) return null
    val slotIndex = ((position.x - geometry.padX) / geometry.slotWidth).toInt()
    if (slotIndex !in bars.indices) return null
    val bar = bars[slotIndex]
    val withinY = position.y >= bar.topY - hitRadiusPx &&
        position.y <= geometry.baselineY + hitRadiusPx
    return if (withinY) slotIndex else null
}

/**
 * Area chart visualizing training volume (weight × reps × rounds) for recent entries.
 * Higher weights are rendered in progressively darker green shades.
 * Hovering or tapping a data point shows a tooltip with the corresponding date and time.
 */
@Composable
fun ChartCard(entries: List<Entry>) {
    val context = LocalContext.current
    val sortedEntries = entries.sortedWith(compareBy<Entry> { parseDate(it.date) }.thenBy { it.timestamp })
    val useWeight = sortedEntries.any { it.weight != null }
    val chartPoints = sortedEntries
        .takeLast(10)
        .map { entry ->
            val weight = entry.weight ?: 0.0
            val reps = entry.reps.toDouble()
            val rounds = entry.rounds.toDouble()
            val volume = if (useWeight) weight * reps * rounds else reps * rounds
            val intensity = if (useWeight) weight * reps / rounds else reps / rounds
            DailyChartPoint(
                label = formatDateTime(entry.date, entry.timestamp),
                volume = volume,
                intensity = intensity,
            )
        }

    var hoveredIndex by remember(chartPoints) { mutableStateOf<Int?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val padX = with(density) { 6.dp.toPx() }
    val maxBarWidthPx = with(density) { 48.dp.toPx() }
    val hitRadiusPx = with(density) { 28.dp.toPx() }

    Card(
        Modifier.fillMaxWidth().padding(top = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(localized(context, "chart_title"), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(chartPoints) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val geometry = computeBarRects(
                                    chartPoints = chartPoints,
                                    width = size.width.toFloat(),
                                    height = size.height.toFloat(),
                                    padX = padX,
                                    maxBarWidthPx = maxBarWidthPx,
                                )
                                val change = event.changes.firstOrNull()
                                when (event.type) {
                                    PointerEventType.Enter,
                                    PointerEventType.Move -> {
                                        if (change != null) {
                                            val matched = findHoveredBarIndex(change.position, geometry, hitRadiusPx)
                                            if (matched != null || !change.pressed) {
                                                hoveredIndex = matched
                                            }
                                        }
                                    }
                                    PointerEventType.Press -> {
                                        if (change != null) {
                                            hoveredIndex = findHoveredBarIndex(change.position, geometry, hitRadiusPx)
                                        }
                                    }
                                    PointerEventType.Exit -> {
                                        hoveredIndex = null
                                    }
                                }
                            }
                        }
                    },
            ) {
                val pointCount = chartPoints.size
                if (pointCount == 0) return@Canvas

                val minIntensity = chartPoints.minOf { it.intensity }
                val maxIntensity = chartPoints.maxOf { it.intensity }
                val intensityRange = maxIntensity - minIntensity

                val pointColors = chartPoints.map { point ->
                    val fraction = if (intensityRange > 0.0) {
                        ((point.intensity - minIntensity) / intensityRange).toFloat().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    lerp(ChartGreenLight, ChartGreenDark, fraction)
                }

                val geometry = computeBarRects(
                    chartPoints = chartPoints,
                    width = size.width,
                    height = size.height,
                    padX = padX,
                    maxBarWidthPx = maxBarWidthPx,
                )
                val bars = geometry.bars
                val points = bars.map { Offset(it.centerX, it.topY) }
                val cornerRadius = 6.dp.toPx()
                val baselineY = geometry.baselineY
                val usableHeight = size.height * CHART_HEIGHT_FRACTION
                val gridColor = Color.White.copy(alpha = 0.14f)
                val dashEffect = PathEffect.dashPathEffect(
                    floatArrayOf(4.dp.toPx(), 6.dp.toPx()),
                    phase = 0f,
                )
                listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                    val gridY = baselineY - usableHeight * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, gridY),
                        end = Offset(size.width - padX, gridY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect,
                    )
                }

                bars.forEachIndexed { i, bar ->
                    val color = pointColors[i]
                    val barHeight = (baselineY - bar.topY).coerceAtLeast(1f)
                    val radius = cornerRadius.coerceAtMost(barHeight / 2f).coerceAtMost((bar.right - bar.left) / 2f)
                    val path = Path().apply {
                        moveTo(bar.left, baselineY)
                        lineTo(bar.left, bar.topY + radius)
                        quadraticBezierTo(bar.left, bar.topY, bar.left + radius, bar.topY)
                        lineTo(bar.right - radius, bar.topY)
                        quadraticBezierTo(bar.right, bar.topY, bar.right, bar.topY + radius)
                        lineTo(bar.right, baselineY)
                        close()
                    }
                    drawPath(path, color = color.copy(alpha = 0.85f))
                    drawPath(
                        path,
                        color = Color.White.copy(alpha = 0.45f),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }

                val hoveredBarIndex = hoveredIndex?.takeIf { it in points.indices }
                if (hoveredBarIndex != null) {
                    val activePoint = points[hoveredBarIndex]
                    drawLine(
                        color = pointColors[hoveredBarIndex].copy(alpha = 0.5f),
                        start = activePoint,
                        end = Offset(activePoint.x, baselineY),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                if (hoveredBarIndex != null) {
                    val bar = bars[hoveredBarIndex]
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(bar.left, bar.topY),
                        size = Size(bar.right - bar.left, baselineY - bar.topY),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    )
                }

                if (hoveredBarIndex != null) {
                    val activePoint = points[hoveredBarIndex]
                    val activeColor = pointColors[hoveredBarIndex]
                    val textLayout = textMeasurer.measure(
                        text = chartPoints[hoveredBarIndex].label,
                        style = TextStyle(
                            color = TextMain,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    val hPad = 8.dp.toPx()
                    val vPad = 4.dp.toPx()
                    val boxW = textLayout.size.width + (2f * hPad)
                    val boxH = textLayout.size.height + (2f * vPad)
                    val boxX = (activePoint.x - (boxW / 2f)).coerceIn(0f, (size.width - boxW).coerceAtLeast(0f))
                    val gapAbove = 10.dp.toPx()
                    val boxYAbove = activePoint.y - boxH - gapAbove
                    val boxY = if (boxYAbove >= 0f) {
                        boxYAbove
                    } else {
                        (activePoint.y + gapAbove).coerceAtMost((size.height - boxH).coerceAtLeast(0f))
                    }

                    drawRoundRect(
                        color = Surface2,
                        topLeft = Offset(boxX, boxY),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    )
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset(boxX, boxY),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(boxX + hPad, boxY + vPad),
                    )
                }
            }
        }
    }
}
