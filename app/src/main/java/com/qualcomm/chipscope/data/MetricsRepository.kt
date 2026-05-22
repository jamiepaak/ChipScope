package com.qualcomm.chipscope.data

import com.qualcomm.chipscope.util.DeviceMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 시스템 메트릭의 단일 진입점.
 * useMockData 값에 따라 sysfs/proc 또는 MockDataProvider 로 분기한다.
 * 1초 주기로 폴링하면서 StateFlow 로 발행한다.
 */
class MetricsRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val procCpu = ProcCpuUsage()

    private val _cpu = MutableStateFlow<CpuSnapshot?>(null)
    val cpu = _cpu.asStateFlow()

    private val _gpu = MutableStateFlow<GpuSnapshot?>(null)
    val gpu = _gpu.asStateFlow()

    private val _memory = MutableStateFlow<MemorySnapshot?>(null)
    val memory = _memory.asStateFlow()

    private val _thermal = MutableStateFlow<List<ThermalZone>>(emptyList())
    val thermal = _thermal.asStateFlow()

    private val _display = MutableStateFlow<DisplaySnapshot?>(null)
    val display = _display.asStateFlow()

    private val _connectivity = MutableStateFlow<ConnectivitySnapshot?>(null)
    val connectivity = _connectivity.asStateFlow()

    private val _vhal = MutableStateFlow<List<VhalProperty>>(emptyList())
    val vhal = _vhal.asStateFlow()

    private val _boot = MutableStateFlow<List<BootStage>>(emptyList())
    val boot = _boot.asStateFlow()

    /** 데이터 소스 라벨 (UI에 표시) */
    val sourceLabel: String =
        if (DeviceMode.useMockData) "MOCK (emulator)" else "LIVE (sysfs)"

    init {
        startPolling()
    }

    private fun startPolling() {
        scope.launch {
            // boot 정보는 부팅 후 변하지 않으므로 1회만
            _boot.value = MockDataProvider.bootStages()

            while (true) {
                if (DeviceMode.useMockData) {
                    _cpu.value = MockDataProvider.cpuSnapshot()
                    _gpu.value = MockDataProvider.gpuSnapshot()
                    _memory.value = MockDataProvider.memorySnapshot()
                    _thermal.value = MockDataProvider.thermalZones()
                    _display.value = MockDataProvider.displaySnapshot()
                    _connectivity.value = MockDataProvider.connectivitySnapshot()
                    _vhal.value = MockDataProvider.vhalProperties()
                } else {
                    _cpu.value = collectLiveCpu()
                    _gpu.value = SysFsReader.readGpu() ?: MockDataProvider.gpuSnapshot()
                    _memory.value = SysFsReader.readMemory() ?: MockDataProvider.memorySnapshot()
                    _thermal.value = SysFsReader.readThermalZones()
                        .ifEmpty { MockDataProvider.thermalZones() }
                    // display/connectivity/vhal 는 별도 시스템 서비스 필요 → 폴백
                    _display.value = MockDataProvider.displaySnapshot()
                    _connectivity.value = MockDataProvider.connectivitySnapshot()
                    _vhal.value = MockDataProvider.vhalProperties()
                }
                delay(1000)
            }
        }
    }

    /** 실기기에서 CPU 코어별 정보를 수집해 합성 */
    private fun collectLiveCpu(): CpuSnapshot {
        val coreCount = SysFsReader.cpuCoreCount().coerceAtLeast(1)
        val usageMap = procCpu.sample()
        val cores = (0 until coreCount).mapNotNull { id ->
            SysFsReader.readCpuCore(id)?.copy(usagePercent = usageMap[id] ?: 0f)
        }
        val load = SysFsReader.readLoadAvg() ?: Triple(0f, 0f, 0f)
        return CpuSnapshot(
            cores = cores,
            loadAvg1m = load.first,
            loadAvg5m = load.second,
            loadAvg15m = load.third,
            processCount = procCpu.processCount()
        )
    }

    // ---------------- Log stream (별도 흐름) ----------------

    /** logcat 또는 mock 로그 스트림 */
    fun logStream(): Flow<LogEntry> = flow {
        if (DeviceMode.useMockData) {
            while (true) {
                emit(MockDataProvider.nextLog())
                delay(180L + (Math.random() * 400).toLong())
            }
        } else {
            // 실기기에서는 logcat 프로세스를 spawn 해서 라인 단위로 읽는다
            withContext(Dispatchers.IO) {
                val proc = ProcessBuilder("logcat", "-v", "threadtime").start()
                proc.inputStream.bufferedReader().useLines { lines ->
                    for (line in lines) {
                        parseLogcatLine(line)?.let { emit(it) }
                    }
                }
            }
        }
    }

    /** threadtime 포맷 한 줄 파서: "MM-dd HH:mm:ss.SSS PID TID LEVEL TAG: msg" */
    private fun parseLogcatLine(line: String): LogEntry? {
        val parts = line.split(Regex("\\s+"), limit = 6)
        if (parts.size < 6) return null
        return try {
            LogEntry(
                timestamp = "${parts[0]} ${parts[1]}",
                pid = parts[2].toInt(),
                tid = parts[3].toInt(),
                level = parts[4].firstOrNull() ?: 'I',
                tag = parts[5].substringBefore(':').trim(),
                message = parts[5].substringAfter(':').trim()
            )
        } catch (_: Throwable) { null }
    }
}
