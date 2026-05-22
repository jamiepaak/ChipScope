package com.qualcomm.chipscope.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qualcomm.chipscope.ui.theme.ChipColors

/**
 * 단일 시계열 라인 차트. Canvas 만 사용.
 *
 * @param data 그릴 값들 (왼→오)
 * @param maxValue 차트의 상단 한계 (없으면 data 최댓값을 사용)
 * @param color 라인 색
 * @param fill 라인 아래 영역 채움 여부
 */
@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp,
    maxValue: Float? = null,
    color: Color = ChipColors.QcCyan,
    fill: Boolean = true,
    grid: Boolean = true
) {
    Box(modifier = modifier.height(height)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawChartBackground(grid)

            if (data.size < 2) return@Canvas
            val maxV = maxValue ?: (data.maxOrNull() ?: 1f).coerceAtLeast(1f)
            val stepX = size.width / (data.size - 1).coerceAtLeast(1)

            val path = Path()
            val fillPath = Path()
            data.forEachIndexed { i, v ->
                val x = i * stepX
                val y = size.height - (v / maxV).coerceIn(0f, 1f) * size.height
                if (i == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            if (fill) {
                fillPath.lineTo(size.width, size.height)
                fillPath.close()
                drawPath(fillPath, color = color.copy(alpha = 0.15f))
            }
            drawPath(path, color = color, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

/**
 * 다중 시계열 라인 차트. (예: CPU 8 코어 사용률)
 */
@Composable
fun MultiLineChart(
    series: List<List<Float>>,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp,
    maxValue: Float = 100f,
    colors: List<Color> = ChipColors.ChartSeries
) {
    Box(modifier = modifier.height(height)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawChartBackground(true)
            series.forEachIndexed { idx, data ->
                if (data.size < 2) return@forEachIndexed
                val col = colors[idx % colors.size]
                val stepX = size.width / (data.size - 1).coerceAtLeast(1)
                val path = Path()
                data.forEachIndexed { i, v ->
                    val x = i * stepX
                    val y = size.height - (v / maxValue).coerceIn(0f, 1f) * size.height
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = col, style = Stroke(width = 1.6.dp.toPx()))
            }
        }
    }
}

/** 가로/세로 가이드라인이 있는 차트 배경 그리기 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawChartBackground(grid: Boolean) {
    drawRect(color = ChipColors.SurfaceAlt, size = size)
    if (!grid) return
    val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f)
    val lineColor = ChipColors.Border.copy(alpha = 0.5f)
    // 가로선 4개
    for (i in 1..3) {
        val y = size.height * i / 4f
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f,
            pathEffect = dash
        )
    }
    // 세로선 4개
    for (i in 1..3) {
        val x = size.width * i / 4f
        drawLine(
            color = lineColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f,
            pathEffect = dash
        )
    }
}

/**
 * 막대 그래프 (Boot 단계 등).
 */
@Composable
fun HorizontalBars(
    items: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    barHeight: Dp = 18.dp,
    color: Color = ChipColors.QcBlue
) {
    val maxV = (items.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(0.0001f)
    Canvas(modifier = modifier) {
        val gap = 8.dp.toPx()
        val bh = barHeight.toPx()
        items.forEachIndexed { i, (_, v) ->
            val y = i * (bh + gap)
            val w = (v / maxV) * size.width
            // 트랙
            drawRect(color = ChipColors.SurfaceAlt,
                topLeft = Offset(0f, y), size = Size(size.width, bh))
            // 바
            drawRect(color = color,
                topLeft = Offset(0f, y), size = Size(w, bh))
        }
    }
}
