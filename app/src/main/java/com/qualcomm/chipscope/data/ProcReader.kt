package com.qualcomm.chipscope.data

import java.io.File

/**
 * /proc/stat 기반 CPU 사용률 계산기.
 * 두 시점의 jiffies 차이로 사용률을 산출한다.
 */
class ProcCpuUsage {

    private data class CpuTimes(
        val user: Long, val nice: Long, val system: Long, val idle: Long,
        val iowait: Long, val irq: Long, val softirq: Long, val steal: Long
    ) {
        val total get() = user + nice + system + idle + iowait + irq + softirq + steal
        val active get() = total - idle - iowait
    }

    private val prev = mutableMapOf<Int, CpuTimes>()

    /** 코어별 사용률(%) — 처음 호출 시에는 0을 돌려준다 */
    fun sample(): Map<Int, Float> {
        val result = mutableMapOf<Int, Float>()
        try {
            File("/proc/stat").useLines { lines ->
                for (line in lines) {
                    if (!line.startsWith("cpu")) continue
                    val head = line.substringBefore(' ')
                    if (head == "cpu") continue  // 합계 라인 스킵
                    val core = head.removePrefix("cpu").toIntOrNull() ?: continue
                    val parts = line.split(Regex("\\s+")).drop(1).mapNotNull { it.toLongOrNull() }
                    if (parts.size < 8) continue
                    val cur = CpuTimes(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6], parts[7]
                    )
                    val p = prev[core]
                    val pct = if (p != null) {
                        val dt = cur.total - p.total
                        val da = cur.active - p.active
                        if (dt > 0) (da.toFloat() / dt.toFloat()) * 100f else 0f
                    } else 0f
                    prev[core] = cur
                    result[core] = pct.coerceIn(0f, 100f)
                }
            }
        } catch (_: Throwable) {
            // 실패해도 빈 맵 반환
        }
        return result
    }

    /** /proc 의 실행 프로세스 수 */
    fun processCount(): Int = try {
        File("/proc").listFiles { f -> f.isDirectory && f.name.all { it.isDigit() } }?.size ?: 0
    } catch (_: Throwable) { 0 }
}
