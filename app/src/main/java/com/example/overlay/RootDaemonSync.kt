package com.example.overlay

import com.example.engine.TouchCurveEngine
import com.example.model.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class DaemonRootStatus(
    val rootAvailable: Boolean? = null,
    val isApplying: Boolean = false,
    val lastApplySuccess: Boolean? = null,
    val daemonEnabled: Boolean? = null,
    val daemonMode: String? = null,
    val statusSummary: String = "Đang kiểm tra trạng thái 98-auto-dpi.sh...",
    val lastAppliedAt: String = ""
)

/**
 * Direct KernelSU/Magisk Root sync bridge for /data/adb/service.d/98-auto-dpi.sh & /data/adb/auto_touch_accel.
 * Applies all 59 real keys + accel on/off + optional DPI/FPS straight into the live daemon without manual copy-paste.
 */
object RootDaemonSync {

    private const val SCRIPT_PATH = "/data/adb/service.d/98-auto-dpi.sh"

    suspend fun queryDaemonStatus(): DaemonRootStatus = withContext(Dispatchers.IO) {
        val scriptCheck = runRootCommand(
            "if [ -f $SCRIPT_PATH ]; then sh $SCRIPT_PATH status 2>&1; else echo '__MISSING_SCRIPT__'; fi",
            timeoutMs = 3500L
        )
        if (!scriptCheck.rootOk) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isApplying = false,
                lastApplySuccess = null,
                statusSummary = "Chưa cấp quyền Root (KernelSU/Magisk) cho TouchSwitch"
            )
        }
        val out = scriptCheck.output.trim()
        if (out.contains("__MISSING_SCRIPT__")) {
            return@withContext DaemonRootStatus(
                rootAvailable = true,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Root OK · Không tìm thấy $SCRIPT_PATH trên máy"
            )
        }

        val parsed = parseStatusOutput(out)
        val summary = buildString {
            append("Root OK · 98-auto-dpi.sh ")
            when (parsed.enabled) {
                true -> append("ĐANG BẬT (enabled=1)")
                false -> append("ĐANG TẮT (enabled=0)")
                null -> append("sẵn sàng")
            }
            parsed.mode?.let { append(" · mode=$it") }
            if (parsed.runningHint != null) {
                append(" · ${parsed.runningHint}")
            }
        }
        DaemonRootStatus(
            rootAvailable = true,
            isApplying = false,
            lastApplySuccess = null,
            daemonEnabled = parsed.enabled,
            daemonMode = parsed.mode,
            statusSummary = summary
        )
    }

    suspend fun applyConfigToDaemon(
        config: EngineConfig,
        reason: String
    ): DaemonRootStatus = withContext(Dispatchers.IO) {
        val applyCmd = TouchCurveEngine.generateShellCommand(config)
        val combinedCmd = buildString {
            append("if [ ! -f $SCRIPT_PATH ]; then echo '__MISSING_SCRIPT__'; exit 127; fi; ")
            append(applyCmd)
            append(" && echo '__APPLY_OK__' && sh $SCRIPT_PATH status 2>&1")
        }

        val result = runRootCommand(combinedCmd, timeoutMs = 6000L)
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

        if (!result.rootOk) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Không có quyền Root · Không thể tự nạp 98-auto-dpi.sh",
                lastAppliedAt = timeNow
            )
        }

        if (result.output.contains("__MISSING_SCRIPT__")) {
            return@withContext DaemonRootStatus(
                rootAvailable = true,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Root OK nhưng thiếu file $SCRIPT_PATH",
                lastAppliedAt = timeNow
            )
        }

        val appliedOk = result.exitCode == 0 && result.output.contains("__APPLY_OK__")
        val statusPart = result.output.substringAfter("__APPLY_OK__", result.output).trim()
        val parsed = parseStatusOutput(statusPart)

        if (appliedOk) {
            val stateLabel = if (config.enabled) "enabled=1" else "enabled=0"
            DaemonRootStatus(
                rootAvailable = true,
                isApplying = false,
                lastApplySuccess = true,
                daemonEnabled = parsed.enabled ?: config.enabled,
                daemonMode = parsed.mode ?: config.mode.key,
                statusSummary = "Đã nạp 59 khóa ($reason) · $stateLabel · mode=${parsed.mode ?: config.mode.key}",
                lastAppliedAt = timeNow
            )
        } else {
            val errSnippet = result.output.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("__") }
                .lastOrNull()
                ?.take(72)
                ?: "exit=${result.exitCode}"
            DaemonRootStatus(
                rootAvailable = true,
                isApplying = false,
                lastApplySuccess = false,
                daemonEnabled = parsed.enabled,
                daemonMode = parsed.mode,
                statusSummary = "Nạp 98-auto-dpi.sh lỗi ($errSnippet)",
                lastAppliedAt = timeNow
            )
        }
    }

    private data class ShellExecResult(
        val rootOk: Boolean,
        val exitCode: Int,
        val output: String
    )

    private data class ParsedStatus(
        val enabled: Boolean?,
        val mode: String?,
        val runningHint: String?
    )

    private fun parseStatusOutput(out: String): ParsedStatus {
        val lower = out.lowercase(Locale.US)
        val enabled = when {
            lower.contains("enabled=1") || lower.contains("accel: on") || lower.contains("running") -> true
            lower.contains("enabled=0") || lower.contains("accel: off") || lower.contains("stopped") -> false
            else -> null
        }
        val modeMatch = Regex("mode=([a-zA-Z0-9_-]+)").find(lower)
        val mode = modeMatch?.groupValues?.getOrNull(1)
        val runningHint = when {
            lower.contains("running") || lower.contains("pid") -> "auto_touch_accel đang chạy"
            lower.contains("stopped") || lower.contains("not running") -> "daemon tạm dừng"
            else -> null
        }
        return ParsedStatus(enabled = enabled, mode = mode, runningHint = runningHint)
    }

    private fun runRootCommand(cmd: String, timeoutMs: Long): ShellExecResult {
        return try {
            val proc = ProcessBuilder("su", "-c", cmd)
                .redirectErrorStream(true)
                .start()
            val sb = StringBuilder()
            val readerThread = Thread {
                try {
                    BufferedReader(InputStreamReader(proc.inputStream)).use { br ->
                        var line: String?
                        while (br.readLine().also { line = it } != null) {
                            if (sb.length < 4096) {
                                sb.appendLine(line)
                            }
                        }
                    }
                } catch (_: Throwable) {
                }
            }
            readerThread.start()
            val finished = proc.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) {
                proc.destroyForcibly()
                readerThread.join(200)
                return ShellExecResult(rootOk = true, exitCode = -1, output = "Timeout quá ${timeoutMs}ms")
            }
            readerThread.join(300)
            val exit = proc.exitValue()
            val output = sb.toString()
            val denied = exit == 13 || output.lowercase(Locale.US).let {
                it.contains("permission denied") && !it.contains("98-auto-dpi")
            }
            ShellExecResult(rootOk = !denied, exitCode = exit, output = output)
        } catch (e: Throwable) {
            ShellExecResult(rootOk = false, exitCode = -1, output = e.message ?: "su not found")
        }
    }
}
