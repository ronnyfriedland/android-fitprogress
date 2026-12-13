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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import de.ronnyfriedland.ui.util.formatDate
import de.ronnyfriedland.ui.util.localized
import de.ronnyfriedland.ui.util.parseDate
import kotlin.math.abs
import kotlin.math.hypot

private val ChartGreenLight = Color(0xFF8BC6A0)
private val ChartGreenDark = Color(0xFF1E5C3B)
private const val CHART_HEIGHT_FRACTION = 0.72f

private data class DailyChartPoint(
    val date: String,
    val volume: Double,
    val maxWeight: Double,
)

private fun computeChartPoints(
    dailyPoints: List<DailyChartPoint>,
    width: Float,
    height: Float,
    padX: Float,
): List<Offset> {
    val n = dailyPoints.size
    if (n == 0) return emptyList()
    val maxV = dailyPoints.maxOf { it.volume }.toFloat().coerceAtLeast(1f)
    val usableWidth = (width - (2f * padX)).coerceAtLeast(1f)
    val usableHeight = height * CHART_HEIGHT_FRACTION
    val baselineY = height

    if (n == 1) {
        val h = usableHeight * (dailyPoints[0].volume.toFloat() / maxV)
        return listOf(Offset(width / 2f, baselineY - h))
    }

    return dailyPoints.mapIndexed { i, point ->
        val x = padX + (usableWidth * (i.toFloat() / (n - 1)))
        val h = usableHeight * (point.volume.toFloat() / maxV)
        Offset(x, baselineY - h)
    }
}

private fun findHoveredPointIndex(
    position: Offset,
    points: List<Offset>,
    hitRadiusPx: Float,
): Int? {
    if (points.isEmpty()) return null
    if (points.size == 1) {
        return if (abs(position.y - points[0].y) <= hitRadiusPx) 0 else null
    }
    var closestIndex = -1
    var closestDist = Float.MAX_VALUE
    points.forEachIndexed { index, point ->
        val dist = hypot(position.x - point.x, position.y - point.y)
        if (dist < closestDist) {
            closestDist = dist
            closestIndex = index
        }
    }
    return if (closestIndex >= 0 && closestDist <= hitRadiusPx) closestIndex else null
}

/**
 * Area chart visualizing daily training volume (weight × reps × rounds) for recent training days.
 * Higher daily weights are rendered in progressively darker green shades.
 * Hovering or tapping a data point shows a tooltip with the corresponding date.
 */
@Composable
fun ChartCard(entries: List<Entry>) {
    val context = LocalContext.current
    val sortedEntries = entries.sortedWith(compareBy<Entry> { parseDate(it.date) }.thenBy { it.timestamp })
    val hasAnyWeight = sortedEntries.any { it.weight != null }
    val dailyPoints = sortedEntries
        .groupBy { it.date }
        .map { (date, dayEntries) ->
            if (hasAnyWeight) {
                DailyChartPoint(
                    date = date,
                    volume = dayEntries.sumOf { (it.weight ?: 0.0) * it.reps * it.rounds },
                    maxWeight = dayEntries.maxOf { it.weight ?: 0.0 },
                )
            } else {
                DailyChartPoint(
                    date = date,
                    volume = dayEntries.sumOf { it.reps.toDouble() * it.rounds },
                    maxWeight = 0.0,
                )
            }
        }
        .takeLast(10)

    var hoveredIndex by remember(dailyPoints) { mutableStateOf<Int?>(null) }
    val textMeasurer = rememberTextMeasurer()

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
                    .pointerInput(dailyPoints) {
                        val padX = 6.dp.toPx()
                        val hitRadiusPx = 28.dp.toPx()
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val points = computeChartPoints(
                                    dailyPoints = dailyPoints,
                                    width = size.width.toFloat(),
                                    height = size.height.toFloat(),
                                    padX = padX,
                                )
                                val change = event.changes.firstOrNull()
                                when (event.type) {
                                    PointerEventType.Enter,
                                    PointerEventType.Move -> {
                                        if (change != null) {
                                            val matched = findHoveredPointIndex(change.position, points, hitRadiusPx)
                                            if (matched != null || !change.pressed) {
                                                hoveredIndex = matched
                                            }
                                        }
                                    }
                                    PointerEventType.Press -> {
                                        if (change != null) {
                                            hoveredIndex = findHoveredPointIndex(change.position, points, hitRadiusPx)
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
                val n = dailyPoints.size
                if (n == 0) return@Canvas

                val minW = dailyPoints.minOf { it.maxWeight }
                val maxW = dailyPoints.maxOf { it.maxWeight }
                val weightRange = maxW - minW

                val dayColors = dailyPoints.map { point ->
                    val fraction = if (weightRange > 0.0) {
                        ((point.maxWeight - minW) / weightRange).toFloat().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    lerp(ChartGreenLight, ChartGreenDark, fraction)
                }

                val padX = 6.dp.toPx()
                val baselineY = size.height
                val points = computeChartPoints(dailyPoints, size.width, size.height, padX)

                if (n == 1) {
                    val y = points[0].y
                    val color = dayColors[0]
                    val areaPath = Path().apply {
                        moveTo(padX, baselineY)
                        lineTo(padX, y)
                        lineTo(size.width - padX, y)
                        lineTo(size.width - padX, baselineY)
                        close()
                    }
                    val linePath = Path().apply {
                        moveTo(padX, y)
                        lineTo(size.width - padX, y)
                    }
                    drawPath(areaPath, color = color.copy(alpha = 0.6f))
                    drawPath(
                        linePath,
                        color = color,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                } else {
                    val areaPath = Path().apply {
                        moveTo(points.first().x, baselineY)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, baselineY)
                        close()
                    }
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    val fillStops = points.mapIndexed { i, p ->
                        (p.x / size.width).coerceIn(0f, 1f) to dayColors[i].copy(alpha = 0.6f)
                    }.toTypedArray()
                    val lineStops = points.mapIndexed { i, p ->
                        (p.x / size.width).coerceIn(0f, 1f) to dayColors[i]
                    }.toTypedArray()

                    drawPath(areaPath, brush = Brush.horizontalGradient(*fillStops))
                    drawPath(
                        linePath,
                        brush = Brush.horizontalGradient(*lineStops),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                val activeIndex = hoveredIndex?.takeIf { it in points.indices }
                if (activeIndex != null) {
                    val activePoint = points[activeIndex]
                    drawLine(
                        color = dayColors[activeIndex].copy(alpha = 0.5f),
                        start = activePoint,
                        end = Offset(activePoint.x, baselineY),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                points.forEachIndexed { i, p ->
                    val isHovered = i == activeIndex
                    val outerRadius = if (isHovered) 7.dp.toPx() else 5.dp.toPx()
                    val innerRadius = if (isHovered) 4.5.dp.toPx() else 3.5.dp.toPx()
                    drawCircle(color = Surface, radius = outerRadius, center = p)
                    drawCircle(color = dayColors[i], radius = innerRadius, center = p)
                }

                if (activeIndex != null) {
                    val activePoint = points[activeIndex]
                    val activeColor = dayColors[activeIndex]
                    val textLayout = textMeasurer.measure(
                        text = formatDate(dailyPoints[activeIndex].date),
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
                    val boxY = (activePoint.y - boxH - 10.dp.toPx()).coerceAtLeast(0f)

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
