package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.qualcomm.chipscope.ui.components.StatusChip
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * Thermal 화면: /sys/class/thermal/thermal_zone* 의 모든 zone 표시.
 * 좌측: 라이브 표, 우측: 선택 가능한 zone 별 차트 (여기서는 SoC zone 기본).
 */
@Composable
fun ThermalScreen(vm: MetricsViewModel) {
    val zones by vm.thermal.collectAsState()
    val history by vm.thermalHistory.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("Thermal Zones", color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("All Zones (live)", Modifier.weight(1f)) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(zones) { z ->
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            KeyValueRow(
                                key = z.type,
                                value = "%.1f °C".format(z.tempCelsius),
                                valueColor = ChipColors.thermalColor(z.tempCelsius),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            StatusChip(z.mode.uppercase(),
                                if (z.mode == "enabled") ChipColors.QcGreen else ChipColors.TextDim)
                        }
                    }
                }
            }

            // 우측: zone 4개 trend
            Column(Modifier.weight(1.4f)) {
                val keys = history.keys.toList().take(4)
                keys.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { zoneName ->
                            val series = history[zoneName].orEmpty()
                            val last = series.lastOrNull() ?: 0f
                            ChipCard(zoneName, Modifier.weight(1f),
                                accent = ChipColors.thermalColor(last)) {
                                Text(
                                    "%.1f °C".format(last),
                                    color = ChipColors.thermalColor(last),
                                    fontSize = 20.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                LineChart(series, maxValue = 100f,
                                    color = ChipColors.thermalColor(last),
                                    height = 70.dp)
                            }
                        }
                        // 칸 채우기
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
