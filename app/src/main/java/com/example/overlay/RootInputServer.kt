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
import java.util.concurrent.atomic.AtomicInteger

/**
 * Persistent Root `app_process` Touch Injection Daemon (`uid=0`).
 *
 * Launched once by [QuickScopeRootEngine] via:
 * `su -c "CLASSPATH='<apk>' app_process /system/bin com.example.overlay.RootInputServer"`
 *
 * Why this solves "Root OK yet Test 2X didn't open scope":
 * 1. Calls Android's internal `IInputManager.injectInputEvent` directly in <1ms using exact
 *    landscape screen pixels (identical to scrcpy / Mantis / adb input, 100% immune to kernel
 *    `evdev_write` rejection, `EVIOCGRAB` by `auto_touch_accel`, or subpixel scaling quirks).
 * 2. Also supports direct OS `FileOutputStream("/dev/input/eventX")` raw `evdev` Slot injection
 *    (eliminating `toybox cat` `sendfile` issues and reporting real `IOException` errors!).
 */
object RootInputServer {

    private const val INJECT_INPUT_EVENT_MODE_ASYNC = 0

    private var injectorTarget: Any? = null
    private var injectorMethod: Method? = null
    private var injectorName: String = "none"

    private val evdevStreams = HashMap<String, FileOutputStream>()
    private val trackingCounter = AtomicInteger(EvdevCoordMapper.INJECT_TRACKING_BASE + 1)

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
                    closeStreams()
                    println("BYE")
                    System.out.flush()
                    break
                }
                "TAP_TOUCH" -> handleInputManagerTap(parts, useStylus = false)
                "TAP_STYLUS" -> handleInputManagerTap(parts, useStylus = true)
                "TAP_EVDEV" -> handleDirectEvdevTap(parts)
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
            val fos = evdevStreams.getOrPut(devPath) { FileOutputStream(devPath) }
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
            fos.write(downPkt)
            fos.flush()
            Thread.sleep(holdMs)
            fos.write(upPkt)
            fos.flush()
            "OK EVDEV ${devPath.substringAfterLast("/")}"
        } catch (t: Throwable) {
            evdevStreams.remove(devPath)?.let { runCatching { it.close() } }
            "ERR evdev:${t.javaClass.simpleName}:${t.message ?: "write_fail"}"
        }
    }

    private fun closeStreams() {
        evdevStreams.values.forEach { runCatching { it.close() } }
        evdevStreams.clear()
    }
}
