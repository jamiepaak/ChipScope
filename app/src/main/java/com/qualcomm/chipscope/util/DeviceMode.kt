package com.qualcomm.chipscope.util

import android.os.Build

/**
 * 에뮬레이터/실기기 구분 유틸.
 * SA6490 실기기에서는 /sys, /proc 직접 읽기 모드로,
 * 에뮬레이터에서는 mock 데이터 모드로 전환된다.
 */
object DeviceMode {

    /** 현재 빌드가 에뮬레이터(또는 SA6490이 아닌 일반 기기)에서 실행 중인지 판단 */
    val isEmulator: Boolean by lazy {
        // 일반적인 에뮬레이터 핑거프린트 검사
        (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk" == Build.PRODUCT
                || Build.HARDWARE.contains("ranchu")
                || Build.HARDWARE.contains("goldfish"))
    }

    /** SA6490 보드 식별 (실제 디바이스에서 Hardware 문자열 매칭) */
    val isSA6490: Boolean by lazy {
        Build.HARDWARE.contains("sa6490", ignoreCase = true)
                || Build.BOARD.contains("sa6490", ignoreCase = true)
                || Build.DEVICE.contains("sa6490", ignoreCase = true)
    }

    /** 실제 sysfs를 읽을지, mock을 사용할지 결정 */
    val useMockData: Boolean get() = isEmulator || !isSA6490
}
