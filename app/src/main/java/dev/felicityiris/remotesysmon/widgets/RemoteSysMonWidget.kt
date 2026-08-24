package dev.felicityiris.remotesysmon.widgets

interface RemoteSysMonWidget {
    fun requiredMetrics(): Set<String>

    fun onMetricUpdate(metric: String, value: Double)
}