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
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * 디스플레이 화면: 해상도/주사율/백라이트/패널 상태.
 * SA6490 자동차 플랫폼은 멀티 디스플레이를 지원하지만 여기서는 메인 패널만 표시.
 */
@Composable
fun DisplayScreen(vm: MetricsViewModel) {
    val d by vm.display.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("Display", color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("Resolution", Modifier.weight(1f), ChipColors.QcBlue) {
                MetricBig("Pixels", "${d?.widthPx ?: 0}×${d?.heightPx ?: 0}", "")
            }
            ChipCard("Refresh", Modifier.weight(1f), ChipColors.QcCyan) {
                MetricBig("Live", "%.0f".format(d?.refreshRateHz ?: 0f), "Hz",
                    accent = ChipColors.QcCyan)
            }
            ChipCard("Density", Modifier.weight(1f), ChipColors.QcViolet) {
                MetricBig("DPI", "${d?.densityDpi ?: 0}", "",
                    accent = ChipColors.QcViolet)
            }
            ChipCard("State", Modifier.weight(1f), ChipColors.QcGreen) {
                MetricBig("Power", d?.state?.uppercase() ?: "-", "",
                    accent = ChipColors.QcGreen)
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipCard("Brightness", Modifier.weight(1f), ChipColors.QcAmber) {
                val cur = d?.brightness ?: 0
                val max = d?.backlightMax ?: 255
                Text("$cur / $max", color = ChipColors.QcAmber, fontSize = 22.sp)
                Spacer(Modifier.height(12.dp))
                // 백라이트 트랙
                Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                    drawRect(ChipColors.SurfaceAlt,
                        size = Size(size.width, size.height))
                    val w = size.width * (cur.toFloat() / max.coerceAtLeast(1))
                    drawRect(ChipColors.QcAmber,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, size.height))
                }
                Spacer(Modifier.height(12.dp))
                KeyValueRow("Sysfs", "/sys/class/backlight/panel0-backlight")
                KeyValueRow("Min", "0")
                KeyValueRow("Max", "$max")
            }
            ChipCard("Panel Info", Modifier.weight(1f)) {
                KeyValueRow("Driver", "msm_drm")
                KeyValueRow("Connector", "DSI-1")
                KeyValueRow("Color depth", "30 bpp (10-bit)")
                KeyValueRow("HDR", "HDR10 / HLG")
                KeyValueRow("VRR", "30-120 Hz")
                KeyValueRow("Touch driver", "goodix_ts (Cluster), syna_tcm (CID)")
                KeyValueRow("Orientation", "landscape (fixed)")
            }
        }
    }
}
