package com.qualcomm.chipscope.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * ChipScope 의 10개 화면 정의.
 * 좌측 레일에 표시되는 순서와 아이콘이 여기에 함께 들어있다.
 */
enum class ChipDest(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Dashboard("dashboard", "Dashboard", Icons.Filled.Dashboard),
    Cpu("cpu", "CPU", Icons.Filled.Memory),
    Gpu("gpu", "GPU", Icons.Filled.Bolt),
    Memory("memory", "Memory", Icons.Filled.Storage),
    Thermal("thermal", "Thermal", Icons.Filled.Thermostat),
    Display("display", "Display", Icons.Filled.Monitor),
    Connectivity("connectivity", "Connectivity", Icons.Filled.Wifi),
    Vhal("vhal", "VHAL", Icons.Filled.DirectionsCar),
    Boot("boot", "Boot", Icons.Filled.RocketLaunch),
    Log("log", "Log", Icons.Filled.Article);

    companion object {
        val ALL = values().toList()
    }
}
