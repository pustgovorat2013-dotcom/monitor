package com.example.modemscope

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.modemscope.data.LockRequest
import com.example.modemscope.root.RootModemBridge
import com.example.modemscope.service.MonitorService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var bridge: RootModemBridge

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bridge = RootModemBridge(this)

        val tvStatus = TextView(this).apply { textSize = 13f }
        val etRat = EditText(this).apply { hint = "RAT (WCDMA/LTE/NR)"; setText("LTE") }
        val etArfcn = EditText(this).apply { hint = "ARFCN" }
        val etCode = EditText(this).apply { hint = "PSC / PCI" }
        val btnProbe = Button(this).apply { text = "Снять снимок" }
        val btnBg = Button(this).apply { text = "Фон ВКЛ" }
        val btnLock = Button(this).apply { text = "Проверить Lock" }
        val btnAuto = Button(this).apply { text = "AUTO / UNLOCK" }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            addView(btnProbe)
            addView(btnBg)
            addView(etRat)
            addView(etArfcn)
            addView(etCode)
            addView(btnLock)
            addView(btnAuto)
            addView(tvStatus)
        }
        setContentView(ScrollView(this).apply { addView(content) })

        btnProbe.setOnClickListener {
            lifecycleScope.launch {
                val res = bridge.readSnapshot()
                tvStatus.text = res.fold(
                    onSuccess = {
                        "SELinux=${it.selinux} MHI=${it.mhiDiag} diag=${it.diagRouterPid} qms=${it.qmsPid} AVC=${it.avcDeniedCount}\n\n${it.registryExcerpt}"
                    },
                    onFailure = { "Ошибка su: ${it.message}" }
                )
            }
        }

        btnBg.setOnClickListener {
            startForegroundService(Intent(this, MonitorService::class.java))
            tvStatus.text = "Фоновый сервис запущен"
        }

        btnLock.setOnClickListener {
            val req = LockRequest(
                rat = etRat.text.toString().trim().ifEmpty { "LTE" },
                arfcn = etArfcn.text.toString().toIntOrNull() ?: 0,
                code = etCode.text.toString().toIntOrNull() ?: 0
            )
            lifecycleScope.launch {
                tvStatus.text = bridge.testLockCapability(req)
            }
        }

        btnAuto.setOnClickListener {
            tvStatus.text = "AUTO / UNLOCK: сброс очереди lock (заглушка)"
        }
    }
}
