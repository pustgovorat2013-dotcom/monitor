package com.example.modemscope.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.modemscope.root.RootModemBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(101, buildNotification("Запуск мониторинга модема"))

        val bridge = RootModemBridge(applicationContext)
        loopJob = scope.launch {
            while (isActive) {
                val snap = bridge.readSnapshot().getOrNull()
                if (snap != null) {
                    filesDir.resolve("last_snapshot.json").writeText(
                        """{"ts":${snap.ts},"selinux":"${snap.selinux}","diag":"${snap.diagRouterPid}","qms":"${snap.qmsPid}","avc":${snap.avcDeniedCount}}"""
                    )
                    updateNotification("SELinux: ${snap.selinux} | AVC: ${snap.avcDeniedCount}")
                }
                delay(3000L)
            }
        }
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, "modem_scope")
            .setContentTitle("ModemScope Root")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_data_usb)
            .setOngoing(true)
            .build()

    private fun updateNotification(text: String) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(101, buildNotification(text))
    }

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("modem_scope", "Modem Monitor", NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onDestroy() {
        loopJob?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
