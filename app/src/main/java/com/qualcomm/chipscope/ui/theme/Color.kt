package com.qualcomm.chipscope.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ChipScope 다크 팔레트.
 * 베이스 #0D1117 (GitHub Dark) + Qualcomm 시그니처 블루/시안 액센트.
 */
object ChipColors {
    val Background = Color(0xFF0D1117)     // 화면 베이스
    val Surface     = Color(0xFF161B22)    // 카드/패널
    val SurfaceAlt  = Color(0xFF1F2530)    // 안쪽 트랙
    val Border      = Color(0xFF30363D)    // 디바이더

    val TextPrimary   = Color(0xFFE6EDF3)
    val TextSecondary = Color(0xFF8B949E)
    val TextDim       = Color(0xFF6E7681)

    // 액센트
    val QcBlue     = Color(0xFF3DA5FF)
    val QcCyan     = Color(0xFF39D0D8)
    val QcViolet   = Color(0xFFA371F7)
    val QcAmber    = Color(0xFFE3B341)
    val QcGreen    = Color(0xFF3FB950)
    val QcRed      = Color(0xFFF85149)
    val QcOrange   = Color(0xFFFF8C42)

    /** 차트용 시리즈 컬러 사이클 */
    val ChartSeries = listOf(QcBlue, QcCyan, QcGreen, QcAmber, QcViolet, QcOrange, QcRed)

    /** 온도 → 색 그라데이션 */
    fun thermalColor(c: Float): Color = when {
        c < 40f -> QcGreen
        c < 55f -> QcCyan
        c < 70f -> QcAmber
        c < 85f -> QcOrange
        else -> QcRed
    }
}
