package com.example.modemscope.root

import android.content.Context
import com.example.modemscope.data.LockRequest
import com.example.modemscope.data.ModemSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

class RootModemBridge(private val context: Context) {

    private fun ensureScript(): File {
        val out = File(context.filesDir, "modem_probe.sh")
        context.assets.open("modem_probe.sh").use { input ->
            out.outputStream().use { input.copyTo(it) }
        }
        out.setExecutable(true)
        return out
    }

    suspend fun readSnapshot(): Result<ModemSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val script = ensureScript()
            val proc = ProcessBuilder("su", "-c", "sh '${script.absolutePath}'").start()
            val raw = proc.inputStream.bufferedReader().readText().trim()
            val err = proc.errorStream.bufferedReader().readText().trim()
            val code = proc.waitFor()
            if (code != 0 || raw.isEmpty()) {
                error("su failed ($code): $err")
            }
            val json = JSONObject(raw)
            ModemSnapshot(
                ts = json.optLong("ts"),
                selinux = json.optString("selinux"),
                mhiDiag = json.optString("mhi_diag"),
                diagRouterPid = json.optString("diag_router_pid"),
                qmsPid = json.optString("qms_pid"),
                avcDeniedCount = json.optInt("avc_denied_count"),
                registryExcerpt = json.optString("registry_excerpt"),
                radioTail = json.optString("radio_tail")
            )
        }
    }

    suspend fun testLockCapability(req: LockRequest): String = withContext(Dispatchers.IO) {
        "BLOCKED_OR_UNSUPPORTED: ${req.rat} ARFCN=${req.arfcn} CODE=${req.code} (нет открытого RPC для PCI/PSC lock)"
    }
}
