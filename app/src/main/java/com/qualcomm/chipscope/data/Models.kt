package com.qualcomm.chipscope.data

/**
 * ChipScope 도메인 모델 모음.
 * 각 화면에서 사용하는 시스템 메트릭 데이터 클래스들.
 */

/** CPU 코어 한 개의 상태 */
data class CpuCoreStats(
    val coreId: Int,
    val curFreqKHz: Long,       // 현재 동작 주파수 (kHz)
    val minFreqKHz: Long,       // 최소 주파수
    val maxFreqKHz: Long,       // 최대 주파수
    val governor: String,       // CPUFreq governor
    val usagePercent: Float     // 사용률 (%)
)

/** CPU 전체 스냅샷 */
data class CpuSnapshot(
    val cores: List<CpuCoreStats>,
    val loadAvg1m: Float,
    val loadAvg5m: Float,
    val loadAvg15m: Float,
    val processCount: Int
)

/** GPU(Adreno) 상태 */
data class GpuSnapshot(
    val model: String,
    val curFreqMHz: Int,
    val maxFreqMHz: Int,
    val utilizationPercent: Float,
    val gpuBusyPercent: Float,
    val powerLevel: Int
)

/** 메모리 정보 (MB 단위) */
data class MemorySnapshot(
    val totalMb: Long,
    val freeMb: Long,
    val availableMb: Long,
    val cachedMb: Long,
    val buffersMb: Long,
    val swapTotalMb: Long,
    val swapFreeMb: Long,
    val zramCompressedMb: Long
)

/** Thermal zone 한 개 (°C) */
data class ThermalZone(
    val type: String,
    val tempCelsius: Float,
    val mode: String = "enabled"
)

/** 디스플레이 상태 */
data class DisplaySnapshot(
    val widthPx: Int,
    val heightPx: Int,
    val refreshRateHz: Float,
    val densityDpi: Int,
    val brightness: Int,
    val backlightMax: Int,
    val state: String   // on/off/doze
)

/** 연결성 (Wi-Fi/BT/Modem) */
data class ConnectivitySnapshot(
    val wifiState: String,
    val wifiSsid: String,
    val wifiRssi: Int,
    val btState: String,
    val btDevicesPaired: Int,
    val modemState: String,
    val signalStrengthDbm: Int
)

/** Android VHAL 속성 (자동차 플랫폼용) */
data class VhalProperty(
    val id: String,
    val name: String,
    val areaId: String,
    val value: String,
    val timestampMs: Long
)

/** Boot 단계 타이밍 */
data class BootStage(
    val stageName: String,
    val durationMs: Long,
    val percentOfTotal: Float
)

/** Logcat 한 줄 */
data class LogEntry(
    val timestamp: String,
    val pid: Int,
    val tid: Int,
    val level: Char,        // V D I W E F
    val tag: String,
    val message: String
)
