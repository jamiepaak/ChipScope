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
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * VHAL 화면: Android Automotive 차량 추상화 계층 속성.
 * 실기기에서는 CarPropertyManager 로 구독해야 하지만 여기서는 mock 으로 데모.
 */
@Composable
fun VhalScreen(vm: MetricsViewModel) {
    val props by vm.vhal.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("VHAL — Vehicle Hardware Abstraction",
            color = ChipColors.TextPrimary, fontSize = 18.sp)
        Text("Android Automotive Property Service",
            color = ChipColors.TextDim, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            // 좌측: 카드 그리드 (속도/RPM/연료/기어)
            Column(Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val speed = props.firstOrNull { it.name == "PERF_VEHICLE_SPEED" }?.value ?: "-"
                val rpm = props.firstOrNull { it.name == "ENGINE_RPM" }?.value ?: "-"
                val fuel = props.firstOrNull { it.name == "FUEL_LEVEL" }?.value ?: "-"
                val gear = props.firstOrNull { it.name == "GEAR_SELECTION" }?.value ?: "-"

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigGauge("SPEED", speed, ChipColors.QcCyan,
                        Modifier.weight(1f))
                    BigGauge("RPM", rpm, ChipColors.QcAmber,
                        Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigGauge("FUEL", fuel, ChipColors.QcGreen,
                        Modifier.weight(1f))
                    BigGauge("GEAR", gear, ChipColors.QcBlue,
                        Modifier.weight(1f))
                }
            }

            // 우측: 모든 속성 리스트
            ChipCard("All Properties", Modifier.weight(1.4f)) {
                Row(Modifier.fillMaxWidth()) {
                    HeaderCell("ID", 0.25f)
                    HeaderCell("Name", 0.30f)
                    HeaderCell("Area", 0.15f)
                    HeaderCell("Value", 0.30f)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(props) { p ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(ChipColors.SurfaceAlt)
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Cell(p.id, 0.25f, ChipColors.TextDim)
                            Cell(p.name, 0.30f, ChipColors.TextPrimary)
                            Cell(p.areaId, 0.15f, ChipColors.TextSecondary)
                            Cell(p.value, 0.30f, ChipColors.QcCyan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigGauge(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier
) {
    ChipCard(label, modifier, accent) {
        Text(
            value,
            color = accent,
            fontSize = 22.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun RowScope.HeaderCell(text: String, weight: Float) {
    Text(text, color = ChipColors.TextSecondary, fontSize = 10.sp,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.weight(weight).padding(horizontal = 6.dp, vertical = 4.dp))
}

@Composable
private fun RowScope.Cell(
    text: String, weight: Float,
    color: androidx.compose.ui.graphics.Color
) {
    Text(text, color = color, fontSize = 11.sp,
        fontFamily = FontFamily.Monospace, modifier = Modifier.weight(weight))
}
