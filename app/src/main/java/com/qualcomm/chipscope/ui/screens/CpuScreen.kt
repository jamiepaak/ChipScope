package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.components.ChipCard
import com.qualcomm.chipscope.ui.components.KeyValueRow
import com.qualcomm.chipscope.ui.components.LineChart
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.components.MultiLineChart
import com.qualcomm.chipscope.ui.components.StatusChip
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * CPU 화면: Kryo 8 코어의 주파수/거버너/사용률 표시.
 * - 좌측: 종합 차트 (코어별 사용률 + 평균)
 * - 우측: 코어 카드 그리드
 */
@Composable
fun CpuScreen(vm: MetricsViewModel) {
    val cpu by vm.cpu.collectAsState()
    val history by vm.cpuHistory.collectAsState()
    val perCore by vm.cpuPerCoreHistory.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("CPU — Qualcomm Kryo (8 cores)",
            color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            Column(Modifier.weight(1.2f)) {
                ChipCard("Average Usage") {
                    Row {
                        MetricBig(
                            "Average",
                            "%.1f".format(cpu?.cores?.map { it.usagePercent }?.average()?.toFloat() ?: 0f),
                            "%"
                        )
                        Spacer(Modifier.width(24.dp))
                        MetricBig("Load (1m)", "%.2f".format(cpu?.loadAvg1m ?: 0f), "")
                        Spacer(Modifier.width(24.dp))
                        MetricBig("PIDs", "${cpu?.processCount ?: 0}", "")
                    }
                    Spacer(Modifier.height(8.dp))
                    LineChart(history, maxValue = 100f, height = 100.dp)
                }
                Spacer(Modifier.height(8.dp))
                ChipCard("Per-Core Usage (60s)", Modifier.weight(1f)) {
                    MultiLineChart(series = perCore, maxValue = 100f,
                        modifier = Modifier.fillMaxWidth(), height = 160.dp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        cpu?.cores?.forEachIndexed { i, _ ->
                            val color = ChipColors.ChartSeries[i % ChipColors.ChartSeries.size]
                            StatusChip("CPU$i", color)
                        }
                    }
                }
            }

            // 우측 코어 카드 리스트
            ChipCard("Cores", Modifier.weight(1f)) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cpu?.cores.orEmpty()) { core ->
                        CoreRow(core)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoreRow(core: com.qualcomm.chipscope.data.CpuCoreStats) {
    val isGold = core.coreId >= 4
    val accent = if (isGold) ChipColors.QcAmber else ChipColors.QcCyan
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(ChipColors.SurfaceAlt)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusChip(text = if (isGold) "GOLD" else "SILVER", color = accent)
        Spacer(Modifier.width(8.dp))
        Text("CPU${core.coreId}",
            color = ChipColors.TextPrimary,
            fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text("%.0f %%".format(core.usagePercent),
                color = accent, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            Text("%.0f MHz · %s".format(core.curFreqKHz / 1000f, core.governor),
                color = ChipColors.TextDim, fontSize = 10.sp,
                fontFamily = FontFamily.Monospace)
        }
    }
}
