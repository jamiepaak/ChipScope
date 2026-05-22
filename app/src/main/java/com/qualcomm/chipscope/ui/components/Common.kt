package com.qualcomm.chipscope.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qualcomm.chipscope.ui.theme.ChipColors

/**
 * ChipScope 공통 카드.
 * 다크 베이스 위에 약간의 보더와 라운드를 더한 패널.
 */
@Composable
fun ChipCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    accent: Color = ChipColors.QcBlue,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ChipColors.Surface)
            .border(1.dp, ChipColors.Border, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        if (title != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 카드 좌측의 액센트 핀
                Box(
                    Modifier
                        .size(4.dp, 14.dp)
                        .background(accent, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    color = ChipColors.TextPrimary,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        content()
    }
}

/**
 * 큰 숫자 + 단위 + 라벨 형태의 메트릭 표시.
 */
@Composable
fun MetricBig(
    label: String,
    value: String,
    unit: String = "",
    accent: Color = ChipColors.QcCyan,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(label, color = ChipColors.TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                color = accent,
                fontSize = 26.sp,
                fontFamily = FontFamily.Monospace
            )
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(
                    unit,
                    color = ChipColors.TextDim,
                    fontSize = 12.sp
                )
            }
        }
    }
}

/**
 * label : value 한 줄 표기 (모노스페이스 정렬 느낌).
 */
@Composable
fun KeyValueRow(
    key: String,
    value: String,
    valueColor: Color = ChipColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(key, color = ChipColors.TextSecondary, fontSize = 12.sp,
            modifier = Modifier.weight(1f))
        Text(
            value,
            color = valueColor,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

/**
 * 작은 칩 형태 라벨 (상태 표시용).
 */
@Composable
fun StatusChip(text: String, color: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp,
            fontFamily = FontFamily.Monospace)
    }
}
