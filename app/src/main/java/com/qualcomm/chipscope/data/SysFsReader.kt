package com.qualcomm.chipscope.data

import android.util.Log
import java.io.File

/**
 * /sys, /proc 파일시스템을 읽어 시스템 메트릭을 수집한다.
 * SA6490 같은 QC 자동차 플랫폼에서는 root 권한 없이도 일부 노드는 read 가능.
 * 권한이 없거나 노드가 없는 경우 null/기본값을 돌려준다.
 */
object SysFsReader {

    private const val TAG = "SysFsReader"

    // ---------------- CPU ----------------

    /** /sys/devices/system/cpu 아래 cpuN 디렉터리 개수 */
    fun cpuCoreCount(): Int {
        val cpuDir = File("/sys/devices/system/cpu")
        return cpuDir.listFiles { f -> f.name.matches(Regex("cpu[0-9]+")) }?.size ?: 0
    }

    /** 코어 한 개의 정보 수집 */
    fun readCpuCore(coreId: Int): CpuCoreStats? = try {
        val base = "/sys/devices/system/cpu/cpu$coreId/cpufreq"
        val cur = readFileLong("$base/scaling_cur_freq") ?: return null
        val min = readFileLong("$base/scaling_min_freq") ?: 0L
        val max = readFileLong("$base/scaling_max_freq") ?: 0L
        val gov = readFileText("$base/scaling_governor") ?: "unknown"
        CpuCoreStats(
            coreId = coreId,
            curFreqKHz = cur,
            minFreqKHz = min,
            maxFreqKHz = max,
            governor = gov,
            usagePercent = 0f  // /proc/stat 으로 따로 계산
        )
    } catch (t: Throwable) {
        Log.w(TAG, "readCpuCore($coreId) 실패: ${t.message}")
        null
    }

    // ---------------- GPU (Adreno - /sys/class/kgsl/kgsl-3d0) ----------------

    fun readGpu(): GpuSnapshot? = try {
        val base = "/sys/class/kgsl/kgsl-3d0"
        val cur = readFileInt("$base/clock_mhz") ?: readFileInt("$base/gpuclk")?.div(1_000_000)
        val max = readFileInt("$base/max_clock_mhz") ?: 0
        val util = readFileInt("$base/devfreq/load") ?: 0
        val busy = readFileInt("$base/gpu_busy_percentage") ?: 0
        val pl = readFileInt("$base/default_pwrlevel") ?: 0
        GpuSnapshot(
            model = readFileText("$base/gpu_model") ?: "Adreno",
            curFreqMHz = cur ?: 0,
            maxFreqMHz = max,
            utilizationPercent = util.toFloat(),
            gpuBusyPercent = busy.toFloat(),
            powerLevel = pl
        )
    } catch (t: Throwable) {
        Log.w(TAG, "readGpu 실패: ${t.message}")
        null
    }

    // ---------------- 메모리 (/proc/meminfo) ----------------

    fun readMemory(): MemorySnapshot? = try {
        val map = parseKeyValueKb("/proc/meminfo") ?: return null
        fun kb(key: String) = (map[key] ?: 0L) / 1024L
        MemorySnapshot(
            totalMb = kb("MemTotal"),
            freeMb = kb("MemFree"),
            availableMb = kb("MemAvailable"),
            cachedMb = kb("Cached"),
            buffersMb = kb("Buffers"),
            swapTotalMb = kb("SwapTotal"),
            swapFreeMb = kb("SwapFree"),
            zramCompressedMb = kb("Zswap")
        )
    } catch (t: Throwable) {
        Log.w(TAG, "readMemory 실패: ${t.message}")
        null
    }

    // ---------------- Thermal zones ----------------

    fun readThermalZones(): List<ThermalZone> {
        val out = mutableListOf<ThermalZone>()
        val dir = File("/sys/class/thermal")
        val zones = dir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: return out
        for (z in zones.sortedBy { it.name }) {
            val type = readFileText("${z.absolutePath}/type") ?: "zone"
            val tempRaw = readFileLong("${z.absolutePath}/temp") ?: continue
            // SA6490은 milli-celsius 단위로 보고
            val tempC = if (tempRaw > 1000) tempRaw / 1000f else tempRaw.toFloat()
            val mode = readFileText("${z.absolutePath}/mode") ?: "enabled"
            out += ThermalZone(type = type, tempCelsius = tempC, mode = mode)
        }
        return out
    }

    // ---------------- 로드 평균 ----------------

    fun readLoadAvg(): Triple<Float, Float, Float>? {
        val s = readFileText("/proc/loadavg") ?: return null
        val parts = s.split(" ")
        if (parts.size < 3) return null
        return Triple(parts[0].toFloat(), parts[1].toFloat(), parts[2].toFloat())
    }

    // ---------------- 파일 IO 헬퍼 ----------------

    private fun readFileText(path: String): String? = try {
        val f = File(path)
        if (f.canRead()) f.readText().trim() else null
    } catch (_: Throwable) { null }

    private fun readFileLong(path: String): Long? = readFileText(path)?.toLongOrNull()
    private fun readFileInt(path: String): Int? = readFileText(path)?.toIntOrNull()

    /** key:value(kB) 형태 파일 파서 (/proc/meminfo 등) */
    private fun parseKeyValueKb(path: String): Map<String, Long>? = try {
        File(path).useLines { lines ->
            lines.mapNotNull { line ->
                val idx = line.indexOf(':')
                if (idx < 0) return@mapNotNull null
                val k = line.substring(0, idx).trim()
                val v = line.substring(idx + 1).trim().removeSuffix(" kB").trim().toLongOrNull()
                v?.let { k to it * 1024L }  // bytes 로 환산해서 저장
            }.toMap()
        }
    } catch (_: Throwable) { null }
}
