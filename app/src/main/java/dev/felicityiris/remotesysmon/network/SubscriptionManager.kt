package dev.felicityiris.remotesysmon.network

class SubscriptionManager(private val webSocket: RemoteSysMonWebSocket) {
    private val requestedMetrics = mutableSetOf<String>()
    private var connected = false

    fun setConnected(connected: Boolean) {
        this.connected = connected

        if (connected && requestedMetrics.isNotEmpty()) {
            webSocket.subscribe(requestedMetrics)
        }
    }

    fun updateRequiredMetrics(requiredMetrics: Set<String>) {
        val added = requiredMetrics - requestedMetrics
        val removed = requestedMetrics - requiredMetrics

        requestedMetrics.clear()
        requestedMetrics.addAll(requiredMetrics)

        if (!connected) {
            return
        }

        if (added.isNotEmpty()) {
            webSocket.subscribe(added)
        }

        if (removed.isNotEmpty()) {
            webSocket.unsubscribe(removed)
        }
    }

    fun stopMetric(metric: String) {
        if (!requestedMetrics.remove(metric)) {
            return
        }

        if (connected) {
            webSocket.unsubscribe(setOf(metric))
        }
    }

    fun clear() {
        if (connected && requestedMetrics.isNotEmpty()) {
            webSocket.unsubscribe(requestedMetrics)
        }

        requestedMetrics.clear()
    }
}