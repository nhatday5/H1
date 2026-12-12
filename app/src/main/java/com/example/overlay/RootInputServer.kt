package com.example.overlay

import android.annotation.SuppressLint
import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.InputEvent
import android.view.MotionEvent
import java.io.BufferedReader
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.lang.reflect.Method
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Persistent Root `app_process` Touch Injection Daemon (`uid=0`).
 *
 * Launched once by [QuickScopeRootEngine] via:
 * `su -c "CLASSPATH='<apk>' app_process /system/bin com.example.overlay.RootInputServer"`
 *
 * Supports:
 * 1. Sub-1ms `IInputManager.injectInputEvent` Touch/Stylus taps (`TAP_TOUCH`, `TAP_STYLUS`).
 * 2. Direct OS `FileOutputStream("/dev/input/eventX")` raw `evdev` Slot-9 taps (`TAP_EVDEV`).
 * 3. Non-blocking 100Hz Active Steady-Climb Glide on dedicated Slot-8 (`START_STEADY_GLIDE`)
 *    or independent Stylus stream (`START_STYLUS_GLIDE`) with instant `<1ms` cancel (`STOP_STEADY_GLIDE`).
 */
object RootInputServer {

    private const val INJECT_INPUT_EVENT_MODE_ASYNC = 0

    private var injectorTarget: Any? = null
    private var injectorMethod: Method? = null
    private var injectorName: String = "none"

    private val evdevWriteLock = Any()
    private val evdevStreams = HashMap<String, FileOutputStream>()
    private val trackingCounter = AtomicInteger(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)
    private val steadyTrackingCounter = AtomicInteger(EvdevCoordMapper.STEADY_TRACKING_BASE + 1)

    // Non-blocking 100Hz Steady-Climb Glide worker state
    private val glideCancel = AtomicBoolean(false)
    private val glideGeneration = AtomicInteger(0)

    @JvmStatic
    fun main(args: Array<String>) {
        runCatching {
            if (Looper.getMainLooper() == null) {
                Looper.prepareMainLooper()
            }
        }
        resolveInputManager()
        println("READY $injectorName")
        System.out.flush()

        val reader = BufferedReader(InputStreamReader(System.`in`))
        while (true) {
            val line = reader.readLine() ?: break
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val parts = trimmed.split(' ')
            val cmd = parts[0]

            val reply = when (cmd) {
                "PING" -> "PONG $injectorName"
                "QUIT" -> {
                    glideCancel.set(true)
                    glideGeneration.incrementAndGet()
                    closeStreams()
                    println("BYE")
                    System.out.flush()
                    break
                }
                "TAP_TOUCH" -> handleInputManagerTap(parts, useStylus = false)
                "TAP_STYLUS" -> handleInputManagerTap(parts, useStylus = true)
                "TAP_EVDEV" -> handleDirectEvdevTap(parts)
                "START_STEADY_GLIDE" -> handleStartEvdevGlide(parts)
                "START_STYLUS_GLIDE" -> handleStartStylusGlide(parts)
                "STOP_STEADY_GLIDE" -> {
                    glideCancel.set(true)
                    glideGeneration.incrementAndGet()
                    "OK GLIDE_STOP"
                }
                else -> "ERR unknown_cmd:$cmd"
            }
            println(reply)
            System.out.flush()
        }
        closeStreams()
    }

    @SuppressLint("PrivateApi", "DiscouragedPrivateApi")
    private fun resolveInputManager() {
        // Tier 1: Android 14+ (API 34+) InputManagerGlobal.getInstance()
        try {
            val cls = Class.forName("android.hardware.input.InputManagerGlobal")
            val getInstance = cls.getDeclaredMethod("getInstance")
            getInstance.isAccessible = true
            val instance = getInstance.invoke(null)
            if (instance != null) {
                val inject = cls.getMethod("injectInputEvent", InputEvent::class.java, Int::class.javaPrimitiveType)
                injectorTarget = instance
                injectorMethod = inject
                injectorName = "InputManagerGlobal"
                return
            }
        } catch (_: Throwable) {
        }

        // Tier 2: Android 7-13 (API 24-33) InputManager.getInstance()
        try {
            val cls = Class.forName("android.hardware.input.InputManager")
            val getInstance = cls.getDeclaredMethod("getInstance")
            getInstance.isAccessible = true
            val instance = getInstance.invoke(null)
            if (instance != null) {
                val inject = cls.getMethod("injectInputEvent", InputEvent::class.java, Int::class.javaPrimitiveType)
                injectorTarget = instance
                injectorMethod = inject
                injectorName = "InputManager"
                return
            }
        } catch (_: Throwable) {
        }

        // Tier 3: Direct Binder ServiceManager.getService("input") -> IInputManager.Stub.asInterface
        try {
            val smCls = Class.forName("android.os.ServiceManager")
            val getService = smCls.getMethod("getService", String::class.java)
            val binder = getService.invoke(null, "input")
            if (binder != null) {
                val stubCls = Class.forName("android.hardware.input.IInputManager\$Stub")
                val asInterface = stubCls.getMethod("asInterface", android.os.IBinder::class.java)
                val iim = asInterface.invoke(null, binder)
                if (iim != null) {
                    val inject = iim.javaClass.getMethod("injectInputEvent", InputEvent::class.java, Int::class.javaPrimitiveType)
                    injectorTarget = iim
                    injectorMethod = inject
                    injectorName = "IInputManager"
                    return
                }
            }
        } catch (_: Throwable) {
        }

        injectorName = "unavailable"
    }

    private fun handleInputManagerTap(parts: List<String>, useStylus: Boolean): String {
        val target = injectorTarget
        val method = injectorMethod
        if (target == null || method == null) {
            return "ERR input_manager_unavailable"
        }
        val x = parts.getOrNull(1)?.toFloatOrNull() ?: return "ERR bad_x"
        val y = parts.getOrNull(2)?.toFloatOrNull() ?: return "ERR bad_y"
        val holdMs = (parts.getOrNull(3)?.toLongOrNull() ?: 28L).coerceIn(8L, 120L)

        return try {
            val downTime = SystemClock.uptimeMillis()
            val prop = MotionEvent.PointerProperties().apply {
                id = 0
                toolType = if (useStylus) MotionEvent.TOOL_TYPE_STYLUS else MotionEvent.TOOL_TYPE_FINGER
            }
            val coord = MotionEvent.PointerCoords().apply {
                this.x = x
                this.y = y
                pressure = 1.0f
                size = 1.0f
            }
            val source = if (useStylus) InputDevice.SOURCE_STYLUS else InputDevice.SOURCE_TOUCHSCREEN
            val downEv = MotionEvent.obtain(
                downTime,
                downTime,
                MotionEvent.ACTION_DOWN,
                1,
                arrayOf(prop),
                arrayOf(coord),
                0,
                0,
                1.0f,
                1.0f,
                0,
                0,
                source,
                0
            )
            val okDown = (method.invoke(target, downEv, INJECT_INPUT_EVENT_MODE_ASYNC) as? Boolean) ?: true
            downEv.recycle()

            Thread.sleep(holdMs)

            val upTime = SystemClock.uptimeMillis()
            val upEv = MotionEvent.obtain(
                downTime,
                upTime,
                MotionEvent.ACTION_UP,
                1,
                arrayOf(prop),
                arrayOf(coord),
                0,
                0,
                1.0f,
                1.0f,
                0,
                0,
                source,
                0
            )
            val okUp = (method.invoke(target, upEv, INJECT_INPUT_EVENT_MODE_ASYNC) as? Boolean) ?: true
            upEv.recycle()

            val tag = if (useStylus) "STYLUS" else "TOUCH"
            if (okDown && okUp) {
                "OK $tag ${x.toInt()},${y.toInt()}"
            } else {
                "ERR ${tag}_rejected($okDown,$okUp)"
            }
        } catch (t: Throwable) {
            "ERR ${t.javaClass.simpleName}:${t.message ?: "inject_fail"}"
        }
    }

    private fun handleDirectEvdevTap(parts: List<String>): String {
        val devPath = parts.getOrNull(1) ?: return "ERR bad_dev"
        val rawX = parts.getOrNull(2)?.toIntOrNull() ?: return "ERR bad_rx"
        val rawY = parts.getOrNull(3)?.toIntOrNull() ?: return "ERR bad_ry"
        val holdMs = (parts.getOrNull(4)?.toLongOrNull() ?: 28L).coerceIn(8L, 120L)
        val injectSlot = (parts.getOrNull(5)?.toIntOrNull() ?: EvdevCoordMapper.INJECT_SLOT).coerceIn(1, 15)
        val restoreSlot = (parts.getOrNull(6)?.toIntOrNull() ?: 0).coerceIn(0, 15)
        val includeBtnTouch = (parts.getOrNull(7)?.toIntOrNull() ?: 0) == 1
        val includeTouchMajor = (parts.getOrNull(8)?.toIntOrNull() ?: 1) == 1
        val includePressure = (parts.getOrNull(9)?.toIntOrNull() ?: 0) == 1
        val is64Bit = (parts.getOrNull(10)?.toIntOrNull() ?: 1) == 1

        return try {
            val tid = trackingCounter.incrementAndGet().let {
                if (it > 30000) {
                    trackingCounter.set(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)
                    EvdevCoordMapper.INJECT_TRACKING_BASE + 1
                } else it
            }
            val downPkt = EvdevCoordMapper.buildSlot9DownPacket(
                rawX = rawX,
                rawY = rawY,
                trackingId = tid,
                restoreSlot = restoreSlot,
                injectSlot = injectSlot,
                includeBtnTouch = includeBtnTouch,
                includeTouchMajor = includeTouchMajor,
                includePressure = includePressure,
                is64Bit = is64Bit
            )
            val upPkt = EvdevCoordMapper.buildSlot9UpPacket(
                restoreSlot = restoreSlot,
                injectSlot = injectSlot,
                includeBtnTouch = includeBtnTouch,
                is64Bit = is64Bit
            )
            writeEvdevPacket(devPath, downPkt)
            Thread.sleep(holdMs)
            writeEvdevPacket(devPath, upPkt)
            "OK EVDEV ${devPath.substringAfterLast("/")}"
        } catch (t: Throwable) {
            closeEvdevStream(devPath)
            "ERR evdev:${t.javaClass.simpleName}:${t.message ?: "write_fail"}"
        }
    }

    /**
     * Non-blocking 100Hz (10ms tick) Slot-8 constant-velocity upward glide on raw evdev.
     * Immediately returns "OK GLIDE_EVDEV" so STOP_STEADY_GLIDE can cancel it in <1ms!
     */
    private fun handleStartEvdevGlide(parts: List<String>): String {
        val devPath = parts.getOrNull(1) ?: return "ERR bad_dev"
        val startRawX = parts.getOrNull(2)?.toIntOrNull() ?: return "ERR bad_sx"
        val startRawY = parts.getOrNull(3)?.toIntOrNull() ?: return "ERR bad_sy"
        val endRawX = parts.getOrNull(4)?.toIntOrNull() ?: return "ERR bad_ex"
        val endRawY = parts.getOrNull(5)?.toIntOrNull() ?: return "ERR bad_ey"
        val durationMs = (parts.getOrNull(6)?.toLongOrNull() ?: 1100L).coerceIn(80L, 2600L)
        val glideSlot = (parts.getOrNull(7)?.toIntOrNull() ?: EvdevCoordMapper.STEADY_GLIDE_SLOT).coerceIn(1, 15)
        val restoreSlot = (parts.getOrNull(8)?.toIntOrNull() ?: 0).coerceIn(0, 15)
        val includeBtnTouch = (parts.getOrNull(9)?.toIntOrNull() ?: 0) == 1
        val includeTouchMajor = (parts.getOrNull(10)?.toIntOrNull() ?: 1) == 1
        val includePressure = (parts.getOrNull(11)?.toIntOrNull() ?: 0) == 1
        val is64Bit = (parts.getOrNull(12)?.toIntOrNull() ?: 1) == 1
        val cycleMs = (parts.getOrNull(13)?.toLongOrNull() ?: durationMs).coerceIn(120L, 2600L)

        // Pre-verify device stream can be opened before returning OK
        try {
            synchronized(evdevWriteLock) {
                evdevStreams.getOrPut(devPath) { FileOutputStream(devPath) }
            }
        } catch (t: Throwable) {
            return "ERR evdev_open:${t.javaClass.simpleName}"
        }

        val myGen = glideGeneration.incrementAndGet()
        glideCancel.set(false)

        fun nextSteadyTid(): Int = steadyTrackingCounter.incrementAndGet().let {
            if (it >= EvdevCoordMapper.INJECT_TRACKING_BASE - 10) {
                steadyTrackingCounter.set(EvdevCoordMapper.STEADY_TRACKING_BASE + 1)
                EvdevCoordMapper.STEADY_TRACKING_BASE + 1
            } else it
        }

        val worker = Thread {
            var downSent = false
            try {
                fun emitDown() {
                    val downPkt = EvdevCoordMapper.buildSlot9DownPacket(
                        rawX = startRawX,
                        rawY = startRawY,
                        trackingId = nextSteadyTid(),
                        restoreSlot = restoreSlot,
                        injectSlot = glideSlot,
                        includeBtnTouch = includeBtnTouch,
                        includeTouchMajor = includeTouchMajor,
                        includePressure = includePressure,
                        is64Bit = is64Bit
                    )
                    writeEvdevPacket(devPath, downPkt)
                    downSent = true
                }

                fun emitUp() {
                    if (!downSent) return
                    val upPkt = EvdevCoordMapper.buildSlot9UpPacket(
                        restoreSlot = restoreSlot,
                        injectSlot = glideSlot,
                        includeBtnTouch = includeBtnTouch,
                        is64Bit = is64Bit
                    )
                    writeEvdevPacket(devPath, upPkt)
                    downSent = false
                }

                emitDown()

                val stepMs = 10L // 100Hz 2-stage anti-heavy glide + seamless ratchet
                val startTime = SystemClock.uptimeMillis()
                var lastTick = startTime
                var cycleProgress = 0f

                while (!glideCancel.get() && glideGeneration.get() == myGen) {
                    val now = SystemClock.uptimeMillis()
                    val totalElapsed = now - startTime
                    if (totalElapsed >= durationMs) break

                    val dt = (now - lastTick).coerceIn(1L, 40L)
                    lastTick = now

                    // Stage-1 Anti-Heavy Surge (first 220ms = Bullets #2-#5): 1.28x punch to defeat chest magnet
                    val stageBoost = if (totalElapsed < 220L) 1.28f else 1.00f
                    cycleProgress += (dt.toFloat() / cycleMs.toFloat()) * stageBoost

                    val clamped = cycleProgress.coerceIn(0f, 1f)
                    val curX = (startRawX + (endRawX - startRawX) * clamped).toInt()
                    val curY = (startRawY + (endRawY - startRawY) * clamped).toInt()
                    val movePkt = EvdevCoordMapper.buildGlideMovePacket(
                        rawX = curX,
                        rawY = curY,
                        restoreSlot = restoreSlot,
                        glideSlot = glideSlot,
                        is64Bit = is64Bit
                    )
                    writeEvdevPacket(devPath, movePkt)

                    if (cycleProgress >= 1f) {
                        if (totalElapsed + 25L < durationMs && !glideCancel.get() && glideGeneration.get() == myGen) {
                            // Seamless Ratchet: lift 4ms and continue lifting smoothly from startY!
                            emitUp()
                            Thread.sleep(4L)
                            if (glideCancel.get() || glideGeneration.get() != myGen) break
                            cycleProgress = 0f
                            lastTick = SystemClock.uptimeMillis()
                            emitDown()
                        } else {
                            break
                        }
                    } else {
                        Thread.sleep(stepMs)
                    }
                }
            } catch (_: Throwable) {
                closeEvdevStream(devPath)
            } finally {
                if (downSent) {
                    runCatching {
                        val upPkt = EvdevCoordMapper.buildSlot9UpPacket(
                            restoreSlot = restoreSlot,
                            injectSlot = glideSlot,
                            includeBtnTouch = includeBtnTouch,
                            is64Bit = is64Bit
                        )
                        writeEvdevPacket(devPath, upPkt)
                    }
                }
            }
        }
        worker.isDaemon = true
        worker.start()

        return "OK GLIDE_EVDEV ${devPath.substringAfterLast("/")} slot=$glideSlot ${durationMs}ms"
    }

    /**
     * Non-blocking 100Hz Stylus glide via IInputManager.
     * Used for standalone "⚡ Test Kéo Đều" and as fallback when evdev write isn't available.
     */
    private fun handleStartStylusGlide(parts: List<String>): String {
        val target = injectorTarget
        val method = injectorMethod
        if (target == null || method == null) {
            return "ERR input_manager_unavailable"
        }
        val startX = parts.getOrNull(1)?.toFloatOrNull() ?: return "ERR bad_sx"
        val startY = parts.getOrNull(2)?.toFloatOrNull() ?: return "ERR bad_sy"
        val endX = parts.getOrNull(3)?.toFloatOrNull() ?: return "ERR bad_ex"
        val endY = parts.getOrNull(4)?.toFloatOrNull() ?: return "ERR bad_ey"
        val durationMs = (parts.getOrNull(5)?.toLongOrNull() ?: 1100L).coerceIn(80L, 2600L)
        val useTouch = (parts.getOrNull(6)?.toIntOrNull() ?: 0) == 1
        val cycleMs = (parts.getOrNull(7)?.toLongOrNull() ?: durationMs).coerceIn(120L, 2600L)

        val myGen = glideGeneration.incrementAndGet()
        glideCancel.set(false)

        val worker = Thread {
            var strokeDownTime = SystemClock.uptimeMillis()
            val prop = MotionEvent.PointerProperties().apply {
                id = 0
                toolType = if (useTouch) MotionEvent.TOOL_TYPE_FINGER else MotionEvent.TOOL_TYPE_STYLUS
            }
            val source = if (useTouch) InputDevice.SOURCE_TOUCHSCREEN else InputDevice.SOURCE_STYLUS
            var curX = startX
            var curY = startY
            var downSent = false

            fun sendEvent(action: Int, x: Float, y: Float) {
                val coord = MotionEvent.PointerCoords().apply {
                    this.x = x
                    this.y = y
                    pressure = 1.0f
                    size = 1.0f
                }
                val ev = MotionEvent.obtain(
                    strokeDownTime,
                    SystemClock.uptimeMillis(),
                    action,
                    1,
                    arrayOf(prop),
                    arrayOf(coord),
                    0,
                    0,
                    1.0f,
                    1.0f,
                    0,
                    0,
                    source,
                    0
                )
                try {
                    method.invoke(target, ev, INJECT_INPUT_EVENT_MODE_ASYNC)
                } finally {
                    ev.recycle()
                }
            }

            try {
                val startTime = SystemClock.uptimeMillis()
                strokeDownTime = startTime
                sendEvent(MotionEvent.ACTION_DOWN, startX, startY)
                downSent = true

                val stepMs = 10L // 100Hz 2-stage smooth glide + ratchet
                var lastTick = startTime
                var cycleProgress = 0f

                while (!glideCancel.get() && glideGeneration.get() == myGen) {
                    val now = SystemClock.uptimeMillis()
                    val totalElapsed = now - startTime
                    if (totalElapsed >= durationMs) break

                    val dt = (now - lastTick).coerceIn(1L, 40L)
                    lastTick = now

                    val stageBoost = if (totalElapsed < 220L) 1.28f else 1.00f
                    cycleProgress += (dt.toFloat() / cycleMs.toFloat()) * stageBoost

                    val clamped = cycleProgress.coerceIn(0f, 1f)
                    curX = startX + (endX - startX) * clamped
                    curY = startY + (endY - startY) * clamped
                    sendEvent(MotionEvent.ACTION_MOVE, curX, curY)

                    if (cycleProgress >= 1f) {
                        if (totalElapsed + 25L < durationMs && !glideCancel.get() && glideGeneration.get() == myGen) {
                            sendEvent(MotionEvent.ACTION_UP, curX, curY)
                            downSent = false
                            Thread.sleep(4L)
                            if (glideCancel.get() || glideGeneration.get() != myGen) break
                            cycleProgress = 0f
                            strokeDownTime = SystemClock.uptimeMillis()
                            lastTick = strokeDownTime
                            curX = startX
                            curY = startY
                            sendEvent(MotionEvent.ACTION_DOWN, startX, startY)
                            downSent = true
                        } else {
                            break
                        }
                    } else {
                        Thread.sleep(stepMs)
                    }
                }
            } catch (_: Throwable) {
            } finally {
                if (downSent) {
                    runCatching { sendEvent(MotionEvent.ACTION_UP, curX, curY) }
                }
            }
        }
        worker.isDaemon = true
        worker.start()

        val tag = if (useTouch) "TOUCH" else "STYLUS"
        return "OK GLIDE_$tag ${startX.toInt()},${startY.toInt()}→${endX.toInt()},${endY.toInt()}"
    }

    private fun writeEvdevPacket(devPath: String, packet: ByteArray) {
        synchronized(evdevWriteLock) {
            val fos = evdevStreams.getOrPut(devPath) { FileOutputStream(devPath) }
            fos.write(packet)
            fos.flush()
        }
    }

    private fun closeEvdevStream(devPath: String) {
        synchronized(evdevWriteLock) {
            evdevStreams.remove(devPath)?.let { runCatching { it.close() } }
        }
    }

    private fun closeStreams() {
        synchronized(evdevWriteLock) {
            evdevStreams.values.forEach { runCatching { it.close() } }
            evdevStreams.clear()
        }
    }
}
