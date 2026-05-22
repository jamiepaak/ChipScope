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
 * GPU 화면: Adreno 643 의 주파수/사용률/파워레벨 표시.
 */
@Composable
fun GpuScreen(vm: MetricsViewModel) {
    val gpu by vm.gpu.collectAsState()
    val history by vm.gpuHistory.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("GPU — Qualcomm Adreno",
            color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("Utilization", Modifier.weight(1f), ChipColors.QcViolet) {
                MetricBig("Live", "%.0f".format(gpu?.utilizationPercent ?: 0f), "%",
                    accent = ChipColors.QcViolet)
            }
            ChipCard("Frequency", Modifier.weight(1f), ChipColors.QcBlue) {
                MetricBig("Current", "${gpu?.curFreqMHz ?: 0}", "MHz",
                    accent = ChipColors.QcBlue)
                Text("max ${gpu?.maxFreqMHz ?: 0} MHz",
                    color = ChipColors.TextDim, fontSize = 10.sp)
            }
            ChipCard("Busy", Modifier.weight(1f), ChipColors.QcCyan) {
                MetricBig("Live", "%.0f".format(gpu?.gpuBusyPercent ?: 0f), "%",
                    accent = ChipColors.QcCyan)
            }
            ChipCard("Power Level", Modifier.weight(1f), ChipColors.QcAmber) {
                MetricBig("PL", "${gpu?.powerLevel ?: 0}", "/ 6",
                    accent = ChipColors.QcAmber)
            }
        }
        Spacer(Modifier.height(8.dp))
        ChipCard("GPU Utilization History (60s)", Modifier.weight(1f), ChipColors.QcViolet) {
            LineChart(history, maxValue = 100f, color = ChipColors.QcViolet,
                modifier = Modifier.fillMaxWidth(), height = 200.dp)
            Spacer(Modifier.height(8.dp))
            KeyValueRow("Model", gpu?.model ?: "-")
            KeyValueRow("Sysfs node", "/sys/class/kgsl/kgsl-3d0")
            KeyValueRow("Governor", "msm-adreno-tz")
            KeyValueRow("API", "OpenGL ES 3.2 / Vulkan 1.3")
        }
    }
}
