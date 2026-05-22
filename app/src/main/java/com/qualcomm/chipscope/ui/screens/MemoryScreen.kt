package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.components.ChipCard
import com.qualcomm.chipscope.ui.components.KeyValueRow
import com.qualcomm.chipscope.ui.components.LineChart
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * 메모리 화면: /proc/meminfo 기반 RAM/Swap/Zram 표시.
 * 좌측에 적층 도넛(스택드 바)으로 used/cached/free 비율 시각화.
 */
@Composable
fun MemoryScreen(vm: MetricsViewModel) {
    val mem by vm.memory.collectAsState()
    val history by vm.memoryHistory.collectAsState()

    val total = mem?.totalMb?.toFloat() ?: 0f
    val avail = mem?.availableMb?.toFloat() ?: 0f
    val used = (total - avail).coerceAtLeast(0f)
    val cached = mem?.cachedMb?.toFloat() ?: 0f
    val free = (total - used - cached).coerceAtLeast(0f)

    Column(Modifier.fillMaxSize()) {
        Text("Memory — LPDDR5",
            color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("Used", Modifier.weight(1f), ChipColors.QcRed) {
                MetricBig("RAM", "%.0f".format(used), "MB", accent = ChipColors.QcRed)
            }
            ChipCard("Available", Modifier.weight(1f), ChipColors.QcGreen) {
                MetricBig("Free+Cache", "%.0f".format(avail), "MB",
                    accent = ChipColors.QcGreen)
            }
            ChipCard("Cached", Modifier.weight(1f), ChipColors.QcCyan) {
                MetricBig("Cached", "%.0f".format(cached), "MB",
                    accent = ChipColors.QcCyan)
            }
            ChipCard("Total", Modifier.weight(1f), ChipColors.QcBlue) {
                MetricBig("Installed", "%.0f".format(total), "MB",
                    accent = ChipColors.QcBlue)
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            ChipCard("Composition", Modifier.weight(1f)) {
                // 가로 100% 스택드 바
                Canvas(modifier = Modifier.fillMaxWidth().height(36.dp)) {
                    if (total <= 0f) return@Canvas
                    val w = size.width
                    val xUsed = w * (used / total)
                    val xCached = w * (cached / total)
                    val xFree = w * (free / total)
                    drawRect(ChipColors.QcRed,
                        topLeft = Offset(0f, 0f), size = Size(xUsed, size.height))
                    drawRect(ChipColors.QcCyan,
                        topLeft = Offset(xUsed, 0f), size = Size(xCached, size.height))
                    drawRect(ChipColors.QcGreen,
                        topLeft = Offset(xUsed + xCached, 0f),
                        size = Size(xFree, size.height))
                }
                Spacer(Modifier.height(12.dp))
                KeyValueRow("Total",      "%.0f MB".format(total))
                KeyValueRow("Used",       "%.0f MB".format(used))
                KeyValueRow("Cached",     "%.0f MB".format(cached))
                KeyValueRow("Buffers",    "${mem?.buffersMb ?: 0} MB")
                KeyValueRow("Available",  "${mem?.availableMb ?: 0} MB")
                KeyValueRow("Swap Total", "${mem?.swapTotalMb ?: 0} MB")
                KeyValueRow("Swap Free",  "${mem?.swapFreeMb ?: 0} MB")
                KeyValueRow("Zram (Zswap)", "${mem?.zramCompressedMb ?: 0} MB")
            }

            ChipCard("Used (60s)", Modifier.weight(1f)) {
                LineChart(history, maxValue = total.coerceAtLeast(1f),
                    color = ChipColors.QcRed,
                    modifier = Modifier.fillMaxWidth(), height = 220.dp)
            }
        }
    }
}
