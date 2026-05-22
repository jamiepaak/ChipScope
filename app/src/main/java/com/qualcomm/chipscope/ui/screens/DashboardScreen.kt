package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.components.ChipCard
import com.qualcomm.chipscope.ui.components.KeyValueRow
import com.qualcomm.chipscope.ui.components.LineChart
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * 대시보드: 모든 서브시스템의 핵심 KPI 한 눈에 보기.
 * 4x2 그리드 형태로 카드 배치.
 */
@Composable
fun DashboardScreen(vm: MetricsViewModel) {
    val cpu by vm.cpu.collectAsState()
    val gpu by vm.gpu.collectAsState()
    val mem by vm.memory.collectAsState()
    val thermal by vm.thermal.collectAsState()
    val cpuHist by vm.cpuHistory.collectAsState()
    val gpuHist by vm.gpuHistory.collectAsState()
    val memHist by vm.memoryHistory.collectAsState()

    val cpuAvg = cpu?.cores?.map { it.usagePercent }?.average()?.toFloat() ?: 0f
    val memUsedMb = ((mem?.totalMb ?: 0L) - (mem?.availableMb ?: 0L))
    val socTemp = thermal.firstOrNull { it.type.contains("soc", true) }?.tempCelsius ?: 0f

    Column(Modifier.fillMaxSize()) {
        Text("Dashboard", color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        // 상단: 큰 메트릭 4개
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("CPU", Modifier.weight(1f), ChipColors.QcBlue) {
                MetricBig("Avg Usage", "%.1f".format(cpuAvg), "%")
                Spacer(Modifier.height(6.dp))
                LineChart(cpuHist, maxValue = 100f, color = ChipColors.QcBlue, height = 60.dp)
            }
            ChipCard("GPU", Modifier.weight(1f), ChipColors.QcViolet) {
                MetricBig("Adreno", "%.0f".format(gpu?.utilizationPercent ?: 0f), "%",
                    accent = ChipColors.QcViolet)
                Spacer(Modifier.height(6.dp))
                LineChart(gpuHist, maxValue = 100f, color = ChipColors.QcViolet, height = 60.dp)
            }
            ChipCard("MEM", Modifier.weight(1f), ChipColors.QcCyan) {
                MetricBig("Used", "%.0f".format(memUsedMb.toFloat()), "MB",
                    accent = ChipColors.QcCyan)
                Spacer(Modifier.height(6.dp))
                LineChart(memHist, maxValue = (mem?.totalMb?.toFloat() ?: 8192f),
                    color = ChipColors.QcCyan, height = 60.dp)
            }
            ChipCard("SoC Temp", Modifier.weight(1f), ChipColors.thermalColor(socTemp)) {
                MetricBig("Skin", "%.1f".format(socTemp), "°C",
                    accent = ChipColors.thermalColor(socTemp))
                Spacer(Modifier.height(6.dp))
                LineChart(
                    listOf(socTemp - 1, socTemp - 0.5f, socTemp, socTemp + 0.2f, socTemp),
                    maxValue = 100f, color = ChipColors.thermalColor(socTemp), height = 60.dp
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        // 하단: 시스템 요약
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("System Info", Modifier.weight(1f)) {
                KeyValueRow("Chipset", "SA6490 (Snapdragon Cockpit Gen 2)")
                KeyValueRow("CPU Cores", "${cpu?.cores?.size ?: 0}")
                KeyValueRow("Load 1/5/15",
                    "%.2f / %.2f / %.2f".format(
                        cpu?.loadAvg1m ?: 0f, cpu?.loadAvg5m ?: 0f, cpu?.loadAvg15m ?: 0f))
                KeyValueRow("Processes", "${cpu?.processCount ?: 0}")
                KeyValueRow("Source", vm.sourceLabel)
            }
            ChipCard("Thermal Zones", Modifier.weight(1f)) {
                thermal.take(6).forEach { z ->
                    KeyValueRow(
                        z.type,
                        "%.1f °C".format(z.tempCelsius),
                        valueColor = ChipColors.thermalColor(z.tempCelsius)
                    )
                }
            }
            ChipCard("Memory Map", Modifier.weight(1f)) {
                mem?.let {
                    KeyValueRow("Total", "${it.totalMb} MB")
                    KeyValueRow("Available", "${it.availableMb} MB")
                    KeyValueRow("Cached", "${it.cachedMb} MB")
                    KeyValueRow("Buffers", "${it.buffersMb} MB")
                    KeyValueRow("Swap free", "${it.swapFreeMb} / ${it.swapTotalMb} MB")
                    KeyValueRow("Zram", "${it.zramCompressedMb} MB")
                }
            }
        }
    }
}
