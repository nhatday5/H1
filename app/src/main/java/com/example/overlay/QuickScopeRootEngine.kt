package com.example.overlay

import com.example.engine.TouchCurveEngine
import com.example.model.EngineConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Pure coordinate & binary struct input_event (Linux ARM64 24-byte) helper for sub-2ms
 * multi-touch Slot-9 injection without interrupting the user's Fire-button drag finger.
 */
object EvdevCoordMapper {
    const val EV_SYN = 0x00
    const val SYN_REPORT = 0x00
    const val EV_ABS = 0x03
    const val ABS_MT_SLOT = 0x2f
    const val ABS_MT_TOUCH_MAJOR = 0x30
    const val ABS_MT_POSITION_X = 0x35
    const val ABS_MT_POSITION_Y = 0x36
    const val ABS_MT_TRACKING_ID = 0x39

    const val INJECT_SLOT = 9
    const val INJECT_TRACKING_BASE = 9000

    /**
     * Converts raw portrait evdev coordinates (0..maxRawX, 0..maxRawY) into normalized HUD
     * coordinates (0..1, 0..1) for the given display rotation (0, 90, 270).
     */
    fun rawToHudNorm(
        rawX: Int,
        rawY: Int,
        maxRawX: Int,
        maxRawY: Int,
        rotationDeg: Int
    ): Pair<Float, Float> {
        val rx = (rawX.toFloat() / maxRawX.coerceAtLeast(1)).coerceIn(0f, 1f)
        val ry = (rawY.toFloat() / maxRawY.coerceAtLeast(1)).coerceIn(0f, 1f)
        return when (rotationDeg) {
            90 -> ry to (1f - rx)
            270 -> (1f - ry) to rx
            180 -> (1f - rx) to (1f - ry)
            else -> rx to ry
        }
    }

    /**
     * Exact inverse: converts normalized HUD coordinates (e.g. Scope 2X button at 0.245, 0.165)
     * back to raw portrait evdev coordinates for direct kernel injection.
     */
    fun hudNormToRaw(
        normX: Float,
        normY: Float,
        maxRawX: Int,
        maxRawY: Int,
        rotationDeg: Int
    ): Pair<Int, Int> {
        val nx = normX.coerceIn(0f, 1f)
        val ny = normY.coerceIn(0f, 1f)
        val (rx, ry) = when (rotationDeg) {
            90 -> (1f - ny) to nx
            270 -> ny to (1f - nx)
            180 -> (1f - nx) to (1f - ny)
            else -> nx to ny
        }
        val rawX = (rx * maxRawX.coerceAtLeast(1)).toInt().coerceIn(0, maxRawX.coerceAtLeast(1))
        val rawY = (ry * maxRawY.coerceAtLeast(1)).toInt().coerceIn(0, maxRawY.coerceAtLeast(1))
        return rawX to rawY
    }

    /**
     * Encodes a sequence of (type, code, value) triples into 24-byte little-endian
     * Linux 64-bit `struct input_event` records ready to write directly to `/dev/input/eventX`.
     */
    fun encodeInputEvents64(events: List<Triple<Int, Int, Int>>): ByteArray {
        val buf = ByteBuffer.allocate(events.size * 24).order(ByteOrder.LITTLE_ENDIAN)
        for ((type, code, value) in events) {
            buf.putLong(0L) // tv_sec (kernel fills timestamp when 0)
            buf.putLong(0L) // tv_usec
            buf.putShort(type.toShort())
            buf.putShort(code.toShort())
            buf.putInt(value)
        }
        return buf.array()
    }

    /**
     * Builds multi-touch Protocol B Slot-9 DOWN packet and immediately restores active slot
     * to [restoreSlot] so the user's Fire-button drag finger on slot 0 is never disrupted.
     */
    fun buildSlot9DownPacket(
        rawX: Int,
        rawY: Int,
        trackingId: Int,
        restoreSlot: Int = 0
    ): ByteArray = encodeInputEvents64(
        listOf(
            Triple(EV_ABS, ABS_MT_SLOT, INJECT_SLOT),
            Triple(EV_ABS, ABS_MT_TRACKING_ID, trackingId),
            Triple(EV_ABS, ABS_MT_POSITION_X, rawX),
            Triple(EV_ABS, ABS_MT_POSITION_Y, rawY),
            Triple(EV_ABS, ABS_MT_TOUCH_MAJOR, 8),
            Triple(EV_SYN, SYN_REPORT, 0),
            Triple(EV_ABS, ABS_MT_SLOT, restoreSlot),
            Triple(EV_SYN, SYN_REPORT, 0)
        )
    )

    /**
     * Builds multi-touch Protocol B Slot-9 UP packet and restores [restoreSlot].
     */
    fun buildSlot9UpPacket(restoreSlot: Int = 0): ByteArray = encodeInputEvents64(
        listOf(
            Triple(EV_ABS, ABS_MT_SLOT, INJECT_SLOT),
            Triple(EV_ABS, ABS_MT_TRACKING_ID, -1),
            Triple(EV_SYN, SYN_REPORT, 0),
            Triple(EV_ABS, ABS_MT_SLOT, restoreSlot),
            Triple(EV_SYN, SYN_REPORT, 0)
        )
    )
}

/**
 * Ultra-low-latency KernelSU Root evdev watcher + Slot-9 multi-touch Quick-Scope injector.
 *
 * Watches live touch streams via `su -c getevent` (automatically catching whichever device
 * InputReader consumes, whether `auto_touch_accel`'s uinput output or the physical panel).
 * When the user drags inside the calibrated Fire Zone while Quick-Scope is armed, injects a
 * sub-2ms Slot-9 tap on the calibrated 2X Scope coordinates using a persistent `cat > /dev/input/eventX`
 * kernel stream (zero fork lag, zero interruption of the Fire-drag finger).
 */
class QuickScopeRootEngine(
    private val rotationProvider: () -> Int
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watcherJob: Job? = null
    private var geteventProc: Process? = null
    private val writerProcs = ConcurrentHashMap<String, Process>()
    private val writerStreams = ConcurrentHashMap<String, OutputStream>()
    private val trackingCounter = AtomicInteger(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)

    @Volatile
    private var lastTriggerMs = 0L

    private data class TouchAxisMax(val maxX: Int, val maxY: Int)

    private data class SlotTrack(
        var trackingId: Int = -1,
        var rawX: Int = 0,
        var rawY: Int = 0,
        var startNormX: Float = 0f,
        var startNormY: Float = 0f,
        var hasInitialPos: Boolean = false,
        var startedInFireZone: Boolean = false,
        var quickScopeFired: Boolean = false
    )

    private data class DeviceState(
        var currentSlot: Int = 0,
        val slots: HashMap<Int, SlotTrack> = HashMap()
    ) {
        fun slot(id: Int): SlotTrack = slots.getOrPut(id) { SlotTrack() }
    }

    fun start() {
        if (watcherJob?.isActive == true) return
        watcherJob = scope.launch {
            val rootOk = checkRootAccess()
            if (!rootOk) {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        rootAvailable = false,
                        lastStatus = "Chưa có quyền Root (cấp su trong KernelSU để bật ngắm 2ms)"
                    )
                }
                return@launch
            }

            val devices = discoverMultiTouchDevices()
            if (devices.isEmpty()) {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        rootAvailable = true,
                        detectedTouchDevice = null,
                        lastStatus = "Root OK · Không tìm thấy thiết bị cảm ứng evdev"
                    )
                }
                return@launch
            }

            val deviceSummary = devices.keys.joinToString(", ") { it.substringAfterLast("/") }
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    rootAvailable = true,
                    detectedTouchDevice = deviceSummary,
                    lastStatus = "Root OK · Sẵn sàng ($deviceSummary)"
                )
            }

            runGeteventLoop(devices)
        }
    }

    fun applyDaemonConfigAsync(config: EngineConfig, label: String) {
        scope.launch {
            val cmd = TouchCurveEngine.generateShellCommand(config)
            val ok = runRootCommand(cmd)
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    lastStatus = if (ok) "Đã nạp $label vào 98-auto-dpi.sh" else "Lỗi chạy su 98-auto-dpi.sh"
                )
            }
        }
    }

    fun stop() {
        watcherJob?.cancel()
        watcherJob = null
        try {
            geteventProc?.destroy()
        } catch (_: Exception) {
        }
        geteventProc = null
        writerStreams.values.forEach {
            try {
                it.close()
            } catch (_: Exception) {
            }
        }
        writerStreams.clear()
        writerProcs.values.forEach {
            try {
                it.destroy()
            } catch (_: Exception) {
            }
        }
        writerProcs.clear()
        scope.cancel()
    }

    private fun checkRootAccess(): Boolean = try {
        val proc = ProcessBuilder("su", "-c", "id -u").redirectErrorStream(true).start()
        val out = BufferedReader(InputStreamReader(proc.inputStream)).readLine()?.trim()
        proc.waitFor()
        out == "0"
    } catch (_: Exception) {
        false
    }

    private fun runRootCommand(command: String): Boolean = try {
        val proc = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        proc.waitFor() == 0
    } catch (_: Exception) {
        false
    }

    private fun discoverMultiTouchDevices(): Map<String, TouchAxisMax> {
        val result = LinkedHashMap<String, TouchAxisMax>()
        try {
            val proc = ProcessBuilder("su", "-c", "getevent -p").redirectErrorStream(true).start()
            val reader = BufferedReader(InputStreamReader(proc.inputStream))
            var currentDev: String? = null
            var maxX = -1
            var maxY = -1
            val maxRegex = Regex("max\\s+(\\d+)")

            fun flushCurrent() {
                val dev = currentDev
                if (dev != null && maxX > 100 && maxY > 100) {
                    result[dev] = TouchAxisMax(maxX, maxY)
                }
            }

            reader.forEachLine { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("add device")) {
                    flushCurrent()
                    currentDev = trimmed.substringAfter(":").trim()
                    maxX = -1
                    maxY = -1
                } else if (trimmed.startsWith("0035")) {
                    maxRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { maxX = it }
                } else if (trimmed.startsWith("0036")) {
                    maxRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { maxY = it }
                }
            }
            flushCurrent()
            proc.waitFor()
        } catch (_: Exception) {
        }
        return result
    }

    private fun getOrOpenWriter(devicePath: String): OutputStream? {
        writerStreams[devicePath]?.let { return it }
        return try {
            val proc = ProcessBuilder("su", "-c", "cat > $devicePath").start()
            writerProcs[devicePath] = proc
            val os = proc.outputStream
            writerStreams[devicePath] = os
            os
        } catch (_: Exception) {
            null
        }
    }

    private fun runGeteventLoop(devices: Map<String, TouchAxisMax>) {
        val states = HashMap<String, DeviceState>()
        try {
            val proc = ProcessBuilder("su", "-c", "getevent").redirectErrorStream(true).start()
            geteventProc = proc
            val reader = BufferedReader(InputStreamReader(proc.inputStream))
            while (scope.isActive) {
                val line = reader.readLine() ?: break
                val colonIdx = line.indexOf(':')
                if (colonIdx <= 0) continue
                val devPath = line.substring(0, colonIdx).trim()
                val axisMax = devices[devPath] ?: continue

                val rest = line.substring(colonIdx + 1).trim()
                val parts = rest.split(' ').filter { it.isNotEmpty() }
                if (parts.size < 3) continue
                val type = parts[0].toIntOrNull(16) ?: continue
                val code = parts[1].toIntOrNull(16) ?: continue
                val value = parts[2].toLongOrNull(16)?.toInt() ?: continue

                val devState = states.getOrPut(devPath) { DeviceState() }
                if (type == EvdevCoordMapper.EV_ABS) {
                    when (code) {
                        EvdevCoordMapper.ABS_MT_SLOT -> {
                            devState.currentSlot = value
                        }
                        EvdevCoordMapper.ABS_MT_TRACKING_ID -> {
                            if (devState.currentSlot == EvdevCoordMapper.INJECT_SLOT) continue
                            val track = devState.slot(devState.currentSlot)
                            if (value == -1) {
                                track.trackingId = -1
                                track.hasInitialPos = false
                                track.startedInFireZone = false
                                track.quickScopeFired = false
                            } else if (value < EvdevCoordMapper.INJECT_TRACKING_BASE) {
                                track.trackingId = value
                                track.hasInitialPos = false
                                track.startedInFireZone = false
                                track.quickScopeFired = false
                            }
                        }
                        EvdevCoordMapper.ABS_MT_POSITION_X -> {
                            if (devState.currentSlot == EvdevCoordMapper.INJECT_SLOT) continue
                            devState.slot(devState.currentSlot).rawX = value
                        }
                        EvdevCoordMapper.ABS_MT_POSITION_Y -> {
                            if (devState.currentSlot == EvdevCoordMapper.INJECT_SLOT) continue
                            devState.slot(devState.currentSlot).rawY = value
                        }
                    }
                } else if (type == EvdevCoordMapper.EV_SYN && code == EvdevCoordMapper.SYN_REPORT) {
                    handleSynReport(devPath, axisMax, devState)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun handleSynReport(devPath: String, axisMax: TouchAxisMax, devState: DeviceState) {
        val bridgeState = OverlayRuntimeBridge.state.value
        if (!bridgeState.quickScopeArmed) return

        val activeSlotIdx = devState.currentSlot
        if (activeSlotIdx == EvdevCoordMapper.INJECT_SLOT) return
        val track = devState.slots[activeSlotIdx] ?: return
        if (track.trackingId < 0 || track.trackingId >= EvdevCoordMapper.INJECT_TRACKING_BASE) return

        val cfg = bridgeState.activeConfig
        val rot = rotationProvider()
        val (normX, normY) = EvdevCoordMapper.rawToHudNorm(
            rawX = track.rawX,
            rawY = track.rawY,
            maxRawX = axisMax.maxX,
            maxRawY = axisMax.maxY,
            rotationDeg = rot
        )

        val aspect = TouchCurveEngine.REF_LANDSCAPE_W.toFloat() / TouchCurveEngine.REF_LANDSCAPE_H.toFloat()

        if (!track.hasInitialPos) {
            track.hasInitialPos = true
            track.startNormX = normX
            track.startNormY = normY
            val fz = cfg.fireZone
            track.startedInFireZone = !fz.enabled || TouchCurveEngine.isPointInZone(
                normX = normX,
                normY = normY,
                centerX = fz.centerX,
                centerY = fz.centerY,
                radius = fz.radius,
                aspectRatio = aspect
            )
        }

        if (!track.startedInFireZone || track.quickScopeFired) return

        val qs = cfg.quickScope
        val upwardDragPx = (track.startNormY - normY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
        val shouldFire = qs.triggerDragPx <= 0 || upwardDragPx >= qs.triggerDragPx.toFloat()
        if (!shouldFire) return

        val now = System.currentTimeMillis()
        if (now - lastTriggerMs < qs.cooldownMs.toLong()) return

        track.quickScopeFired = true
        lastTriggerMs = now

        val sc = cfg.scopeConfig
        val (scopeRawX, scopeRawY) = EvdevCoordMapper.hudNormToRaw(
            normX = sc.zoneCenterX,
            normY = sc.zoneCenterY,
            maxRawX = axisMax.maxX,
            maxRawY = axisMax.maxY,
            rotationDeg = rot
        )

        fireQuickScopeTapAsync(
            devicePath = devPath,
            scopeRawX = scopeRawX,
            scopeRawY = scopeRawY,
            delayMs = qs.triggerDelayMs.toLong(),
            holdMs = qs.tapHoldMs.toLong(),
            restoreSlot = activeSlotIdx
        )
    }

    private fun fireQuickScopeTapAsync(
        devicePath: String,
        scopeRawX: Int,
        scopeRawY: Int,
        delayMs: Long,
        holdMs: Long,
        restoreSlot: Int
    ) {
        scope.launch {
            if (delayMs > 0L) delay(delayMs)
            val os = getOrOpenWriter(devicePath) ?: return@launch
            val tid = trackingCounter.incrementAndGet().let {
                if (it > 30000) {
                    trackingCounter.set(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)
                    EvdevCoordMapper.INJECT_TRACKING_BASE + 1
                } else it
            }
            val downPacket = EvdevCoordMapper.buildSlot9DownPacket(
                rawX = scopeRawX,
                rawY = scopeRawY,
                trackingId = tid,
                restoreSlot = restoreSlot
            )
            val upPacket = EvdevCoordMapper.buildSlot9UpPacket(restoreSlot = restoreSlot)
            try {
                synchronized(os) {
                    os.write(downPacket)
                    os.flush()
                }
                delay(holdMs.coerceAtLeast(6L))
                synchronized(os) {
                    os.write(upPacket)
                    os.flush()
                }
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        detectedTouchDevice = devicePath.substringAfterLast("/"),
                        triggerCount = it.triggerCount + 1,
                        lastStatus = "Bật ngắm #${it.triggerCount + 1} (${delayMs}ms/${holdMs}ms)"
                    )
                }
            } catch (_: Exception) {
                writerStreams.remove(devicePath)
                writerProcs.remove(devicePath)?.destroy()
            }
        }
    }
}
