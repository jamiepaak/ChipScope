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
import com.qualcomm.chipscope.ui.components.MetricBig
import com.qualcomm.chipscope.ui.components.StatusChip
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * Connectivity 화면: Wi-Fi/Bluetooth/Modem 상태.
 * 실기기에서는 별도 시스템 서비스(ConnectivityManager, BluetoothManager 등)로 채워야 함.
 * 여기서는 mock 기반 표시.
 */
@Composable
fun ConnectivityScreen(vm: MetricsViewModel) {
    val c by vm.connectivity.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("Connectivity", color = ChipColors.TextPrimary, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            ChipCard("Wi-Fi", Modifier.weight(1f), ChipColors.QcCyan) {
                StatusChip(c?.wifiState ?: "UNKNOWN",
                    if (c?.wifiState == "CONNECTED") ChipColors.QcGreen else ChipColors.QcAmber)
                Spacer(Modifier.height(8.dp))
                MetricBig("RSSI", "${c?.wifiRssi ?: 0}", "dBm",
                    accent = ChipColors.QcCyan)
                Spacer(Modifier.height(8.dp))
                KeyValueRow("SSID", c?.wifiSsid ?: "-")
                KeyValueRow("Standard", "802.11ax (Wi-Fi 6E)")
                KeyValueRow("Band", "5GHz / 6GHz")
                KeyValueRow("Chipset", "WCN6855")
            }
            ChipCard("Bluetooth", Modifier.weight(1f), ChipColors.QcBlue) {
                StatusChip(c?.btState ?: "UNKNOWN",
                    if (c?.btState == "ON") ChipColors.QcGreen else ChipColors.TextDim)
                Spacer(Modifier.height(8.dp))
                MetricBig("Paired", "${c?.btDevicesPaired ?: 0}", "devices",
                    accent = ChipColors.QcBlue)
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Version", "5.2")
                KeyValueRow("LE Audio", "supported")
                KeyValueRow("aptX HD", "supported")
                KeyValueRow("Codec", "LC3, AAC, SBC")
            }
            ChipCard("Modem / Cellular", Modifier.weight(1f), ChipColors.QcViolet) {
                StatusChip(c?.modemState ?: "UNKNOWN",
                    if (c?.modemState == "LTE") ChipColors.QcGreen
                    else if (c?.modemState == "5G") ChipColors.QcViolet
                    else ChipColors.QcAmber)
                Spacer(Modifier.height(8.dp))
                MetricBig("Signal", "${c?.signalStrengthDbm ?: 0}", "dBm",
                    accent = ChipColors.QcViolet)
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Modem", "Snapdragon X62 (5G)")
                KeyValueRow("Carrier Agg", "8CA DL / 2CA UL")
                KeyValueRow("DSDA", "Dual Active")
                KeyValueRow("eCall", "EN 16454 / 3GPP")
            }
        }
    }
}
