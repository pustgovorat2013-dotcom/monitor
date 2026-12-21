package com.example.modemscope.data

data class ModemSnapshot(
    val ts: Long = 0L,
    val selinux: String = "unknown",
    val mhiDiag: String = "",
    val diagRouterPid: String = "",
    val qmsPid: String = "",
    val avcDeniedCount: Int = 0,
    val registryExcerpt: String = "",
    val radioTail: String = "",
    val lockCapabilityNote: String = "PSC/PCI lock: требуется проверка RPC/MBN для X75"
)

data class LockRequest(
    val rat: String,
    val arfcn: Int,
    val code: Int,
    val autoResetSec: Int = 300
)
