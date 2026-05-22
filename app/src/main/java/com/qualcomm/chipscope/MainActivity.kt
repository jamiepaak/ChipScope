package com.qualcomm.chipscope

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.qualcomm.chipscope.navigation.ChipDest
import com.qualcomm.chipscope.ui.components.StatusChip
import com.qualcomm.chipscope.ui.screens.*
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.ui.theme.ChipScopeTheme
import com.qualcomm.chipscope.viewmodel.MetricsViewModel
import com.qualcomm.chipscope.viewmodel.MetricsViewModelFactory

/**
 * ChipScope 진입점.
 * 좌측 내비 레일 + 우측 컨텐츠 영역의 가로형 레이아웃.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChipScopeTheme {
                val vm: MetricsViewModel = viewModel(factory = MetricsViewModelFactory())
                val nav = rememberNavController()
                Row(
                    Modifier
                        .fillMaxSize()
                        .background(ChipColors.Background)
                ) {
                    NavRail(nav, vm)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(12.dp)
                    ) {
                        AppNavHost(nav, vm)
                    }
                }
            }
        }
    }
}

/** 좌측 내비게이션 레일 */
@Composable
private fun NavRail(nav: NavHostController, vm: MetricsViewModel) {
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    Column(
        Modifier
            .fillMaxHeight()
            .width(180.dp)
            .background(ChipColors.Surface)
            .border(1.dp, ChipColors.Border)
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        // 헤더: 로고 + 데이터 소스
        Text(
            "ChipScope",
            color = ChipColors.QcBlue,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
        )
        Text(
            "Qualcomm SA6490",
            color = ChipColors.TextDim,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 8.dp, top = 2.dp)
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.padding(start = 8.dp)) {
            val srcColor = if (vm.sourceLabel.startsWith("LIVE"))
                ChipColors.QcGreen else ChipColors.QcAmber
            StatusChip(text = vm.sourceLabel, color = srcColor)
        }
        Spacer(Modifier.height(16.dp))

        // 메뉴 항목
        ChipDest.ALL.forEach { dest ->
            val selected = route == dest.route
            NavItem(dest, selected) {
                if (route != dest.route) {
                    nav.navigate(dest.route) {
                        popUpTo(nav.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(dest: ChipDest, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) ChipColors.SurfaceAlt else Color.Transparent
    val fg = if (selected) ChipColors.QcBlue else ChipColors.TextSecondary
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(dest.icon, null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Text(dest.label, color = fg, fontSize = 12.sp)
    }
}

/** 메인 NavHost: 10 개 화면 라우트 등록 */
@Composable
private fun AppNavHost(nav: NavHostController, vm: MetricsViewModel) {
    NavHost(navController = nav, startDestination = ChipDest.Dashboard.route) {
        composable(ChipDest.Dashboard.route) { DashboardScreen(vm) }
        composable(ChipDest.Cpu.route) { CpuScreen(vm) }
        composable(ChipDest.Gpu.route) { GpuScreen(vm) }
        composable(ChipDest.Memory.route) { MemoryScreen(vm) }
        composable(ChipDest.Thermal.route) { ThermalScreen(vm) }
        composable(ChipDest.Display.route) { DisplayScreen(vm) }
        composable(ChipDest.Connectivity.route) { ConnectivityScreen(vm) }
        composable(ChipDest.Vhal.route) { VhalScreen(vm) }
        composable(ChipDest.Boot.route) { BootScreen(vm) }
        composable(ChipDest.Log.route) { LogScreen(vm) }
    }
}
