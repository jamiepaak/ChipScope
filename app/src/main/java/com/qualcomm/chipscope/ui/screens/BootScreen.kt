package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.components.ChipCard
import com.qualcomm.chipscope.ui.components.KeyValueRow
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * Boot 화면: 부팅 단계별 시간 (XBL → ABL → Kernel → Init → SystemServer → BootCompleted).
 * 실제 디바이스에서는 logcat boot stats, /proc/bootprof 등에서 수집해야 함.
 */
@Composable
fun BootScreen(vm: MetricsViewModel) {
    val stages by vm.boot.collectAsState()
    val total = stages.sumOf { it.durationMs }.toFloat()

    Column(Modifier.fillMaxSize()) {
        Text("Boot Timeline", color = ChipColors.TextPrimary, fontSize = 18.sp)
        Text("XBL → ABL → Kernel → Android",
            color = ChipColors.TextDim, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("Total Boot", Modifier.weight(1f), ChipColors.QcBlue) {
                MetricBig("Cold boot", "%.2f".format(total / 1000f), "s")
            }
            ChipCard("Bootloader", Modifier.weight(1f), ChipColors.QcCyan) {
                val bl = stages.filter { it.stageName in listOf("XBL", "ABL") }
                    .sumOf { it.durationMs }
                MetricBig("XBL+ABL", "$bl", "ms", accent = ChipColors.QcCyan)
            }
            ChipCard("Kernel", Modifier.weight(1f), ChipColors.QcViolet) {
                val k = stages.firstOrNull { it.stageName == "Kernel init" }?.durationMs ?: 0L
                MetricBig("Init", "$k", "ms", accent = ChipColors.QcViolet)
            }
            ChipCard("Android", Modifier.weight(1f), ChipColors.QcAmber) {
                val a = stages.filter { it.stageName.startsWith("Init")
                        || it.stageName == "Zygote start"
                        || it.stageName == "SystemServer"
                        || it.stageName == "PackageManager"
                        || it.stageName == "BootAnimation"
                        || it.stageName == "BootCompleted" }
                    .sumOf { it.durationMs }
                MetricBig("Userspace", "$a", "ms", accent = ChipColors.QcAmber)
            }
        }
        Spacer(Modifier.height(8.dp))

        ChipCard("Stages", Modifier.fillMaxWidth().weight(1f)) {
            // 단계별 가로 막대 그래프
            stages.forEachIndexed { idx, stage ->
                val color = ChipColors.ChartSeries[idx % ChipColors.ChartSeries.size]
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        stage.stageName,
                        color = ChipColors.TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.width(140.dp)
                    )
                    Canvas(modifier = Modifier.weight(1f).height(18.dp)) {
                        drawRect(ChipColors.SurfaceAlt, size = size)
                        val w = size.width * (stage.durationMs.toFloat() /
                                total.coerceAtLeast(1f))
                        drawRect(color = color,
                            topLeft = Offset(0f, 0f),
                            size = Size(w, size.height))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("${stage.durationMs} ms",
                        color = ChipColors.TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(80.dp))
                    Text("%.1f%%".format(stage.percentOfTotal),
                        color = ChipColors.TextDim,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(60.dp))
                }
            }
        }
    }
}
