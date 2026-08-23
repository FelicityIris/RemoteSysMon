package dev.felicityiris.remotesysmon.protocol

data class UnsubscribeMessage(
    val type: String = "unsubscribe",
    val metrics: List<String>
)