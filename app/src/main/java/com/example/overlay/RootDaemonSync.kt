package com.example.overlay

import com.example.engine.TouchCurveEngine
import com.example.model.DaemonCombatPreset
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
    val uninstallGuardActive: Boolean = false,
    val rootProviderLabel: String = "",
    val statusSummary: String = "Đang xác thực quyền Root (uid=0)...",
    val lastAppliedAt: String = ""
)

/**
 * Direct KernelSU/Magisk/APatch Root verification & sync bridge for /data/adb/service.d/98-auto-dpi.sh
 * and /data/adb/auto_touch_accel.
 *
 * - Strictly fail-closed: Root mode can ONLY be entered when `su -c id` returns `uid=0` with exit code 0!
 * - App-Scoped Safety Guard: Installs a lightweight self-cleaning watchdog (`/data/adb/service.d/99-touchswitch-app-guard.sh`)
 *   that continuously checks whether TouchSwitch is still installed. The moment the user uninstalls the app,
 *   the watchdog automatically resets `98-auto-dpi.sh accel off`, restores stock device DPI (`wm density reset`),
 *   restores original `pointer_speed`, and deletes itself.
 */
object RootDaemonSync {

    const val DEFAULT_APP_PACKAGE = "com.aistudio.touchswitch.kxrpqm"
    private const val SCRIPT_PATH = "/data/adb/service.d/98-auto-dpi.sh"
    private const val GUARD_SCRIPT_PATH = "/data/adb/service.d/99-touchswitch-app-guard.sh"
    private const val GUARD_DIR = "/data/adb/auto_touch_accel"
    private const val GUARD_PID_PATH = "$GUARD_DIR/.touchswitch_guard.pid"
    private const val BACKUP_PATH = "$GUARD_DIR/.touchswitch_stock_backup"

    /**
     * Generates a self-cleaning POSIX `/system/bin/sh` uninstall watchdog script.
     * Runs in background and on boot (`service.d`). If [packageName] is uninstalled,
     * immediately rolls back daemon sensitivity, DPI (`wm density reset`), and `pointer_speed`,
     * then deletes itself so zero persistent modification remains on the device.
     */
    fun buildUninstallGuardScript(packageName: String = DEFAULT_APP_PACKAGE): String {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
            .ifBlank { DEFAULT_APP_PACKAGE }
        return """#!/system/bin/sh
PKG="$safePkg"
DAEMON="$SCRIPT_PATH"
BACKUP="$BACKUP_PATH"
PIDFILE="$GUARD_PID_PATH"
SELF="$GUARD_SCRIPT_PATH"

mkdir -p "$GUARD_DIR" 2>/dev/null || true

# Avoid duplicate guard processes
if [ -f "${'$'}PIDFILE" ]; then
  OLD_PID=${'$'}(cat "${'$'}PIDFILE" 2>/dev/null)
  if [ -n "${'$'}OLD_PID" ] && [ "${'$'}OLD_PID" != "${'$'}${'$'}" ] && kill -0 "${'$'}OLD_PID" 2>/dev/null; then
    kill "${'$'}OLD_PID" 2>/dev/null || true
  fi
fi
echo "${'$'}${'$'}" > "${'$'}PIDFILE"

# Wait for Android boot & PackageManager readiness when started from service.d
BOOT_WAIT=0
while [ "${'$'}(getprop sys.boot_completed 2>/dev/null)" != "1" ] && [ "${'$'}BOOT_WAIT" -lt 45 ]; do
  sleep 2
  BOOT_WAIT=${'$'}((BOOT_WAIT + 1))
done
sleep 3

is_app_installed() {
  if pm path "${'$'}PKG" 2>/dev/null | grep -q "package:"; then
    return 0
  fi
  if [ -d "/data/data/${'$'}PKG" ] || [ -d "/data/user/0/${'$'}PKG" ]; then
    return 0
  fi
  return 1
}

rollback_to_stock() {
  ORIG_PTR="0"
  if [ -f "${'$'}BACKUP" ]; then
    SAVED=${'$'}(grep '^pointer_speed=' "${'$'}BACKUP" 2>/dev/null | head -n 1 | cut -d= -f2)
    case "${'$'}SAVED" in
      ''|*[!0-9-]*) ORIG_PTR="0" ;;
      *) ORIG_PTR="${'$'}SAVED" ;;
    esac
  fi
  if [ -f "${'$'}DAEMON" ]; then
    sh "${'$'}DAEMON" accel off 2>/dev/null || true
    sh "${'$'}DAEMON" tune g_mid=1.00 sustain_up_gain=1.00 cam_gain_low=1.00 cam_gain_high=1.00 gain_x=1.00 gain_y_base=1.00 gain_y_max=1.00 gain_y_down=1.00 break_boost=1.00 brake_gain=1.00 down_boost_max=1.00 strafe_x_boost=1.00 2>/dev/null || true
  fi
  wm density reset 2>/dev/null || true
  settings put system pointer_speed "${'$'}ORIG_PTR" 2>/dev/null || true
  rm -f "${'$'}PIDFILE" "${'$'}BACKUP" "${'$'}SELF" 2>/dev/null || true
}

while true; do
  if ! is_app_installed; then
    sleep 2
    if ! is_app_installed; then
      rollback_to_stock
      exit 0
    fi
  fi
  sleep 10
done
"""
    }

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
                uninstallGuardActive = false,
                rootProviderLabel = "",
                statusSummary = "Chưa được cấp quyền Root (su / uid=0) · Chế độ Root đang KHÓA"
            )
        }

        // Step 2: Query Root manager + 98-auto-dpi.sh daemon status + uninstall guard state
        val scriptCheck = runRootCommand(
            "su -v 2>/dev/null; echo '__SEP__'; if [ -f $GUARD_SCRIPT_PATH ]; then echo '__GUARD_ON__'; fi; if [ -f $SCRIPT_PATH ]; then sh $SCRIPT_PATH status 2>&1; else echo '__MISSING_SCRIPT__'; fi",
            timeoutMs = 4000L
        )
        val raw = scriptCheck.output.trim()
        val versionLine = raw.substringBefore("__SEP__", "").trim()
        val statusOut = raw.substringAfter("__SEP__", raw).trim()
        val guardOn = statusOut.contains("__GUARD_ON__")
        val provider = detectRootProvider(versionLine)

        if (statusOut.contains("__MISSING_SCRIPT__")) {
            return@withContext DaemonRootStatus(
                rootAvailable = true,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = null,
                uninstallGuardActive = guardOn,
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
            if (guardOn) {
                append(" · Guard tự hoàn nguyên BẬT")
            }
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
            uninstallGuardActive = guardOn,
            rootProviderLabel = provider,
            statusSummary = summary
        )
    }

    suspend fun applyConfigToDaemon(
        config: EngineConfig,
        reason: String,
        packageName: String = DEFAULT_APP_PACKAGE
    ): DaemonRootStatus = withContext(Dispatchers.IO) {
        // When disabled or set to DEVICE_STOCK, immediately roll back device DPI, pointer_speed, and daemon!
        if (!config.enabled || config.daemon.activePreset == DaemonCombatPreset.DEVICE_STOCK) {
            return@withContext resetDeviceToStockDefaults(packageName)
        }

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
                uninstallGuardActive = false,
                statusSummary = "Không có quyền Root (uid=0) · Không thể nạp 98-auto-dpi.sh",
                lastAppliedAt = timeNow
            )
        }

        val applyCmd = TouchCurveEngine.generateShellCommand(config, isRootMode = true)
        val guardScript = buildUninstallGuardScript(packageName)
        val restorePointerCmd = if (config.rootHeadshotPro.enabled && config.rootHeadshotPro.boostPointerSpeed) {
            ""
        } else {
            // Keep stock device pointer_speed (do NOT leave old pointer_speed=7 sticking around!)
            "ORIG_PTR=\$(grep '^pointer_speed=' $BACKUP_PATH 2>/dev/null | head -n 1 | cut -d= -f2); settings put system pointer_speed \"\${ORIG_PTR:-0}\" 2>/dev/null || true; "
        }

        val combinedCmd = buildString {
            append("mkdir -p $GUARD_DIR /data/adb/service.d 2>/dev/null || true; ")
            append("if [ ! -f $BACKUP_PATH ]; then CUR_PTR=\$(settings get system pointer_speed 2>/dev/null); case \"\$CUR_PTR\" in ''|null|*[!0-9-]*) CUR_PTR=0 ;; esac; echo \"pointer_speed=\$CUR_PTR\" > $BACKUP_PATH; fi; ")
            append("if [ ! -f $SCRIPT_PATH ]; then echo '__MISSING_SCRIPT__'; exit 127; fi; ")
            append(restorePointerCmd)
            append(applyCmd)
            append(" && cat <<'__TS_GUARD_EOF__' > $GUARD_SCRIPT_PATH\n")
            append(guardScript)
            if (!guardScript.endsWith("\n")) append("\n")
            append("__TS_GUARD_EOF__\n")
            append("chmod 755 $GUARD_SCRIPT_PATH 2>/dev/null || true; ")
            append("nohup sh $GUARD_SCRIPT_PATH >/dev/null 2>&1 </dev/null & ")
            append("echo '__APPLY_OK__' && sh $SCRIPT_PATH status 2>&1")
        }

        val result = runRootCommand(combinedCmd, timeoutMs = 7000L)

        if (!result.rootOk) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                uninstallGuardActive = false,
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
                uninstallGuardActive = false,
                statusSummary = "Root OK (uid=0) nhưng thiếu file $SCRIPT_PATH",
                lastAppliedAt = timeNow
            )
        }

        val appliedOk = result.exitCode == 0 && result.output.contains("__APPLY_OK__")
        val statusPart = result.output.substringAfter("__APPLY_OK__", result.output).trim()
        val parsed = parseStatusOutput(statusPart)

        if (appliedOk) {
            val dpiTag = if (config.daemon.targetDpi == 0) "DPI gốc máy" else "DPI ${config.daemon.targetDpi}"
            val proTag = if (config.rootHeadshotPro.enabled) " + Root Pro" else ""
            DaemonRootStatus(
                rootAvailable = true,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = true,
                daemonEnabled = parsed.enabled ?: config.enabled,
                daemonMode = parsed.mode ?: config.mode.key,
                uninstallGuardActive = true,
                statusSummary = "Đã nạp ($reason$proTag) · $dpiTag · Tự hoàn nguyên khi gỡ app: BẬT",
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

    /**
     * One-tap full stock restoration via Root:
     * - Turns off 98-auto-dpi.sh accel & resets gains to 1.00x (if script exists)
     * - Runs `wm density reset` to restore exact factory screen DPI
     * - Restores original `pointer_speed` (or 0)
     * - Stops & removes uninstall guard script + backup markers
     */
    suspend fun resetDeviceToStockDefaults(
        packageName: String = DEFAULT_APP_PACKAGE
    ): DaemonRootStatus = withContext(Dispatchers.IO) {
        val timeNow = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val idCheck = runRootCommand("id", timeoutMs = 4000L)
        val hasUid0 = idCheck.rootOk && idCheck.exitCode == 0 && idCheck.output.contains("uid=0")
        if (!hasUid0) {
            return@withContext DaemonRootStatus(
                rootAvailable = false,
                isCheckingRoot = false,
                isApplying = false,
                lastApplySuccess = false,
                uninstallGuardActive = false,
                statusSummary = "Không có quyền Root (uid=0) · Không thể reset hệ thống qua su",
                lastAppliedAt = timeNow
            )
        }

        val resetCmd = buildString {
            append("ORIG_PTR=0; ")
            append("if [ -f $BACKUP_PATH ]; then SAVED=\$(grep '^pointer_speed=' $BACKUP_PATH 2>/dev/null | head -n 1 | cut -d= -f2); case \"\$SAVED\" in ''|*[!0-9-]*) ORIG_PTR=0 ;; *) ORIG_PTR=\"\$SAVED\" ;; esac; fi; ")
            append("if [ -f $GUARD_PID_PATH ]; then kill \$(cat $GUARD_PID_PATH 2>/dev/null) 2>/dev/null || true; fi; ")
            append("rm -f $GUARD_SCRIPT_PATH $GUARD_PID_PATH $BACKUP_PATH 2>/dev/null || true; ")
            append("if [ -f $SCRIPT_PATH ]; then ")
            append("sh $SCRIPT_PATH accel off 2>/dev/null || true; ")
            append("sh $SCRIPT_PATH tune g_mid=1.00 sustain_up_gain=1.00 cam_gain_low=1.00 cam_gain_high=1.00 gain_x=1.00 gain_y_base=1.00 gain_y_max=1.00 gain_y_down=1.00 break_boost=1.00 brake_gain=1.00 down_boost_max=1.00 strafe_x_boost=1.00 2>/dev/null || true; ")
            append("fi; ")
            append("wm density reset 2>/dev/null || true; ")
            append("settings put system pointer_speed \"\$ORIG_PTR\" 2>/dev/null || true; ")
            append("echo '__STOCK_RESET_OK__'")
        }

        val result = runRootCommand(resetCmd, timeoutMs = 6000L)
        val ok = result.rootOk && result.output.contains("__STOCK_RESET_OK__")
        DaemonRootStatus(
            rootAvailable = result.rootOk,
            isCheckingRoot = false,
            isApplying = false,
            lastApplySuccess = ok,
            daemonEnabled = false,
            daemonMode = "stock",
            uninstallGuardActive = false,
            statusSummary = if (ok) {
                "Đã khôi phục 100% độ nhạy & DPI gốc của máy (accel off · wm density reset · pointer_speed gốc)"
            } else {
                "Không thể reset toàn phần qua Root (${result.output.trim().take(60)})"
            },
            lastAppliedAt = timeNow
        )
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
