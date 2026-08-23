package dev.felicityiris.remotesysmon.protocol

data class MetricUpdate(
    val type: String,
    val timestamp: Long,
    val data: Map<String, Double>
)