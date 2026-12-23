package com.example.overlay

import com.example.engine.TouchCurveEngine
import com.example.model.EngineConfig
import com.example.model.JumpPhase
import com.example.model.QuickScopeInjectionMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure coordinate & binary `struct input_event` (Linux 64-bit 24B / 32-bit 16B) helper.
 */
object EvdevCoordMapper {
    const val EV_SYN = 0x00
    const val SYN_REPORT = 0x00
    const val EV_KEY = 0x01
    const val BTN_TOOL_FINGER = 0x145
    const val BTN_TOUCH = 0x14a
    const val EV_ABS = 0x03
    const val ABS_MT_SLOT = 0x2f
    const val ABS_MT_TOUCH_MAJOR = 0x30
    const val ABS_MT_POSITION_X = 0x35
    const val ABS_MT_POSITION_Y = 0x36
    const val ABS_MT_TRACKING_ID = 0x39
    const val ABS_MT_PRESSURE = 0x3a

    const val STEADY_GLIDE_SLOT = 8
    const val STEADY_TRACKING_BASE = 8000
    const val INJECT_SLOT = 9
    const val INJECT_TRACKING_BASE = 9000

    /**
     * Converts raw portrait evdev coordinates (minRawX..maxRawX, minRawY..maxRawY) into
     * normalized HUD coordinates (0..1, 0..1) for the given display rotation (0, 90, 180, 270).
     */
    fun rawToHudNorm(
        rawX: Int,
        rawY: Int,
        maxRawX: Int,
        maxRawY: Int,
        rotationDeg: Int,
        minRawX: Int = 0,
        minRawY: Int = 0
    ): Pair<Float, Float> {
        val spanX = (maxRawX - minRawX).coerceAtLeast(1)
        val spanY = (maxRawY - minRawY).coerceAtLeast(1)
        val rx = ((rawX - minRawX).toFloat() / spanX).coerceIn(0f, 1f)
        val ry = ((rawY - minRawY).toFloat() / spanY).coerceIn(0f, 1f)
        return when (rotationDeg) {
            90 -> ry to (1f - rx)
            270 -> (1f - ry) to rx
            180 -> (1f - rx) to (1f - ry)
            else -> rx to ry
        }
    }

    /**
     * Exact inverse: converts normalized HUD coordinates (e.g. Scope 2X button from Vùng bắn)
     * back to raw portrait evdev coordinates for direct kernel injection.
     */
    fun hudNormToRaw(
        normX: Float,
        normY: Float,
        maxRawX: Int,
        maxRawY: Int,
        rotationDeg: Int,
        minRawX: Int = 0,
        minRawY: Int = 0
    ): Pair<Int, Int> {
        val nx = normX.coerceIn(0f, 1f)
        val ny = normY.coerceIn(0f, 1f)
        val (rx, ry) = when (rotationDeg) {
            90 -> (1f - ny) to nx
            270 -> ny to (1f - nx)
            180 -> (1f - nx) to (1f - ny)
            else -> nx to ny
        }
        val spanX = (maxRawX - minRawX).coerceAtLeast(1)
        val spanY = (maxRawY - minRawY).coerceAtLeast(1)
        val rawX = (minRawX + (rx * spanX).toInt()).coerceIn(minRawX, maxRawX)
        val rawY = (minRawY + (ry * spanY).toInt()).coerceIn(minRawY, maxRawY)
        return rawX to rawY
    }

    /**
     * Encodes (type, code, value) triples into little-endian Linux `struct input_event`
     * records (24 bytes on 64-bit ARM64/x86_64, 16 bytes on 32-bit ARM).
     */
    fun encodeInputEvents64(
        events: List<Triple<Int, Int, Int>>,
        is64Bit: Boolean = true
    ): ByteArray {
        val recSize = if (is64Bit) 24 else 16
        val buf = ByteBuffer.allocate(events.size * recSize).order(ByteOrder.LITTLE_ENDIAN)
        for ((type, code, value) in events) {
            if (is64Bit) {
                buf.putLong(0L)
                buf.putLong(0L)
            } else {
                buf.putInt(0)
                buf.putInt(0)
            }
            buf.putShort(type.toShort())
            buf.putShort(code.toShort())
            buf.putInt(value)
        }
        return buf.array()
    }

    /**
     * Builds multi-touch Protocol B DOWN packet on [injectSlot] and restores [restoreSlot].
     * Emits BTN_TOUCH + BTN_TOOL_FINGER when [includeBtnTouch] is true (0 real fingers down).
     */
    fun buildSlot9DownPacket(
        rawX: Int,
        rawY: Int,
        trackingId: Int,
        restoreSlot: Int = 0,
        injectSlot: Int = INJECT_SLOT,
        includeBtnTouch: Boolean = false,
        includeTouchMajor: Boolean = true,
        includePressure: Boolean = false,
        is64Bit: Boolean = true
    ): ByteArray {
        val events = ArrayList<Triple<Int, Int, Int>>(11)
        events += Triple(EV_ABS, ABS_MT_SLOT, injectSlot)
        events += Triple(EV_ABS, ABS_MT_TRACKING_ID, trackingId)
        events += Triple(EV_ABS, ABS_MT_POSITION_X, rawX)
        events += Triple(EV_ABS, ABS_MT_POSITION_Y, rawY)
        if (includeTouchMajor) {
            events += Triple(EV_ABS, ABS_MT_TOUCH_MAJOR, 8)
        }
        if (includePressure) {
            events += Triple(EV_ABS, ABS_MT_PRESSURE, 50)
        }
        if (includeBtnTouch) {
            events += Triple(EV_KEY, BTN_TOUCH, 1)
            events += Triple(EV_KEY, BTN_TOOL_FINGER, 1)
        }
        events += Triple(EV_SYN, SYN_REPORT, 0)
        events += Triple(EV_ABS, ABS_MT_SLOT, restoreSlot)
        events += Triple(EV_SYN, SYN_REPORT, 0)
        return encodeInputEvents64(events, is64Bit = is64Bit)
    }

    /**
     * Builds multi-touch Protocol B UP packet on [injectSlot] and restores [restoreSlot].
     */
    fun buildSlot9UpPacket(
        restoreSlot: Int = 0,
        injectSlot: Int = INJECT_SLOT,
        includeBtnTouch: Boolean = false,
        is64Bit: Boolean = true
    ): ByteArray {
        val events = ArrayList<Triple<Int, Int, Int>>(7)
        events += Triple(EV_ABS, ABS_MT_SLOT, injectSlot)
        events += Triple(EV_ABS, ABS_MT_TRACKING_ID, -1)
        if (includeBtnTouch) {
            events += Triple(EV_KEY, BTN_TOUCH, 0)
            events += Triple(EV_KEY, BTN_TOOL_FINGER, 0)
        }
        events += Triple(EV_SYN, SYN_REPORT, 0)
        events += Triple(EV_ABS, ABS_MT_SLOT, restoreSlot)
        events += Triple(EV_SYN, SYN_REPORT, 0)
        return encodeInputEvents64(events, is64Bit = is64Bit)
    }

    /**
     * Minimal 100Hz Protocol B MOVE packet on [glideSlot] and restores [restoreSlot].
     */
    fun buildGlideMovePacket(
        rawX: Int,
        rawY: Int,
        restoreSlot: Int = 0,
        glideSlot: Int = STEADY_GLIDE_SLOT,
        is64Bit: Boolean = true
    ): ByteArray {
        val events = ArrayList<Triple<Int, Int, Int>>(6)
        events += Triple(EV_ABS, ABS_MT_SLOT, glideSlot)
        events += Triple(EV_ABS, ABS_MT_POSITION_X, rawX)
        events += Triple(EV_ABS, ABS_MT_POSITION_Y, rawY)
        events += Triple(EV_SYN, SYN_REPORT, 0)
        events += Triple(EV_ABS, ABS_MT_SLOT, restoreSlot)
        events += Triple(EV_SYN, SYN_REPORT, 0)
        return encodeInputEvents64(events, is64Bit = is64Bit)
    }

    /**
     * Decodes a single raw `struct input_event` record from [buf] at byte [offset].
     */
    fun decodeInputEvent(buf: ByteArray, offset: Int, is64Bit: Boolean): Triple<Int, Int, Int> {
        val header = if (is64Bit) 16 else 8
        val bb = ByteBuffer.wrap(buf, offset + header, 8).order(ByteOrder.LITTLE_ENDIAN)
        val type = bb.short.toInt() and 0xFFFF
        val code = bb.short.toInt() and 0xFFFF
        val value = bb.int
        return Triple(type, code, value)
    }
}

/**
 * Ultra-low-latency KernelSU Root touch monitor + persistent `app_process` RootInputServer client.
 *
 * - Reads 100% of Fire & 2X Scope button coordinates directly from the user's calibrated "Vùng bắn"
 *   config (`fireZone` + `scopeConfig`).
 * - Watches raw binary `evdev` streams across all multi-touch slots (compatible with both physical
 *   touchscreen and `auto_touch_accel`'s `uinput` virtual device).
 * - Injects taps via persistent Root `app_process` [RootInputServer] (<1ms `IInputManager` Touch/Stylus
 *   OR direct `FileOutputStream` evdev Slot) with real verified OK/ERR feedback and visual flash callback.
 */
class QuickScopeRootEngine(
    private val apkPath: String,
    private val rotationProvider: () -> Int,
    private val screenSizeProvider: () -> Pair<Int, Int>,
    private val onTapInjected: (normX: Float, normY: Float) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var supervisorJob: Job? = null

    private val discoveredDevices = ConcurrentHashMap<String, TouchDeviceInfo>()
    private val deviceLastEventMs = ConcurrentHashMap<String, Long>()
    private val readerJobs = ConcurrentHashMap<String, Job>()
    private val readerProcs = ConcurrentHashMap<String, Process>()

    // Persistent Root app_process server (`RootInputServer`)
    private val serverLock = Any()
    private var serverProc: Process? = null
    private var serverWriter: BufferedWriter? = null
    private var serverReader: BufferedReader? = null

    @Volatile
    private var serverReadyName: String? = null

    @Volatile
    private var is64BitKernel: Boolean = true

    @Volatile
    private var lastTriggerMs = 0L

    @Volatile
    private var lastDebugEmitMs = 0L

    @Volatile
    private var lastJumpTapMs = 0L

    @Volatile
    private var lastPublishedJumpPhase: JumpPhase = JumpPhase.GROUNDED

    @Volatile
    private var lastPublishedMoveX = 0f

    @Volatile
    private var lastPublishedMoveY = 0f

    @Volatile
    private var airborneJumpDirX = 0f

    @Volatile
    private var airborneJumpDirY = 0f

    private data class TouchDeviceInfo(
        val path: String,
        val name: String,
        val isVirtual: Boolean,
        val minX: Int,
        val maxX: Int,
        val minY: Int,
        val maxY: Int,
        val maxSlot: Int,
        val hasTouchMajor: Boolean,
        val hasPressure: Boolean,
        val hasBtnTouch: Boolean
    ) {
        val injectSlot: Int get() = maxSlot.coerceIn(1, EvdevCoordMapper.INJECT_SLOT)
        val steadyGlideSlot: Int get() = (injectSlot - 1).coerceIn(1, EvdevCoordMapper.STEADY_GLIDE_SLOT)
    }

    private data class SlotTrack(
        var trackingId: Int = -1,
        var rawX: Int = 0,
        var rawY: Int = 0,
        var hasX: Boolean = false,
        var hasY: Boolean = false,
        var startNormX: Float = 0f,
        var startNormY: Float = 0f,
        var hasInitialPos: Boolean = false,
        var startedInFireZone: Boolean = false,
        var startedInMoveZone: Boolean = false,
        var startedInJumpZone: Boolean = false,
        var quickScopeFired: Boolean = false,
        var downTimeMs: Long = 0L,
        var prevNormY: Float = 0f,
        var prevTimeMs: Long = 0L,
        var peakNormY: Float = 1f,
        var smoothedUpVelPxS: Float = 0f,
        var steadyGlideStarted: Boolean = false,
        var steadyGlideCancelled: Boolean = false
    )

    private data class DeviceState(
        var currentSlot: Int = 0,
        val slots: HashMap<Int, SlotTrack> = HashMap()
    ) {
        fun slot(id: Int): SlotTrack = slots.getOrPut(id) { SlotTrack() }
    }

    fun start() {
        if (supervisorJob?.isActive == true) return
        supervisorJob = scope.launch {
            val rootOk = checkRootAccess()
            if (!rootOk) {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        rootAvailable = false,
                        lastStatus = "Chưa có quyền Root (mở KernelSU → cấp su cho TouchSwitch)"
                    )
                }
                return@launch
            }

            is64BitKernel = detect64BitKernel()
            ensureRootInputServerStarted()

            var lastEventNodeSnapshot = ""
            while (isActive) {
                if (serverProc?.isAlive != true) {
                    ensureRootInputServerStarted()
                }
                val currentNodes = listInputEventNodes()
                if (currentNodes != lastEventNodeSnapshot || discoveredDevices.isEmpty()) {
                    lastEventNodeSnapshot = currentNodes
                    syncMultiTouchDevices()
                }
                delay(2000L)
            }
        }
    }

    /**
     * Standalone manual test button ("⚡ Test 2X") — clicks the exact calibrated 2X Scope button
     * from tab "Vùng bắn", flashes a visual verification ring, and reports verified OK/ERR result.
     */
    fun fireTestScopeTap() {
        scope.launch {
            val cfg = OverlayRuntimeBridge.state.value.activeConfig
            val sc = cfg.scopeConfig
            val qs = cfg.quickScope
            val holdMs = qs.tapHoldMs.toLong().coerceAtLeast(24L)

            delay(260L) // Let user's finger release the Test 2X button cleanly

            val (screenW, screenH) = screenSizeProvider()
            val pxX = (sc.zoneCenterX * screenW).toInt().coerceIn(1, (screenW - 1).coerceAtLeast(1))
            val pxY = (sc.zoneCenterY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))

            if (qs.showTapFlash) {
                onTapInjected(sc.zoneCenterX, sc.zoneCenterY)
            }

            val result = executeTapInjection(
                mode = qs.injectionMode,
                pxX = pxX,
                pxY = pxY,
                normX = sc.zoneCenterX,
                normY = sc.zoneCenterY,
                holdMs = holdMs,
                restoreSlot = 0,
                includeBtnTouch = true,
                preferredDevice = pickInjectionTarget(fallbackPath = null),
                rotationDeg = safeRotationDeg()
            )

            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    triggerCount = if (result.startsWith("OK")) it.triggerCount + 1 else it.triggerCount,
                    lastStatus = "Test 2X → $result"
                )
            }
        }
    }

    /**
     * Standalone manual test button ("⚡ Test Kéo Đều") — runs a smooth 100Hz constant-speed
     * upward glide in the right camera zone so the user can visually verify Steady-Climb speed in Training Ground.
     */
    fun fireTestSteadyGlide() {
        scope.launch {
            val cfg = OverlayRuntimeBridge.state.value.activeConfig
            val scClimb = cfg.steadyClimb
            val qs = cfg.quickScope
            delay(260L) // Let user's finger release the test button cleanly

            val (screenW, screenH) = screenSizeProvider()
            val startNormX = 0.62f
            val startNormY = 0.80f
            val maxStrokePx = 0.72f * TouchCurveEngine.REF_LANDSCAPE_H.toFloat() // 0.80 -> 0.08
            val desiredTravelPx = (scClimb.speedPxS * scClimb.durationMs / 1000f).coerceAtLeast(80f)
            val strokePx = desiredTravelPx.coerceAtMost(maxStrokePx)
            val cycleMs = ((strokePx / scClimb.speedPxS.coerceAtLeast(80)) * 1000f).toLong().coerceIn(55L, scClimb.durationMs.toLong())
            val endNormY = (startNormY - strokePx / TouchCurveEngine.REF_LANDSCAPE_H.toFloat()).coerceIn(0.08f, startNormY - 0.05f)

            if (qs.showTapFlash) {
                onTapInjected(startNormX, startNormY)
            }

            val startPxX = (startNormX * screenW).toInt().coerceIn(1, (screenW - 1).coerceAtLeast(1))
            val startPxY = (startNormY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))
            val endPxY = (endNormY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))

            // Use Touch IInputManager glide for standalone visual test (guaranteed to pan camera even with 0 fingers down)
            val reply = sendServerCommand(
                "START_STYLUS_GLIDE $startPxX $startPxY $startPxX $endPxY ${scClimb.durationMs} 1 $cycleMs"
            ) ?: "ERR server_offline"

            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    steadyClimbTriggerCount = if (reply.startsWith("OK")) it.steadyClimbTriggerCount + 1 else it.steadyClimbTriggerCount,
                    lastStatus = "Test Kéo Đều 2-Pha (${scClimb.speedPxS} px/s · ${scClimb.durationMs}ms) → $reply"
                )
            }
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
        supervisorJob?.cancel()
        supervisorJob = null
        readerJobs.values.forEach { it.cancel() }
        readerJobs.clear()
        readerProcs.values.forEach { runCatching { it.destroy() } }
        readerProcs.clear()
        shutdownRootInputServer()
        discoveredDevices.clear()
        scope.cancel()
    }

    private fun ensureRootInputServerStarted(): Boolean {
        synchronized(serverLock) {
            if (serverProc?.isAlive == true && serverWriter != null && serverReader != null) {
                return true
            }
            shutdownRootInputServerLocked()
            return try {
                val safeApk = apkPath.replace("'", "'\\''")
                val cmd = "CLASSPATH='$safeApk' app_process /system/bin com.example.overlay.RootInputServer"
                val proc = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
                val writer = BufferedWriter(OutputStreamWriter(proc.outputStream))
                val reader = BufferedReader(InputStreamReader(proc.inputStream))

                // Read lines until READY <name> (skipping any linker/ART info lines)
                var readyLine: String? = null
                for (attempt in 0 until 12) {
                    val line = reader.readLine() ?: break
                    if (line.startsWith("READY ")) {
                        readyLine = line
                        break
                    }
                }

                if (readyLine != null) {
                    serverProc = proc
                    serverWriter = writer
                    serverReader = reader
                    val name = readyLine.removePrefix("READY ").trim()
                    serverReadyName = name
                    OverlayRuntimeBridge.updateFromOverlay {
                        it.copy(
                            rootAvailable = true,
                            lastStatus = "Root Server OK ($name · <1ms)"
                        )
                    }
                    true
                } else {
                    runCatching { proc.destroy() }
                    serverReadyName = null
                    false
                }
            } catch (_: Exception) {
                serverReadyName = null
                false
            }
        }
    }

    private fun sendServerCommand(command: String): String? {
        synchronized(serverLock) {
            if (serverProc?.isAlive != true || serverWriter == null || serverReader == null) {
                if (!ensureRootInputServerStarted()) return null
            }
            return try {
                val w = serverWriter ?: return null
                val r = serverReader ?: return null
                w.write(command)
                w.newLine()
                w.flush()
                r.readLine()
            } catch (_: Exception) {
                shutdownRootInputServerLocked()
                null
            }
        }
    }

    private fun shutdownRootInputServer() {
        synchronized(serverLock) {
            shutdownRootInputServerLocked()
        }
    }

    private fun shutdownRootInputServerLocked() {
        runCatching {
            serverWriter?.write("QUIT\n")
            serverWriter?.flush()
        }
        runCatching { serverWriter?.close() }
        runCatching { serverReader?.close() }
        runCatching { serverProc?.destroy() }
        serverWriter = null
        serverReader = null
        serverProc = null
        serverReadyName = null
    }

    /**
     * Executes the tap across the chosen injection mode with verified feedback and automatic
     * OS-level fallback so Test 2X and live Quick-Scope never silently drop taps.
     */
    private fun executeTapInjection(
        mode: QuickScopeInjectionMode,
        pxX: Int,
        pxY: Int,
        normX: Float,
        normY: Float,
        holdMs: Long,
        restoreSlot: Int,
        includeBtnTouch: Boolean,
        preferredDevice: TouchDeviceInfo?,
        rotationDeg: Int
    ): String {
        val safeHold = holdMs.coerceIn(8L, 120L)

        fun tryTouchServer(): String? = sendServerCommand("TAP_TOUCH $pxX $pxY $safeHold")
        fun tryStylusServer(): String? = sendServerCommand("TAP_STYLUS $pxX $pxY $safeHold")
        fun tryEvdevServer(): String? {
            val dev = preferredDevice ?: return "ERR no_evdev_device"
            val (rawX, rawY) = EvdevCoordMapper.hudNormToRaw(
                normX = normX,
                normY = normY,
                maxRawX = dev.maxX,
                maxRawY = dev.maxY,
                rotationDeg = rotationDeg,
                minRawX = dev.minX,
                minRawY = dev.minY
            )
            val btnFlag = if (includeBtnTouch && dev.hasBtnTouch) 1 else 0
            val majorFlag = if (dev.hasTouchMajor) 1 else 0
            val pressFlag = if (dev.hasPressure) 1 else 0
            val bit64 = if (is64BitKernel) 1 else 0
            return sendServerCommand(
                "TAP_EVDEV ${dev.path} $rawX $rawY $safeHold ${dev.injectSlot} $restoreSlot $btnFlag $majorFlag $pressFlag $bit64"
            )
        }

        val reply = when (mode) {
            QuickScopeInjectionMode.AUTO -> {
                // Primary: sub-1ms Root IInputManager Touch (100% OS-native, immune to EVIOCGRAB/evdev quirks)
                val r = tryTouchServer()
                if (r != null && r.startsWith("OK")) {
                    r
                } else {
                    // Secondary fallback: direct input tap shell command
                    if (runRootCommand("input tap $pxX $pxY")) "OK INPUT_FALLBACK $pxX,$pxY" else (r ?: "ERR server_offline")
                }
            }
            QuickScopeInjectionMode.INPUT_TOUCH -> {
                val r = tryTouchServer()
                if (r != null && r.startsWith("OK")) {
                    r
                } else if (runRootCommand("input tap $pxX $pxY")) {
                    "OK INPUT_FALLBACK $pxX,$pxY"
                } else {
                    r ?: "ERR touch_server_fail"
                }
            }
            QuickScopeInjectionMode.INPUT_STYLUS -> {
                val r = tryStylusServer()
                if (r != null && r.startsWith("OK")) r else (r ?: "ERR stylus_server_fail")
            }
            QuickScopeInjectionMode.EVDEV_SLOT -> {
                val r = tryEvdevServer()
                if (r != null && r.startsWith("OK")) r else (r ?: "ERR evdev_server_fail")
            }
        }
        return reply
    }

    private fun safeRotationDeg(): Int = try {
        rotationProvider()
    } catch (_: Throwable) {
        90
    }

    private fun checkRootAccess(): Boolean = try {
        val proc = ProcessBuilder("su", "-c", "id -u").redirectErrorStream(true).start()
        val out = BufferedReader(InputStreamReader(proc.inputStream)).readLine()?.trim()
        proc.waitFor()
        out == "0"
    } catch (_: Exception) {
        false
    }

    private fun detect64BitKernel(): Boolean = try {
        val proc = ProcessBuilder("su", "-c", "uname -m").redirectErrorStream(true).start()
        val arch = BufferedReader(InputStreamReader(proc.inputStream)).readLine()?.trim().orEmpty()
        proc.waitFor()
        arch.contains("64") || arch.isEmpty()
    } catch (_: Exception) {
        true
    }

    private fun listInputEventNodes(): String = try {
        val proc = ProcessBuilder("su", "-c", "ls /dev/input/event* 2>/dev/null | sort")
            .redirectErrorStream(true)
            .start()
        val out = BufferedReader(InputStreamReader(proc.inputStream)).readText().trim()
        proc.waitFor()
        out
    } catch (_: Exception) {
        ""
    }

    private fun runRootCommand(command: String): Boolean = try {
        val proc = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        proc.waitFor() == 0
    } catch (_: Exception) {
        false
    }

    private fun syncMultiTouchDevices() {
        val fresh = discoverMultiTouchDevices()
        if (fresh.isEmpty()) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    rootAvailable = true,
                    detectedTouchDevice = null,
                    lastStatus = "Root OK · Không tìm thấy thiết bị cảm ứng evdev"
                )
            }
            return
        }

        val removed = discoveredDevices.keys.filter { it !in fresh.keys }
        for (path in removed) {
            discoveredDevices.remove(path)
            readerJobs.remove(path)?.cancel()
            readerProcs.remove(path)?.let { runCatching { it.destroy() } }
        }

        for ((path, info) in fresh) {
            discoveredDevices[path] = info
            if (readerJobs[path]?.isActive != true) {
                readerJobs[path] = scope.launch {
                    runRawBinaryReaderLoop(info)
                }
            }
        }

        val preferred = pickInjectionTarget(fallbackPath = null)
        val devLabel = preferred?.let {
            val s = it.path.substringAfterLast("/")
            if (it.isVirtual) "$s[uinput]" else s
        } ?: "evdev"
        val srvTag = serverReadyName ?: "shell"

        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(
                rootAvailable = true,
                detectedTouchDevice = "$devLabel · $srvTag",
                lastStatus = "Root OK ($srvTag <1ms · $devLabel)"
            )
        }
    }

    private fun pickInjectionTarget(fallbackPath: String?): TouchDeviceInfo? {
        val all = discoveredDevices.values.toList()
        if (all.isEmpty()) return null
        val now = System.currentTimeMillis()
        val activeVirtual = all
            .filter { it.isVirtual && (now - (deviceLastEventMs[it.path] ?: 0L) < 8_000L) }
            .maxByOrNull { eventNumber(it.path) }
        if (activeVirtual != null) return activeVirtual
        if (fallbackPath != null) {
            discoveredDevices[fallbackPath]?.let { return it }
        }
        val anyRecent = all
            .filter { (deviceLastEventMs[it.path] ?: 0L) > 0L }
            .maxByOrNull { deviceLastEventMs[it.path] ?: 0L }
        if (anyRecent != null) return anyRecent
        val virtual = all.filter { it.isVirtual }.maxByOrNull { eventNumber(it.path) }
        return virtual ?: all.maxByOrNull { eventNumber(it.path) }
    }

    private fun eventNumber(path: String): Int =
        path.substringAfterLast("event").toIntOrNull() ?: 0

    private fun discoverMultiTouchDevices(): Map<String, TouchDeviceInfo> {
        val result = LinkedHashMap<String, TouchDeviceInfo>()
        try {
            val proc = ProcessBuilder("su", "-c", "getevent -p").redirectErrorStream(true).start()
            val reader = BufferedReader(InputStreamReader(proc.inputStream))
            var currentDev: String? = null
            var devName = ""
            var isVirtual = false
            var minX = 0
            var maxX = -1
            var minY = 0
            var maxY = -1
            var maxSlot = EvdevCoordMapper.INJECT_SLOT
            var hasTouchMajor = false
            var hasPressure = false
            var hasBtnTouch = false
            var inKeySection = false

            val minRegex = Regex("min\\s+(-?\\d+)")
            val maxRegex = Regex("max\\s+(\\d+)")

            fun flushCurrent() {
                val dev = currentDev
                if (dev != null && maxX >= 400 && maxY >= 400) {
                    val lowerName = devName.lowercase(Locale.US)
                    val virtualGuess = isVirtual ||
                        lowerName.contains("uinput") ||
                        lowerName.contains("virtual") ||
                        lowerName.contains("accel") ||
                        lowerName.contains("inject")
                    result[dev] = TouchDeviceInfo(
                        path = dev,
                        name = devName,
                        isVirtual = virtualGuess,
                        minX = minX,
                        maxX = maxX,
                        minY = minY,
                        maxY = maxY,
                        maxSlot = maxSlot,
                        hasTouchMajor = hasTouchMajor,
                        hasPressure = hasPressure,
                        hasBtnTouch = hasBtnTouch
                    )
                }
            }

            reader.forEachLine { line ->
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("add device") -> {
                        flushCurrent()
                        currentDev = trimmed.substringAfter(":").trim()
                        devName = ""
                        isVirtual = false
                        minX = 0
                        maxX = -1
                        minY = 0
                        maxY = -1
                        maxSlot = EvdevCoordMapper.INJECT_SLOT
                        hasTouchMajor = false
                        hasPressure = false
                        hasBtnTouch = false
                        inKeySection = false
                    }
                    trimmed.startsWith("bus:") -> {
                        if (trimmed.contains("0006")) isVirtual = true
                    }
                    trimmed.startsWith("name:") -> {
                        devName = trimmed.substringAfter(":").trim().trim('"')
                    }
                    trimmed.startsWith("KEY (0001):") -> {
                        inKeySection = true
                        if (trimmed.contains("014a")) hasBtnTouch = true
                    }
                    trimmed.startsWith("ABS (0003):") -> {
                        inKeySection = false
                    }
                    inKeySection && trimmed.contains("014a") -> {
                        hasBtnTouch = true
                    }
                    trimmed.startsWith("002f") -> {
                        maxRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let {
                            if (it in 1..31) maxSlot = it
                        }
                    }
                    trimmed.startsWith("0030") -> hasTouchMajor = true
                    trimmed.startsWith("003a") -> hasPressure = true
                    trimmed.startsWith("0035") -> {
                        minRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { minX = it }
                        maxRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { maxX = it }
                    }
                    trimmed.startsWith("0036") -> {
                        minRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { minY = it }
                        maxRegex.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { maxY = it }
                    }
                }
            }
            flushCurrent()
            proc.waitFor()
        } catch (_: Exception) {
        }
        return result
    }

    /**
     * Reads raw binary `struct input_event` via `su -c "cat /dev/input/eventX"`.
     * Zero 4KB stdio buffering, <0.2ms wake-up on every kernel SYN_REPORT.
     */
    private fun runRawBinaryReaderLoop(device: TouchDeviceInfo) {
        val recSize = if (is64BitKernel) 24 else 16
        val devState = DeviceState()
        try {
            val proc = ProcessBuilder("su", "-c", "cat ${device.path}").start()
            readerProcs[device.path] = proc
            val input = proc.inputStream
            val readBuf = ByteArray(recSize * 64)
            var carryLen = 0

            while (scope.isActive) {
                val n = input.read(readBuf, carryLen, readBuf.size - carryLen)
                if (n <= 0) break
                val total = carryLen + n
                var offset = 0

                while (offset + recSize <= total) {
                    val (type, code, value) = EvdevCoordMapper.decodeInputEvent(readBuf, offset, is64BitKernel)
                    offset += recSize

                    if (type == EvdevCoordMapper.EV_ABS) {
                        when (code) {
                            EvdevCoordMapper.ABS_MT_SLOT -> {
                                devState.currentSlot = value
                            }
                            EvdevCoordMapper.ABS_MT_TRACKING_ID -> {
                                if (devState.currentSlot == device.injectSlot || devState.currentSlot == device.steadyGlideSlot) continue
                                val track = devState.slot(devState.currentSlot)
                                if (value == -1) {
                                    if (track.steadyGlideStarted) {
                                        stopSteadyGlideAsync()
                                    }
                                    track.trackingId = -1
                                    track.hasInitialPos = false
                                    track.startedInFireZone = false
                                    track.startedInMoveZone = false
                                    track.startedInJumpZone = false
                                    track.quickScopeFired = false
                                    track.steadyGlideStarted = false
                                    track.steadyGlideCancelled = false
                                    track.smoothedUpVelPxS = 0f
                                } else if (value < EvdevCoordMapper.STEADY_TRACKING_BASE) {
                                    track.trackingId = value
                                    track.hasInitialPos = false
                                    track.startedInFireZone = false
                                    track.startedInMoveZone = false
                                    track.startedInJumpZone = false
                                    track.quickScopeFired = false
                                    track.steadyGlideStarted = false
                                    track.steadyGlideCancelled = false
                                    track.smoothedUpVelPxS = 0f
                                }
                            }
                            EvdevCoordMapper.ABS_MT_POSITION_X -> {
                                if (devState.currentSlot == device.injectSlot || devState.currentSlot == device.steadyGlideSlot) continue
                                val track = devState.slot(devState.currentSlot)
                                track.rawX = value
                                track.hasX = true
                            }
                            EvdevCoordMapper.ABS_MT_POSITION_Y -> {
                                if (devState.currentSlot == device.injectSlot || devState.currentSlot == device.steadyGlideSlot) continue
                                val track = devState.slot(devState.currentSlot)
                                track.rawY = value
                                track.hasY = true
                            }
                        }
                    } else if (type == EvdevCoordMapper.EV_SYN && code == EvdevCoordMapper.SYN_REPORT) {
                        handleSynReport(device, devState)
                    }
                }

                carryLen = total - offset
                if (carryLen > 0) {
                    System.arraycopy(readBuf, offset, readBuf, 0, carryLen)
                }
            }
        } catch (e: Throwable) {
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(lastStatus = "Reader ${device.path.substringAfterLast("/")}: ${e.javaClass.simpleName}")
            }
        } finally {
            readerProcs.remove(device.path)?.let { runCatching { it.destroy() } }
        }
    }

    /**
     * Evaluates ALL active multi-touch slots against the user's calibrated "Vùng bắn" Fire Zone.
     * Triggers Quick-Scope as soon as the user drags slightly upward (`>= triggerDragPx`, default 3px).
     */
    private fun handleSynReport(device: TouchDeviceInfo, devState: DeviceState) {
        val nowEvent = System.currentTimeMillis()
        deviceLastEventMs[device.path] = nowEvent

        val bridgeState = OverlayRuntimeBridge.state.value
        val cfg = bridgeState.activeConfig
        val qsArmed = bridgeState.quickScopeArmed
        val steadyClimbEnabled = cfg.steadyClimb.enabled
        val k3dEnabled = cfg.kinematic3D.enabled
        if (!qsArmed && !steadyClimbEnabled && !k3dEnabled) return

        val preferredTarget = pickInjectionTarget(fallbackPath = device.path) ?: device
        if (preferredTarget.path != device.path &&
            preferredTarget.isVirtual &&
            !device.isVirtual &&
            (nowEvent - (deviceLastEventMs[preferredTarget.path] ?: 0L) < 5_000L)
        ) {
            return
        }

        val rot = safeRotationDeg()
        val spanX = (device.maxX - device.minX).coerceAtLeast(1).toFloat()
        val spanY = (device.maxY - device.minY).coerceAtLeast(1).toFloat()
        val aspect = if (rot == 90 || rot == 270) {
            max(spanX, spanY) / min(spanX, spanY)
        } else {
            min(spanX, spanY) / max(spanX, spanY)
        }.coerceIn(0.4f, 3.0f)

        val fz = cfg.fireZone
        val sc = cfg.scopeConfig
        val mz = cfg.moveZone
        val jz = cfg.jumpZone
        val qs = cfg.quickScope
        val scClimb = cfg.steadyClimb

        // Recomputed fresh on EVERY SYN_REPORT:
        // - Grounded & move finger lifted -> (0, 0) standing still
        // - Airborne (jump not finished) & move finger lifted -> keeps last held jump direction until landing
        var isMoveFingerDown = false
        var activeMoveX = 0f
        var activeMoveY = 0f

        for ((slotIdx, track) in devState.slots) {
            if (slotIdx == device.injectSlot || slotIdx == device.steadyGlideSlot) continue
            if (track.trackingId < 0 || track.trackingId >= EvdevCoordMapper.STEADY_TRACKING_BASE) continue
            if (!track.hasX || !track.hasY) continue

            val (normX, normY) = EvdevCoordMapper.rawToHudNorm(
                rawX = track.rawX,
                rawY = track.rawY,
                maxRawX = device.maxX,
                maxRawY = device.maxY,
                rotationDeg = rot,
                minRawX = device.minX,
                minRawY = device.minY
            )

            if (!track.hasInitialPos) {
                track.hasInitialPos = true
                track.startNormX = normX
                track.startNormY = normY
                track.prevNormY = normY
                track.peakNormY = normY
                track.downTimeMs = nowEvent
                track.prevTimeMs = nowEvent
                track.smoothedUpVelPxS = 0f

                // 1) Fire Zone
                track.startedInFireZone = if (!fz.enabled) {
                    normX >= 0.50f
                } else {
                    TouchCurveEngine.isPointInZone(
                        normX = normX,
                        normY = normY,
                        centerX = fz.centerX,
                        centerY = fz.centerY,
                        radius = (fz.radius * 1.15f).coerceAtMost(0.32f),
                        aspectRatio = aspect
                    )
                }

                // 2) Move Joystick Zone (left HUD)
                track.startedInMoveZone = !track.startedInFireZone && mz.enabled &&
                    TouchCurveEngine.isPointInZone(
                        normX = normX,
                        normY = normY,
                        centerX = mz.centerX,
                        centerY = mz.centerY,
                        radius = (mz.radius * 1.20f).coerceAtMost(0.35f),
                        aspectRatio = aspect
                    )

                // 3) Jump Button Zone (turns yellow in-game while airborne)
                track.startedInJumpZone = !track.startedInFireZone && !track.startedInMoveZone && jz.enabled &&
                    TouchCurveEngine.isPointInZone(
                        normX = normX,
                        normY = normY,
                        centerX = jz.centerX,
                        centerY = jz.centerY,
                        radius = (jz.radius * 1.18f).coerceAtMost(0.28f),
                        aspectRatio = aspect
                    )
                if (track.startedInJumpZone) {
                    lastJumpTapMs = nowEvent
                    // Latch current movement direction at jump takeoff (if moving, becomes initial jump trajectory)
                    airborneJumpDirX = lastPublishedMoveX
                    airborneJumpDirY = lastPublishedMoveY
                }

                val nowDbg = System.currentTimeMillis()
                if (nowDbg - lastDebugEmitMs >= 160L) {
                    lastDebugEmitMs = nowDbg
                    val zoneTag = when {
                        track.startedInFireZone -> "TRONG BẮN"
                        track.startedInMoveZone -> "DI CHUYỂN"
                        track.startedInJumpZone -> "NHẢY 3D"
                        else -> "ngoài vùng"
                    }
                    val msg = String.format(
                        Locale.US,
                        "Chạm(%.0f%%,%.0f%%) %s · %d°",
                        normX * 100f,
                        normY * 100f,
                        zoneTag,
                        rot
                    )
                    OverlayRuntimeBridge.updateFromOverlay { it.copy(lastTouchDebug = msg) }
                }
            }

            // Track live 3D Move Joystick vector relative to joystick center (only while finger is down in moveZone)
            if (track.startedInMoveZone) {
                isMoveFingerDown = true
                val safeR = mz.radius.coerceAtLeast(0.06f)
                val dx = ((normX - mz.centerX) * aspect / safeR).coerceIn(-1f, 1f)
                val dy = ((normY - mz.centerY) / safeR).coerceIn(-1f, 1f)
                activeMoveX = if (kotlin.math.abs(dx) < 0.10f) 0f else dx
                activeMoveY = if (kotlin.math.abs(dy) < 0.10f) 0f else dy
                continue
            }

            if (!track.startedInFireZone) continue

            // Update instantaneous upward velocity & highest peak for Steady-Climb Macro
            val dtMs = (nowEvent - track.prevTimeMs).coerceAtLeast(1L)
            if (dtMs >= 4L) {
                val deltaUpPx = (track.prevNormY - normY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
                val instUpVel = (deltaUpPx / (dtMs / 1000f)).coerceIn(-2500f, 5000f)
                track.smoothedUpVelPxS = if (track.smoothedUpVelPxS == 0f) {
                    instUpVel
                } else {
                    track.smoothedUpVelPxS * 0.55f + instUpVel * 0.45f
                }
                track.prevNormY = normY
                track.prevTimeMs = nowEvent
            }
            if (normY < track.peakNormY) {
                track.peakNormY = normY
            }

            val upwardDragPx = (track.startNormY - normY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
            val totalDragPx = hypot(
                (normX - track.startNormX) * TouchCurveEngine.REF_LANDSCAPE_W.toFloat(),
                (normY - track.startNormY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
            )
            val dropFromPeakPx = (normY - track.peakNormY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()

            // A) Drag-Before-Scope Quick-Scope 2X (Bullet #1 Headshot):
            // User drags Fire button FIRST (breaks chest-lock & tracks enemy), THEN Root injects <1ms Scope tap!
            if (qsArmed && !track.quickScopeFired) {
                val minDrag = qs.triggerDragPx.coerceAtLeast(6).toFloat()
                val shouldFire = upwardDragPx >= minDrag ||
                    (upwardDragPx >= (minDrag * 0.60f) && totalDragPx >= minDrag * 1.25f)
                if (shouldFire) {
                    val now = System.currentTimeMillis()
                    if (now - lastTriggerMs >= qs.cooldownMs.toLong()) {
                        track.quickScopeFired = true
                        lastTriggerMs = now

                        val (screenW, screenH) = screenSizeProvider()
                        val pxX = (sc.zoneCenterX * screenW).toInt().coerceIn(1, (screenW - 1).coerceAtLeast(1))
                        val pxY = (sc.zoneCenterY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))

                        fireQuickScopeTapAsync(
                            mode = qs.injectionMode,
                            pxX = pxX,
                            pxY = pxY,
                            normX = sc.zoneCenterX,
                            normY = sc.zoneCenterY,
                            delayMs = qs.triggerDelayMs.toLong(),
                            holdMs = qs.tapHoldMs.toLong(),
                            showFlash = qs.showTapFlash,
                            restoreSlot = devState.currentSlot,
                            preferredDevice = preferredTarget,
                            rotationDeg = rot
                        )
                    }
                }
            }

            // B) Active 100Hz Steady-Climb Macro (Bullets #2-#15 anti-chest-drop assist)
            if (steadyClimbEnabled && !track.steadyGlideCancelled) {
                // Instant <1ms Gloo Wall escape: if user pulls down >10px from peak, kill glide immediately!
                if (dropFromPeakPx > 10f) {
                    if (track.steadyGlideStarted) {
                        track.steadyGlideStarted = false
                        stopSteadyGlideAsync()
                    }
                    track.steadyGlideCancelled = true
                } else if (!track.steadyGlideStarted) {
                    val elapsedMs = nowEvent - track.downTimeMs
                    val thumbDecelerated = scClimb.decelTriggerPxS <= 0 ||
                        track.smoothedUpVelPxS <= scClimb.decelTriggerPxS.toFloat()
                    if (elapsedMs >= scClimb.delayMs.toLong() && upwardDragPx >= 3f && thumbDecelerated) {
                        track.steadyGlideStarted = true
                        startSteadyGlideAsync(
                            speedPxS = scClimb.speedPxS,
                            durationMs = scClimb.durationMs,
                            restoreSlot = devState.currentSlot,
                            preferredDevice = preferredTarget,
                            rotationDeg = rot
                        )
                    }
                }
            }
        }

        // Publish live 3D Jump phase + effective Move vector:
        // - If grounded/landed and move finger lifted -> immediately resets to (0, 0) standing still!
        // - If airborne (ASCENT/DESCENT) and move finger lifted -> retains last release direction as jump direction until jump ends!
        val elapsedJump = if (lastJumpTapMs > 0L) (nowEvent - lastJumpTapMs) else 0L
        val curJumpPhase = TouchCurveEngine.classifyJumpPhase(elapsedJump, cfg.kinematic3D)
        val isAirborne = curJumpPhase == JumpPhase.ASCENT || curJumpPhase == JumpPhase.DESCENT
        if (isAirborne) {
            if (isMoveFingerDown && (activeMoveX != 0f || activeMoveY != 0f)) {
                // Always remember the latest held direction before any mid-air release
                airborneJumpDirX = activeMoveX
                airborneJumpDirY = activeMoveY
            }
        } else {
            // Jump finished (LANDING / GROUNDED) -> clear airborne inertia lock
            airborneJumpDirX = 0f
            airborneJumpDirY = 0f
        }

        val (effectiveMoveX, effectiveMoveY) = TouchCurveEngine.resolveEffective3DMoveVector(
            jumpPhase = curJumpPhase,
            isMoveFingerDown = isMoveFingerDown,
            liveMoveX = activeMoveX,
            liveMoveY = activeMoveY,
            latchedJumpDirX = airborneJumpDirX,
            latchedJumpDirY = airborneJumpDirY
        )

        val moveChanged = kotlin.math.abs(effectiveMoveX - lastPublishedMoveX) >= 0.05f ||
            kotlin.math.abs(effectiveMoveY - lastPublishedMoveY) >= 0.05f ||
            (effectiveMoveX == 0f && lastPublishedMoveX != 0f) ||
            (effectiveMoveY == 0f && lastPublishedMoveY != 0f)
        if (curJumpPhase != lastPublishedJumpPhase || moveChanged) {
            lastPublishedJumpPhase = curJumpPhase
            lastPublishedMoveX = effectiveMoveX
            lastPublishedMoveY = effectiveMoveY
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    liveJumpPhase = curJumpPhase,
                    liveMoveDirX = effectiveMoveX,
                    liveMoveDirY = effectiveMoveY
                )
            }
        }
    }

    private fun startSteadyGlideAsync(
        speedPxS: Int,
        durationMs: Int,
        restoreSlot: Int,
        preferredDevice: TouchDeviceInfo,
        rotationDeg: Int
    ) {
        scope.launch {
            val startNormX = 0.62f
            val startNormY = 0.80f
            val maxStrokePx = 0.72f * TouchCurveEngine.REF_LANDSCAPE_H.toFloat() // 878px per stroke before ratchet
            val desiredTravelPx = (speedPxS * durationMs / 1000f).coerceAtLeast(80f)
            val strokePx = desiredTravelPx.coerceAtMost(maxStrokePx)
            val cycleMs = ((strokePx / speedPxS.coerceAtLeast(80)) * 1000f).toLong().coerceIn(55L, durationMs.toLong())
            val endNormY = (startNormY - strokePx / TouchCurveEngine.REF_LANDSCAPE_H.toFloat())
                .coerceIn(0.08f, startNormY - 0.05f)

            val (startRawX, startRawY) = EvdevCoordMapper.hudNormToRaw(
                normX = startNormX,
                normY = startNormY,
                maxRawX = preferredDevice.maxX,
                maxRawY = preferredDevice.maxY,
                rotationDeg = rotationDeg,
                minRawX = preferredDevice.minX,
                minRawY = preferredDevice.minY
            )
            val (endRawX, endRawY) = EvdevCoordMapper.hudNormToRaw(
                normX = startNormX,
                normY = endNormY,
                maxRawX = preferredDevice.maxX,
                maxRawY = preferredDevice.maxY,
                rotationDeg = rotationDeg,
                minRawX = preferredDevice.minX,
                minRawY = preferredDevice.minY
            )

            val majorFlag = if (preferredDevice.hasTouchMajor) 1 else 0
            val pressFlag = if (preferredDevice.hasPressure) 1 else 0
            val bit64 = if (is64BitKernel) 1 else 0

            // Primary: Slot-8 evdev multi-touch (2-stage anti-heavy + auto-ratchet concurrently with Fire finger on Slot 0!)
            var reply = sendServerCommand(
                "START_STEADY_GLIDE ${preferredDevice.path} $startRawX $startRawY $endRawX $endRawY $durationMs ${preferredDevice.steadyGlideSlot} $restoreSlot 0 $majorFlag $pressFlag $bit64 $cycleMs"
            )

            // Fallback: Stylus stream (independent from touchscreen finger stream)
            if (reply == null || !reply.startsWith("OK")) {
                val (screenW, screenH) = screenSizeProvider()
                val startPxX = (startNormX * screenW).toInt().coerceIn(1, (screenW - 1).coerceAtLeast(1))
                val startPxY = (startNormY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))
                val endPxY = (endNormY * screenH).toInt().coerceIn(1, (screenH - 1).coerceAtLeast(1))
                reply = sendServerCommand(
                    "START_STYLUS_GLIDE $startPxX $startPxY $startPxX $endPxY $durationMs 0 $cycleMs"
                ) ?: "ERR glide_offline"
            }

            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    steadyClimbTriggerCount = if (reply.startsWith("OK")) it.steadyClimbTriggerCount + 1 else it.steadyClimbTriggerCount,
                    lastStatus = if (reply.startsWith("OK")) {
                        "Bù Kéo Đều #${it.steadyClimbTriggerCount + 1} (${speedPxS} px/s · ${durationMs}ms)"
                    } else {
                        "Lỗi Bù Kéo Đều: $reply"
                    }
                )
            }
        }
    }

    private fun stopSteadyGlideAsync() {
        scope.launch {
            sendServerCommand("STOP_STEADY_GLIDE")
        }
    }

    private fun fireQuickScopeTapAsync(
        mode: QuickScopeInjectionMode,
        pxX: Int,
        pxY: Int,
        normX: Float,
        normY: Float,
        delayMs: Long,
        holdMs: Long,
        showFlash: Boolean,
        restoreSlot: Int,
        preferredDevice: TouchDeviceInfo,
        rotationDeg: Int
    ) {
        scope.launch {
            if (delayMs > 0L) delay(delayMs)
            if (showFlash) {
                onTapInjected(normX, normY)
            }
            val reply = executeTapInjection(
                mode = mode,
                pxX = pxX,
                pxY = pxY,
                normX = normX,
                normY = normY,
                holdMs = holdMs,
                restoreSlot = restoreSlot,
                includeBtnTouch = false,
                preferredDevice = preferredDevice,
                rotationDeg = rotationDeg
            )
            OverlayRuntimeBridge.updateFromOverlay {
                it.copy(
                    triggerCount = if (reply.startsWith("OK")) it.triggerCount + 1 else it.triggerCount,
                    lastStatus = if (reply.startsWith("OK")) {
                        "Bật ngắm #${it.triggerCount + 1} (${delayMs}ms/${holdMs}ms · $reply)"
                    } else {
                        "Lỗi bật ngắm: $reply"
                    }
                )
            }
        }
    }
}
