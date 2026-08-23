package dev.felicityiris.remotesysmon.protocol

data class SubscribeMessage(
    val type: String = "subscribe",
    val metrics: List<String>,
    val interval: Int = 1000
)