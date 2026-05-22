package com.qualcomm.chipscope.data

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 에뮬레이터에서 사용할 모의 데이터 생성기.
 * 실제 SA6490 토폴로지를 흉내내도록 구성:
 *  - CPU: Kryo 670 8코어 (gold 4 + silver 4)
 *  - GPU: Adreno 643
 *  - 메모리: 8GB LPDDR5
 *  - Thermal: SoC/모뎀/카메라/디스플레이/배터리
 */
object MockDataProvider {

    private val startNanos = System.nanoTime()
    private fun t(): Double = (System.nanoTime() - startNanos) / 1_000_000_000.0
    private fun wobble(amp: Float, period: Float, phase: Float = 0f): Float =
        (amp * sin(2.0 * PI * t() / period + phase)).toFloat()

    // ---------------- CPU ----------------

    fun cpuSnapshot(): CpuSnapshot {
        val cores = (0 until 8).map { i ->
            // 0~3: silver (1.7GHz), 4~7: gold (2.4GHz)
            val isGold = i >= 4
            val maxKHz = if (isGold) 2_400_000L else 1_804_000L
            val minKHz = if (isGold) 825_600L else 300_000L
            val curKHz = (minKHz + (Random.nextDouble() * (maxKHz - minKHz)).toLong())
            val baseLoad = if (isGold) 45f else 20f
            val usage = (baseLoad + wobble(15f, 4.0f, i * 0.6f) + Random.nextFloat() * 8f)
                .coerceIn(0f, 100f)
            CpuCoreStats(
                coreId = i,
                curFreqKHz = curKHz,
                minFreqKHz = minKHz,
                maxFreqKHz = maxKHz,
                governor = "schedutil",
                usagePercent = usage
            )
        }
        return CpuSnapshot(
            cores = cores,
            loadAvg1m = 1.2f + wobble(0.4f, 6f),
            loadAvg5m = 1.1f + wobble(0.2f, 12f),
            loadAvg15m = 0.9f + wobble(0.1f, 24f),
            processCount = 412 + Random.nextInt(0, 25)
        )
    }

    // ---------------- GPU ----------------

    fun gpuSnapshot(): GpuSnapshot {
        val util = 50f + wobble(25f, 3.5f) + Random.nextFloat() * 5f
        return GpuSnapshot(
            model = "Adreno 643",
            curFreqMHz = (490 + (util * 1.5f)).toInt().coerceIn(150, 812),
            maxFreqMHz = 812,
            utilizationPercent = util.coerceIn(0f, 100f),
            gpuBusyPercent = (util - 5f).coerceIn(0f, 100f),
            powerLevel = ((util / 100f) * 6f).toInt().coerceIn(0, 6)
        )
    }

    // ---------------- 메모리 ----------------

    fun memorySnapshot(): MemorySnapshot {
        val total = 8L * 1024 // 8GB
        val used = (2800 + (wobble(300f, 8f)).toLong())
        return MemorySnapshot(
            totalMb = total,
            freeMb = total - used - 1200,
            availableMb = total - used,
            cachedMb = 1200,
            buffersMb = 80,
            swapTotalMb = 2048,
            swapFreeMb = 1500,
            zramCompressedMb = 320
        )
    }

    // ---------------- Thermal ----------------

    fun thermalZones(): List<ThermalZone> = listOf(
        ThermalZone("soc-thermal", 48f + wobble(4f, 7f)),
        ThermalZone("cpu0-silver", 45f + wobble(3f, 5f)),
        ThermalZone("cpu4-gold", 52f + wobble(5f, 4f)),
        ThermalZone("gpu-thermal", 51f + wobble(4f, 6f)),
        ThermalZone("modem-thermal", 42f + wobble(3f, 9f)),
        ThermalZone("display-thermal", 38f + wobble(2f, 10f)),
        ThermalZone("battery", 32f + wobble(1f, 20f)),
        ThermalZone("camera-thermal", 36f + wobble(2f, 12f))
    )

    // ---------------- Display ----------------

    fun displaySnapshot(): DisplaySnapshot = DisplaySnapshot(
        widthPx = 2560,
        heightPx = 1440,
        refreshRateHz = 60f,
        densityDpi = 280,
        brightness = 178 + Random.nextInt(-10, 10),
        backlightMax = 255,
        state = "on"
    )

    // ---------------- Connectivity ----------------

    fun connectivitySnapshot(): ConnectivitySnapshot = ConnectivitySnapshot(
        wifiState = "CONNECTED",
        wifiSsid = "QC-Auto-Lab-5G",
        wifiRssi = -52 + Random.nextInt(-5, 5),
        btState = "ON",
        btDevicesPaired = 3,
        modemState = "LTE",
        signalStrengthDbm = -78 + Random.nextInt(-5, 5)
    )

    // ---------------- VHAL ----------------

    fun vhalProperties(): List<VhalProperty> {
        val now = System.currentTimeMillis()
        val speed = (40f + wobble(20f, 8f)).coerceAtLeast(0f)
        return listOf(
            VhalProperty("0x11600207", "PERF_VEHICLE_SPEED", "GLOBAL",
                "%.1f km/h".format(speed), now),
            VhalProperty("0x11600400", "ENGINE_RPM", "GLOBAL",
                "%.0f rpm".format(1200f + speed * 30f), now),
            VhalProperty("0x11400400", "FUEL_LEVEL", "GLOBAL", "62.3 L", now),
            VhalProperty("0x11410A0E", "GEAR_SELECTION", "GLOBAL", "DRIVE", now),
            VhalProperty("0x11400C46", "NIGHT_MODE", "GLOBAL", "false", now),
            VhalProperty("0x15400500", "HVAC_TEMPERATURE_SET", "ROW_1_LEFT", "22.0", now),
            VhalProperty("0x11400605", "PARKING_BRAKE_ON", "GLOBAL", "false", now),
            VhalProperty("0x21400C01", "TURN_SIGNAL_STATE", "GLOBAL", "NONE", now),
            VhalProperty("0x11400C42", "HEADLIGHTS_STATE", "GLOBAL", "AUTOMATIC", now),
            VhalProperty("0x11400103", "INFO_VIN", "GLOBAL", "1HGCM82633A123456", now)
        )
    }

    // ---------------- Boot stages ----------------

    fun bootStages(): List<BootStage> {
        val total = 24_580L
        val stages = listOf(
            "XBL" to 1450L,
            "ABL" to 920L,
            "Kernel init" to 3210L,
            "Init 1st stage" to 1840L,
            "Init 2nd stage" to 2600L,
            "Zygote start" to 1480L,
            "SystemServer" to 4920L,
            "PackageManager" to 3650L,
            "BootAnimation" to 1100L,
            "BootCompleted" to 3410L
        )
        return stages.map { (n, d) ->
            BootStage(n, d, (d.toFloat() / total) * 100f)
        }
    }

    // ---------------- Log entries (logcat 시뮬레이션) ----------------

    private val mockTags = listOf(
        "QcomBSP", "GnssHAL", "VehicleHAL", "AudioFlinger", "SurfaceFlinger",
        "ActivityManager", "WifiHAL", "BluetoothHAL", "CameraHAL", "ThermalHAL",
        "DisplayManager", "PackageManager", "InputDispatcher", "kgsl", "msm_drm"
    )
    private val mockMsgs = listOf(
        "Initialized successfully",
        "Property change: speed=%.1f",
        "Frame submitted to compositor",
        "Memory pressure: low",
        "Sensor calibration complete",
        "Service started",
        "Power state changed: ACTIVE",
        "Throttling level 0 → 1",
        "Display refresh = 60Hz",
        "Modem channel ready"
    )

    fun nextLog(): LogEntry {
        val lv = arrayOf('V', 'D', 'I', 'W', 'E').random()
        val tag = mockTags.random()
        val msg = mockMsgs.random().let {
            if (it.contains("%.1f")) it.format(Random.nextDouble(0.0, 120.0)) else it
        }
        val ts = java.text.SimpleDateFormat("MM-dd HH:mm:ss.SSS")
            .format(java.util.Date())
        return LogEntry(ts, 1000 + Random.nextInt(0, 5000),
            1000 + Random.nextInt(0, 5000), lv, tag, msg)
    }
}
