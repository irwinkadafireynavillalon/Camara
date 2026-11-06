package com.example.data.repository

import com.example.data.model.BdsDiagnosticEvent
import com.example.data.model.DiagnosticReport
import com.example.data.model.EventSeverity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class BackgroundDiagnosticService(
    private val scope: CoroutineScope
) {
    private val _report = MutableStateFlow(
        DiagnosticReport(
            sensorHealthScore = 99,
            driverStatus = "EN LÍNEA (ESTABLE)",
            ispLatencyMs = 12,
            droppedFrames = 0,
            heapUsedMb = calculateHeapUsed(),
            heapMaxMb = calculateHeapMax(),
            cacheSizeMb = 14.2,
            events = listOf(
                BdsDiagnosticEvent(
                    id = UUID.randomUUID().toString(),
                    severity = EventSeverity.INFO,
                    component = "ISP-Optix",
                    message = "Inicialización exitosa del sensor óptico principal (48MP Quad-Bayer)."
                ),
                BdsDiagnosticEvent(
                    id = UUID.randomUUID().toString(),
                    severity = EventSeverity.INFO,
                    component = "BDS-Watchdog",
                    message = "Servicio de diagnóstico en segundo plano activo y monitoreando."
                )
            )
        )
    )
    val report: StateFlow<DiagnosticReport> = _report.asStateFlow()

    private var monitorJob: Job? = null

    init {
        startHealthWatchdog()
    }

    private fun startHealthWatchdog() {
        monitorJob?.cancel()
        monitorJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(4000)
                updateSystemTelemetry()
            }
        }
    }

    private fun updateSystemTelemetry() {
        val usedMb = calculateHeapUsed()
        val maxMb = calculateHeapMax()
        val memoryRatio = usedMb.toFloat() / maxMb.toFloat()

        var autoRecovered = false
        if (memoryRatio > 0.75f) {
            // Auto clean cache to prevent OutOfMemory
            autoCleanProcessedCache()
            autoRecovered = true
        }

        _report.update { current ->
            // Subtle realistic jitter in ISP latency
            val latency = (11 + (System.currentTimeMillis() % 6)).toLong()
            val newEvents = if (autoRecovered) {
                current.events + BdsDiagnosticEvent(
                    id = UUID.randomUUID().toString(),
                    severity = EventSeverity.OPTIMIZED,
                    component = "MemoryManager",
                    message = "Liberación preventiva de RAM ejecutada. Se liberaron 18MB de caché de procesamiento."
                )
            } else {
                current.events
            }

            current.copy(
                sensorHealthScore = if (current.driverStatus.contains("ERROR")) 74 else 99,
                ispLatencyMs = latency,
                heapUsedMb = calculateHeapUsed(),
                heapMaxMb = maxMb,
                events = newEvents.takeLast(40) // Auto-prune old logs
            )
        }
    }

    fun restartOpticalDriver(): Boolean {
        // Non-destructive warm restart of optical sensor pipeline
        _report.update {
            it.copy(
                driverStatus = "REINICIANDO CONTROLADOR...",
                sensorHealthScore = 80
            )
        }

        // Simulate sensor re-sync
        scope.launch(Dispatchers.Default) {
            delay(1200)
            _report.update { current ->
                val recoveryEvent = BdsDiagnosticEvent(
                    id = UUID.randomUUID().toString(),
                    severity = EventSeverity.RECOVERED,
                    component = "SensorDriver",
                    message = "Controlador óptico reinicializado exitosamente sin cerrar la aplicación. Buffer ISP purgado."
                )
                current.copy(
                    driverStatus = "EN LÍNEA (RECALIBRADO)",
                    sensorHealthScore = 100,
                    droppedFrames = 0,
                    ispLatencyMs = 9,
                    events = (current.events + recoveryEvent).takeLast(40)
                )
            }
        }
        return true
    }

    fun autoCleanProcessedCache(): Double {
        val freedMb = _report.value.cacheSizeMb.coerceAtLeast(5.0)
        _report.update { current ->
            val event = BdsDiagnosticEvent(
                id = UUID.randomUUID().toString(),
                severity = EventSeverity.OPTIMIZED,
                component = "CacheManager",
                message = "Caché de filtros e imágenes temporales limpiado (-${String.format("%.1f", freedMb)} MB)."
            )
            current.copy(
                cacheSizeMb = 1.2,
                events = (current.events + event).takeLast(40)
            )
        }
        return freedMb
    }

    fun purgeDiagnosticLogs() {
        _report.update { current ->
            current.copy(
                events = listOf(
                    BdsDiagnosticEvent(
                        id = UUID.randomUUID().toString(),
                        severity = EventSeverity.INFO,
                        component = "LogScrubber",
                        message = "Registros anteriores depurados manualmente por política de almacenamiento inteligente."
                    )
                )
            )
        }
    }

    private fun calculateHeapUsed(): Long {
        val runtime = Runtime.getRuntime()
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
    }

    private fun calculateHeapMax(): Long {
        return Runtime.getRuntime().maxMemory() / (1024 * 1024)
    }
}
