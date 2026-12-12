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
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Pure coordinate & binary `struct input_event` (Linux 64-bit 24B / 32-bit 16B) helper for
 * sub-2ms multi-touch injection without interrupting the user's Fire-button drag finger.
 */
object EvdevCoordMapper {
    const val EV_SYN = 0x00
    const val SYN_REPORT = 0x00
    const val EV_KEY = 0x01
    const val BTN_TOUCH = 0x14a
    const val EV_ABS = 0x03
    const val ABS_MT_SLOT = 0x2f
    const val ABS_MT_TOUCH_MAJOR = 0x30
    const val ABS_MT_POSITION_X = 0x35
    const val ABS_MT_POSITION_Y = 0x36
    const val ABS_MT_TRACKING_ID = 0x39
    const val ABS_MT_PRESSURE = 0x3a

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
     * Exact inverse: converts normalized HUD coordinates (e.g. Scope 2X button)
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
                buf.putLong(0L) // tv_sec
                buf.putLong(0L) // tv_usec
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
     * Builds multi-touch Protocol B DOWN packet on [injectSlot] and immediately restores
     * active slot to [restoreSlot] so the user's Fire-button drag finger is never disrupted.
     *
     * Set [includeBtnTouch] = true ONLY when 0 real fingers are touching the screen (e.g.
     * standalone "Test 2X" button); during live gameplay Fire finger keeps BTN_TOUCH = 1.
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
        val events = ArrayList<Triple<Int, Int, Int>>(10)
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
        val events = ArrayList<Triple<Int, Int, Int>>(6)
        events += Triple(EV_ABS, ABS_MT_SLOT, injectSlot)
        events += Triple(EV_ABS, ABS_MT_TRACKING_ID, -1)
        if (includeBtnTouch) {
            events += Triple(EV_KEY, BTN_TOUCH, 0)
        }
        events += Triple(EV_SYN, SYN_REPORT, 0)
        events += Triple(EV_ABS, ABS_MT_SLOT, restoreSlot)
        events += Triple(EV_SYN, SYN_REPORT, 0)
        return encodeInputEvents64(events, is64Bit = is64Bit)
    }

    /**
     * Decodes a single raw `struct input_event` record from [buf] at byte [offset].
     * Returns Triple(type, code, value).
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
 * Ultra-low-latency KernelSU Root raw evdev watcher + multi-touch Quick-Scope injector.
 *
 * Key architecture guarantees:
 * 1. Reads raw binary `struct input_event` via `su -c "cat /dev/input/eventX"` — ZERO 4KB stdio
 *    buffering lag (unlike piped `getevent`).
 * 2. Hotplug rescan every 2 seconds automatically attaches to dynamically created `uinput`
 *    virtual touchscreens when `98-auto-dpi.sh` launches `auto_touch_accel` upon entering Free Fire!
 * 3. Tracks ALL active multi-touch slots simultaneously (so left-thumb joystick + right-thumb
 *    fire drag never mask each other in the same SYN_REPORT frame).
 * 4. Prefers injecting into the ungrabbed virtual `uinput` touch device (bypassing `EVIOCGRAB`
 *    on the physical panel) and automatically respects the device's `ABS_MT_SLOT` max.
 */
class QuickScopeRootEngine(
    private val rotationProvider: () -> Int,
    private val screenSizeProvider: () -> Pair<Int, Int>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var supervisorJob: Job? = null

    private val discoveredDevices = ConcurrentHashMap<String, TouchDeviceInfo>()
    private val deviceLastEventMs = ConcurrentHashMap<String, Long>()
    private val readerJobs = ConcurrentHashMap<String, Job>()
    private val readerProcs = ConcurrentHashMap<String, Process>()
    private val writerProcs = ConcurrentHashMap<String, Process>()
    private val writerStreams = ConcurrentHashMap<String, OutputStream>()
    private val trackingCounter = AtomicInteger(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)

    @Volatile
    private var is64BitKernel: Boolean = true

    @Volatile
    private var lastTriggerMs = 0L

    @Volatile
    private var lastDebugEmitMs = 0L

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
        var quickScopeFired: Boolean = false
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
                        lastStatus = "Chưa có quyền Root (hãy mở KernelSU → cấp su cho TouchSwitch)"
                    )
                }
                return@launch
            }

            is64BitKernel = detect64BitKernel()
            var lastEventNodeSnapshot = ""

            while (isActive) {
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
     * Standalone manual test button ("⚡ Test 2X") — injects a single tap with BTN_TOUCH 1/0
     * onto the calibrated 2X Scope coordinates so the user can visually verify scope toggling live.
     */
    fun fireTestScopeTap() {
        scope.launch {
            if (discoveredDevices.isEmpty()) {
                syncMultiTouchDevices()
            }
            val target = pickInjectionTarget(fallbackPath = null)
            if (target == null) {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(lastStatus = "Chưa tìm thấy màn hình cảm ứng Root để Test 2X")
                }
                return@launch
            }

            delay(260L) // Allow user's finger to release the Test button cleanly

            val cfg = OverlayRuntimeBridge.state.value.activeConfig
            val rot = safeRotationDeg()
            val sc = cfg.scopeConfig
            val (rawX, rawY) = EvdevCoordMapper.hudNormToRaw(
                normX = sc.zoneCenterX,
                normY = sc.zoneCenterY,
                maxRawX = target.maxX,
                maxRawY = target.maxY,
                rotationDeg = rot,
                minRawX = target.minX,
                minRawY = target.minY
            )
            val holdMs = cfg.quickScope.tapHoldMs.toLong().coerceAtLeast(18L)
            val ok = injectTapOnDevice(
                device = target,
                rawX = rawX,
                rawY = rawY,
                holdMs = holdMs,
                restoreSlot = 0,
                includeBtnTouch = true
            )
            if (!ok) {
                // Fallback via input tap so we know if evdev write failed
                val (sw, sh) = screenSizeProvider()
                val pxX = (sc.zoneCenterX * sw).toInt()
                val pxY = (sc.zoneCenterY * sh).toInt()
                val fbOk = runRootCommand("input tap $pxX $pxY")
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        lastStatus = if (fbOk) {
                            "Test 2X fallback ($pxX,$pxY) · evdev bị chặn"
                        } else {
                            "Lỗi Test 2X: không ghi được ${target.path}"
                        }
                    )
                }
            } else {
                val devShort = target.path.substringAfterLast("/")
                val tag = if (target.isVirtual) "uinput" else "phys"
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        detectedTouchDevice = "$devShort($tag)",
                        triggerCount = it.triggerCount + 1,
                        lastStatus = "Test 2X OK → $devShort($tag) rot=${rot}°"
                    )
                }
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
        writerStreams.values.forEach { runCatching { it.close() } }
        writerStreams.clear()
        writerProcs.values.forEach { runCatching { it.destroy() } }
        writerProcs.clear()
        discoveredDevices.clear()
        scope.cancel()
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

        // Remove stale devices that vanished (e.g. when auto_touch_accel stopped)
        val removed = discoveredDevices.keys.filter { it !in fresh.keys }
        for (path in removed) {
            discoveredDevices.remove(path)
            readerJobs.remove(path)?.cancel()
            readerProcs.remove(path)?.let { runCatching { it.destroy() } }
            writerStreams.remove(path)?.let { runCatching { it.close() } }
            writerProcs.remove(path)?.let { runCatching { it.destroy() } }
        }

        // Add or update active multi-touch devices and launch unbuffered raw readers
        for ((path, info) in fresh) {
            discoveredDevices[path] = info
            if (readerJobs[path]?.isActive != true) {
                readerJobs[path] = scope.launch {
                    runRawBinaryReaderLoop(info)
                }
            }
        }

        val preferred = pickInjectionTarget(fallbackPath = null)
        val summary = fresh.values.joinToString(", ") { d ->
            val short = d.path.substringAfterLast("/")
            if (d.isVirtual) "$short(uinput)" else short
        }
        val targetShort = preferred?.let {
            val s = it.path.substringAfterLast("/")
            if (it.isVirtual) "$s[uinput]" else s
        } ?: summary
        val rot = safeRotationDeg()

        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(
                rootAvailable = true,
                detectedTouchDevice = targetShort,
                lastStatus = "Root OK · Bơm→$targetShort · Rot ${rot}°"
            )
        }
    }

    /**
     * Picks the best device to inject our Slot-N tap:
     * - When `auto_touch_accel` is running, it grabs (`EVIOCGRAB`) the physical panel and exposes
     *   a virtual `uinput` touch device read directly by Android InputReader -> ALWAYS prefer virtual!
     * - Otherwise inject into the physical touch device (or the device currently emitting touch).
     */
    private fun pickInjectionTarget(fallbackPath: String?): TouchDeviceInfo? {
        val all = discoveredDevices.values.toList()
        if (all.isEmpty()) return null
        val now = System.currentTimeMillis()
        // Prefer an active virtual uinput touchscreen (e.g. auto_touch_accel's live output)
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
                        // bus: 0006 == BUS_VIRTUAL (uinput)
                        if (trimmed.contains("0006")) {
                            isVirtual = true
                        }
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
                    trimmed.startsWith("0030") -> {
                        hasTouchMajor = true
                    }
                    trimmed.startsWith("003a") -> {
                        hasPressure = true
                    }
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

    private fun getOrOpenWriter(devicePath: String): OutputStream? {
        val existingProc = writerProcs[devicePath]
        val existingStream = writerStreams[devicePath]
        if (existingProc != null && existingProc.isAlive && existingStream != null) {
            return existingStream
        }
        writerStreams.remove(devicePath)?.let { runCatching { it.close() } }
        writerProcs.remove(devicePath)?.let { runCatching { it.destroy() } }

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

    /**
     * Reads raw binary `struct input_event` directly via `su -c "cat /dev/input/eventX"`.
     * Zero 4KB stdio buffering, <0.2ms wake-up on every kernel SYN_REPORT!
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
                                if (devState.currentSlot == device.injectSlot) continue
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
                                if (devState.currentSlot == device.injectSlot) continue
                                val track = devState.slot(devState.currentSlot)
                                track.rawX = value
                                track.hasX = true
                            }
                            EvdevCoordMapper.ABS_MT_POSITION_Y -> {
                                if (devState.currentSlot == device.injectSlot) continue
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
     * Evaluates ALL active multi-touch slots on every SYN_REPORT so 2-finger/4-finger play
     * (left joystick on slot 0 + right fire drag on slot 1) ALWAYS triggers Quick-Scope!
     */
    private fun handleSynReport(device: TouchDeviceInfo, devState: DeviceState) {
        val nowEvent = System.currentTimeMillis()
        deviceLastEventMs[device.path] = nowEvent

        val bridgeState = OverlayRuntimeBridge.state.value
        if (!bridgeState.quickScopeArmed) return

        // If an ACTIVE virtual uinput touch device (auto_touch_accel) is emitting events,
        // skip the grabbed physical panel's duplicate stream and use the live uinput device.
        val preferredTarget = pickInjectionTarget(fallbackPath = device.path) ?: device
        if (preferredTarget.path != device.path &&
            preferredTarget.isVirtual &&
            !device.isVirtual &&
            (nowEvent - (deviceLastEventMs[preferredTarget.path] ?: 0L) < 5_000L)
        ) {
            return
        }

        val cfg = bridgeState.activeConfig
        val rot = safeRotationDeg()
        val spanX = (device.maxX - device.minX).coerceAtLeast(1).toFloat()
        val spanY = (device.maxY - device.minY).coerceAtLeast(1).toFloat()
        val aspect = if (rot == 90 || rot == 270) {
            max(spanX, spanY) / min(spanX, spanY)
        } else {
            min(spanX, spanY) / max(spanX, spanY)
        }.coerceIn(0.4f, 3.0f)

        val fz = cfg.fireZone
        val qs = cfg.quickScope

        for ((slotIdx, track) in devState.slots) {
            if (slotIdx == device.injectSlot) continue
            if (track.trackingId < 0 || track.trackingId >= EvdevCoordMapper.INJECT_TRACKING_BASE) continue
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

                // Slightly forgiving 1.18x radius so touches on the edge of the Fire button always count
                track.startedInFireZone = if (!fz.enabled) {
                    normX >= 0.50f
                } else {
                    TouchCurveEngine.isPointInZone(
                        normX = normX,
                        normY = normY,
                        centerX = fz.centerX,
                        centerY = fz.centerY,
                        radius = (fz.radius * 1.18f).coerceAtMost(0.32f),
                        aspectRatio = aspect
                    )
                }

                // Emit compact diagnostic telemetry (throttled) so user immediately sees hit/miss
                val nowDbg = System.currentTimeMillis()
                if (nowDbg - lastDebugEmitMs >= 160L) {
                    lastDebugEmitMs = nowDbg
                    val zoneTag = if (track.startedInFireZone) "TRONG BẮN" else "ngoài bắn"
                    val msg = String.format(
                        Locale.US,
                        "Chạm(%.2f,%.2f) %s · %d°",
                        normX,
                        normY,
                        zoneTag,
                        rot
                    )
                    OverlayRuntimeBridge.updateFromOverlay { it.copy(lastTouchDebug = msg) }
                }
            }

            if (!track.startedInFireZone || track.quickScopeFired) continue

            val upwardDragPx = (track.startNormY - normY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
            val totalDragPx = hypot(
                (normX - track.startNormX) * TouchCurveEngine.REF_LANDSCAPE_W.toFloat(),
                (normY - track.startNormY) * TouchCurveEngine.REF_LANDSCAPE_H.toFloat()
            )
            val shouldFire = qs.triggerDragPx <= 0 ||
                upwardDragPx >= qs.triggerDragPx.toFloat() ||
                (upwardDragPx > 1.0f && totalDragPx >= qs.triggerDragPx * 1.35f)
            if (!shouldFire) continue

            val now = System.currentTimeMillis()
            if (now - lastTriggerMs < qs.cooldownMs.toLong()) continue

            track.quickScopeFired = true
            lastTriggerMs = now

            val sc = cfg.scopeConfig
            val (scopeRawX, scopeRawY) = EvdevCoordMapper.hudNormToRaw(
                normX = sc.zoneCenterX,
                normY = sc.zoneCenterY,
                maxRawX = preferredTarget.maxX,
                maxRawY = preferredTarget.maxY,
                rotationDeg = rot,
                minRawX = preferredTarget.minX,
                minRawY = preferredTarget.minY
            )

            fireQuickScopeTapAsync(
                device = preferredTarget,
                scopeRawX = scopeRawX,
                scopeRawY = scopeRawY,
                delayMs = qs.triggerDelayMs.toLong(),
                holdMs = qs.tapHoldMs.toLong(),
                restoreSlot = devState.currentSlot
            )
            break
        }
    }

    private fun fireQuickScopeTapAsync(
        device: TouchDeviceInfo,
        scopeRawX: Int,
        scopeRawY: Int,
        delayMs: Long,
        holdMs: Long,
        restoreSlot: Int
    ) {
        scope.launch {
            if (delayMs > 0L) delay(delayMs)
            val ok = injectTapOnDevice(
                device = device,
                rawX = scopeRawX,
                rawY = scopeRawY,
                holdMs = holdMs,
                restoreSlot = restoreSlot,
                includeBtnTouch = false
            )
            val devShort = device.path.substringAfterLast("/")
            if (ok) {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(
                        detectedTouchDevice = if (device.isVirtual) "$devShort[uinput]" else devShort,
                        triggerCount = it.triggerCount + 1,
                        lastStatus = "Bật ngắm #${it.triggerCount + 1} (${delayMs}ms/${holdMs}ms · $devShort)"
                    )
                }
            } else {
                OverlayRuntimeBridge.updateFromOverlay {
                    it.copy(lastStatus = "Lỗi bơm chạm vào $devShort (kiểm tra quyền Root)")
                }
            }
        }
    }

    private suspend fun injectTapOnDevice(
        device: TouchDeviceInfo,
        rawX: Int,
        rawY: Int,
        holdMs: Long,
        restoreSlot: Int,
        includeBtnTouch: Boolean
    ): Boolean {
        val os = getOrOpenWriter(device.path) ?: return false
        val tid = trackingCounter.incrementAndGet().let {
            if (it > 30000) {
                trackingCounter.set(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)
                EvdevCoordMapper.INJECT_TRACKING_BASE + 1
            } else it
        }
        val downPacket = EvdevCoordMapper.buildSlot9DownPacket(
            rawX = rawX,
            rawY = rawY,
            trackingId = tid,
            restoreSlot = restoreSlot,
            injectSlot = device.injectSlot,
            includeBtnTouch = includeBtnTouch && device.hasBtnTouch,
            includeTouchMajor = device.hasTouchMajor,
            includePressure = device.hasPressure,
            is64Bit = is64BitKernel
        )
        val upPacket = EvdevCoordMapper.buildSlot9UpPacket(
            restoreSlot = restoreSlot,
            injectSlot = device.injectSlot,
            includeBtnTouch = includeBtnTouch && device.hasBtnTouch,
            is64Bit = is64BitKernel
        )
        return try {
            synchronized(os) {
                os.write(downPacket)
                os.flush()
            }
            delay(holdMs.coerceAtLeast(6L))
            synchronized(os) {
                os.write(upPacket)
                os.flush()
            }
            true
        } catch (_: Exception) {
            writerStreams.remove(device.path)?.let { runCatching { it.close() } }
            writerProcs.remove(device.path)?.let { runCatching { it.destroy() } }
            false
        }
    }
}
