package com.example.overlay

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

/**
 * Official Android AccessibilityService powering No-Root mode.
 *
 * Uses Android's standard `dispatchGesture` API (API 24+, no Root required) so unrooted devices
 * can trigger calibrated Quick-Scope 2X taps and smooth Steady-Climb upward glides directly from
 * the Floating Overlay controls.
 */
class TouchAssistAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: TouchAssistAccessibilityService? = null

        fun isConnected(): Boolean = instance != null

        fun isEnabledInSettings(context: Context): Boolean {
            if (instance != null) return true
            return runCatching {
                val enabledServices = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                ) ?: return false
                val target = "${context.packageName}/${TouchAssistAccessibilityService::class.java.name}"
                val shortTarget = "${context.packageName}/.overlay.TouchAssistAccessibilityService"
                enabledServices.contains(target) || enabledServices.contains(shortTarget)
            }.getOrDefault(false)
        }

        fun performTap(x: Float, y: Float, holdMs: Long = 28L, onDone: ((Boolean) -> Unit)? = null): Boolean {
            val svc = instance ?: return false
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
            val path = Path().apply { moveTo(x, y) }
            val stroke = GestureDescription.StrokeDescription(path, 0L, holdMs.coerceIn(18L, 120L))
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            return svc.dispatchGesture(
                gesture,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        onDone?.invoke(true)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        onDone?.invoke(false)
                    }
                },
                null
            )
        }

        fun performSteadyGlide(
            startX: Float,
            startY: Float,
            endX: Float,
            endY: Float,
            durationMs: Long = 380L,
            onDone: ((Boolean) -> Unit)? = null
        ): Boolean {
            val svc = instance ?: return false
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(endX, endY)
            }
            val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs.coerceIn(120L, 1200L))
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            return svc.dispatchGesture(
                gesture,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        onDone?.invoke(true)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        onDone?.invoke(false)
                    }
                },
                null
            )
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(
                accessibilityConnected = true,
                lastStatus = if (it.executionMode == com.example.model.DeviceExecutionMode.NO_ROOT) {
                    "Trợ năng Không Root: Sẵn sàng"
                } else {
                    it.lastStatus
                }
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Least-privilege: we do not inspect or read screen text/content.
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        OverlayRuntimeBridge.updateFromOverlay {
            it.copy(accessibilityConnected = false)
        }
        super.onDestroy()
    }
}
