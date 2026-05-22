package com.qualcomm.chipscope.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.components.ChipCard
import com.qualcomm.chipscope.ui.theme.ChipColors
import com.qualcomm.chipscope.viewmodel.MetricsViewModel

/**
 * Log 화면: logcat 라이브 스트림.
 * 좌측: 필터(V/D/I/W/E), 우측: 자동스크롤 콘솔.
 */
@Composable
fun LogScreen(vm: MetricsViewModel) {
    val logs by vm.logs.collectAsState()
    // 레벨별 토글 상태
    val enabled = remember { mutableStateMapOf('V' to false, 'D' to true,
        'I' to true, 'W' to true, 'E' to true) }
    val filtered = logs.filter { enabled[it.level] == true }

    val listState = rememberLazyListState()
    LaunchedEffect(filtered.size) {
        if (filtered.isNotEmpty()) listState.animateScrollToItem(filtered.size - 1)
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Logcat", color = ChipColors.TextPrimary, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            // 레벨 토글
            listOf('V' to ChipColors.TextDim,
                'D' to ChipColors.QcCyan,
                'I' to ChipColors.QcGreen,
                'W' to ChipColors.QcAmber,
                'E' to ChipColors.QcRed).forEach { (lv, col) ->
                LevelChip(lv, col, enabled[lv] == true) { enabled[lv] = !(enabled[lv] ?: false) }
                Spacer(Modifier.width(4.dp))
            }
        }
        Spacer(Modifier.height(8.dp))

        ChipCard("Stream", Modifier.fillMaxWidth().weight(1f)) {
            LazyColumn(state = listState,
                modifier = Modifier.fillMaxSize()
                    .background(ChipColors.Background)
                    .padding(4.dp)) {
                items(filtered) { e ->
                    val lc = levelColor(e.level)
                    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                        Text(e.timestamp,
                            color = ChipColors.TextDim, fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(140.dp))
                        Text("${e.pid}-${e.tid}",
                            color = ChipColors.TextSecondary, fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(90.dp))
                        Text(e.level.toString(), color = lc, fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(16.dp))
                        Text(e.tag,
                            color = ChipColors.QcViolet, fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(140.dp))
                        Text(e.message,
                            color = ChipColors.TextPrimary, fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelChip(level: Char, color: Color, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (on) color.copy(alpha = 0.2f) else ChipColors.SurfaceAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(level.toString(),
            color = if (on) color else ChipColors.TextDim,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace)
    }
}

private fun levelColor(level: Char): Color = when (level) {
    'E', 'F' -> ChipColors.QcRed
    'W' -> ChipColors.QcAmber
    'I' -> ChipColors.QcGreen
    'D' -> ChipColors.QcCyan
    else -> ChipColors.TextDim
}
