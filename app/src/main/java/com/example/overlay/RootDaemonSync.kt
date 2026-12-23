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
    val isCheckingRoot: Boolean = false,
    val isApplying: Boolean = false,
    val lastApplySuccess: Boolean? = null,
    val daemonEnabled: Boolean? = null,
    val daemonMode: String? = null,
    val rootProviderLabel: String = "",
    val statusSummary: String = "Đang xác thực quyền Root (uid=0)...",
    val lastAppliedAt: String = ""
)

/**
 * Direct KernelSU/Magisk/APatch Root verification & sync bridge for /data/adb/service.d/98-auto-dpi.sh
 * and /data/adb/auto_touch_accel.
 *
 * Strictly fail-closed: Root mode can ONLY be entered when `su -c id` returns `uid=0` with exit code 0!
 */
object RootDaemonSync {

    private const val SCRIPT_PATH = "/data/adb/service.d/98-auto-dpi.sh"

    /**
     * Strictly verifies real superuser (`uid=0`) permission via `su -c "id"`.
     * Returns true ONLY if `su` succeeds with exitCode == 0 and output contains `uid=0`.
     */
    suspend fun verifyRootGranted(): Boolean = withContext(Dispatchers.IO) {
        val check = runRootCommand("id", timeoutMs = 4500L)
        check.rootOk && check.exitCode == 0 && check.output.contains("uid=0")
    }

    suspend fun queryDaemonStatus(): DaemonRootStatus = withContext(Dispatchers.IO) {
        // Step 1: Strict fail-closed uid=0 check
        val idCheck = runRootCommand("id", timeoutMs = 4500L)
        val hasUid0 = idCheck.rootOk && idCheck.exitCode == 0 && idCheck.output.contains("uid=0")
        if (!hasUid0) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = null,
                rootProviderLabel = "",
                statusSummary = "Chưa được cấp quyền Root (su / uid=0) · Chế độ Root đang KHÓA"
            )
        }

        // Step 2: Query Root manager + 98-auto-dpi.sh daemon status
        val scriptCheck = runRootCommand(
            "su -v 2>/dev/null; echo '__SEP__'; if [ -f $SCRIPT_PATH ]; then sh $SCRIPT_PATH status 2>&1; else echo '__MISSING_SCRIPT__'; fi",
            timeoutMs = 4000L
        )
        val raw = scriptCheck.output.trim()
        val versionLine = raw.substringBefore("__SEP__", "").trim()
        val statusOut = raw.substringAfter("__SEP__", raw).trim()
        val provider = detectRootProvider(versionLine)

        if (statusOut.contains("__MISSING_SCRIPT__")) {
            return@withContext DaemonRootStatus(
                rootAvailable = true,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = null,
                rootProviderLabel = provider,
                statusSummary = "Root OK ($provider · uid=0) · Chưa cài $SCRIPT_PATH"
            )
        }

        val parsed = parseStatusOutput(statusOut)
        val summary = buildString {
            append("Root OK ($provider · uid=0) · 98-auto-dpi.sh ")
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
            isCheckingRoot = false,
            isApplying = false,
            lastApplySuccess = null,
            daemonEnabled = parsed.enabled,
            daemonMode = parsed.mode,
            rootProviderLabel = provider,
            statusSummary = summary
        )
    }

    suspend fun applyConfigToDaemon(
        config: EngineConfig,
        reason: String
    ): DaemonRootStatus = withContext(Dispatchers.IO) {
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

        // Strict fail-closed uid=0 check before applying
        val idCheck = runRootCommand("id", timeoutMs = 4000L)
        val hasUid0 = idCheck.rootOk && idCheck.exitCode == 0 && idCheck.output.contains("uid=0")
        if (!hasUid0) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Không có quyền Root (uid=0) · Không thể nạp 98-auto-dpi.sh",
                lastAppliedAt = timeNow
            )
        }

        val applyCmd = TouchCurveEngine.generateShellCommand(config, isRootMode = true)
        val combinedCmd = buildString {
            append("if [ ! -f $SCRIPT_PATH ]; then echo '__MISSING_SCRIPT__'; exit 127; fi; ")
            append(applyCmd)
            append(" && echo '__APPLY_OK__' && sh $SCRIPT_PATH status 2>&1")
        }

        val result = runRootCommand(combinedCmd, timeoutMs = 6500L)

        if (!result.rootOk) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Quyền Root bị từ chối · Không thể tự nạp 98-auto-dpi.sh",
                lastAppliedAt = timeNow
            )
        }

        if (result.output.contains("__MISSING_SCRIPT__")) {
            return@withContext DaemonRootStatus(
                rootAvailable = true,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                statusSummary = "Root OK (uid=0) nhưng thiếu file $SCRIPT_PATH",
                lastAppliedAt = timeNow
            )
        }

        val appliedOk = result.exitCode == 0 && result.output.contains("__APPLY_OK__")
        val statusPart = result.output.substringAfter("__APPLY_OK__", result.output).trim()
        val parsed = parseStatusOutput(statusPart)

        if (appliedOk) {
            val stateLabel = if (config.enabled) "enabled=1" else "enabled=0"
            val proTag = if (config.rootHeadshotPro.enabled) " + Root Pro" else ""
            DaemonRootStatus(
                rootAvailable = true,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = true,
                daemonEnabled = parsed.enabled ?: config.enabled,
                daemonMode = parsed.mode ?: config.mode.key,
                statusSummary = "Đã nạp 59 khóa$proTag ($reason) · $stateLabel · mode=${parsed.mode ?: config.mode.key}",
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
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                daemonEnabled = parsed.enabled,
                daemonMode = parsed.mode,
                statusSummary = "Nạp 98-auto-dpi.sh lỗi ($errSnippet)",
                lastAppliedAt = timeNow
            )
        }
    }

    private fun detectRootProvider(versionLine: String): String {
        val lower = versionLine.lowercase(Locale.US)
        return when {
            lower.contains("kernelsu") || lower.contains("ksu") -> "KernelSU"
            lower.contains("apatch") -> "APatch"
            lower.contains("magisk") -> "Magisk"
            else -> "Root su"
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
                return ShellExecResult(rootOk = false, exitCode = -1, output = "Timeout quá ${timeoutMs}ms")
            }
            readerThread.join(300)
            val exit = proc.exitValue()
            val output = sb.toString()
            val lower = output.lowercase(Locale.US)
            val denied = exit == 13 || exit == 126 || exit == 127 || (
                (lower.contains("permission denied") || lower.contains("not found") || lower.contains("inaccessible")) &&
                    !lower.contains("98-auto-dpi")
                )
            ShellExecResult(rootOk = !denied, exitCode = exit, output = output)
        } catch (e: Throwable) {
            ShellExecResult(rootOk = false, exitCode = -1, output = e.message ?: "su not found")
        }
    }
}
