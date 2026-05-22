package com.qualcomm.chipscope.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qualcomm.chipscope.data.LogEntry
import com.qualcomm.chipscope.data.MetricsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 화면 전체에서 공유되는 ViewModel.
 * Repository 의 StateFlow 를 그대로 노출하면서,
 * 차트용 히스토리(60초 윈도우)를 추가로 유지한다.
 */
class MetricsViewModel(
    val repo: MetricsRepository = MetricsRepository()
) : ViewModel() {

    companion object { const val HISTORY_SIZE = 60 }

    val cpu = repo.cpu
    val gpu = repo.gpu
    val memory = repo.memory
    val thermal = repo.thermal
    val display = repo.display
    val connectivity = repo.connectivity
    val vhal = repo.vhal
    val boot = repo.boot

    /** CPU 평균 사용률 히스토리 */
    private val _cpuHistory = MutableStateFlow<List<Float>>(emptyList())
    val cpuHistory = _cpuHistory.asStateFlow()

    /** 코어별 사용률 히스토리 */
    private val _cpuPerCoreHistory = MutableStateFlow<List<List<Float>>>(emptyList())
    val cpuPerCoreHistory = _cpuPerCoreHistory.asStateFlow()

    /** GPU util 히스토리 */
    private val _gpuHistory = MutableStateFlow<List<Float>>(emptyList())
    val gpuHistory = _gpuHistory.asStateFlow()

    /** 메모리 사용량 히스토리 (MB) */
    private val _memoryHistory = MutableStateFlow<List<Float>>(emptyList())
    val memoryHistory = _memoryHistory.asStateFlow()

    /** Thermal zone 별 히스토리 */
    private val _thermalHistory = MutableStateFlow<Map<String, List<Float>>>(emptyMap())
    val thermalHistory = _thermalHistory.asStateFlow()

    /** 로그 라인 (최근 200개) */
    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs = _logs.asStateFlow()

    init {
        // CPU 히스토리 누적
        viewModelScope.launch {
            cpu.collect { snap ->
                if (snap == null) return@collect
                val avg = if (snap.cores.isEmpty()) 0f
                    else snap.cores.map { it.usagePercent }.average().toFloat()
                _cpuHistory.value = (_cpuHistory.value + avg).takeLast(HISTORY_SIZE)

                val perCore = _cpuPerCoreHistory.value.toMutableList()
                while (perCore.size < snap.cores.size) perCore.add(emptyList())
                for (i in snap.cores.indices) {
                    perCore[i] = (perCore[i] + snap.cores[i].usagePercent).takeLast(HISTORY_SIZE)
                }
                _cpuPerCoreHistory.value = perCore
            }
        }

        viewModelScope.launch {
            gpu.collect { snap ->
                snap ?: return@collect
                _gpuHistory.value = (_gpuHistory.value + snap.utilizationPercent).takeLast(HISTORY_SIZE)
            }
        }

        viewModelScope.launch {
            memory.collect { snap ->
                snap ?: return@collect
                val used = (snap.totalMb - snap.availableMb).toFloat()
                _memoryHistory.value = (_memoryHistory.value + used).takeLast(HISTORY_SIZE)
            }
        }

        viewModelScope.launch {
            thermal.collect { zones ->
                val current = _thermalHistory.value.toMutableMap()
                for (z in zones) {
                    val list = current[z.type].orEmpty() + z.tempCelsius
                    current[z.type] = list.takeLast(HISTORY_SIZE)
                }
                _thermalHistory.value = current
            }
        }

        // 로그 스트림 구독
        viewModelScope.launch {
            repo.logStream().collect { entry ->
                _logs.value = (_logs.value + entry).takeLast(200)
            }
        }
    }

    /** 데이터 소스 라벨 */
    val sourceLabel: String get() = repo.sourceLabel
}

/** 단순 팩토리 (Hilt 없이 사용) */
class MetricsViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MetricsViewModel() as T
    }
}
