package dev.felicityiris.remotesysmon.metrics

import android.os.Handler
import android.os.Looper

class MetricStore {
    private val metrics = mutableMapOf<String, Double>()
    private val listeners = mutableSetOf<(String, Double) -> Unit>()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Synchronized
    fun update(values: Map<String, Double>) {
        for ((metric, value) in values) {
            metrics[metric] = value
            notifyListeners(metric, value)
        }
    }

    @Synchronized
    fun get(metric: String): Double? {
        return metrics[metric]
    }

    @Synchronized
    fun addListener(listener: (String, Double) -> Unit) {
        listeners.add(listener)
    }

    @Synchronized
    fun removeListener(listener: (String, Double) -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners(metric: String, value: Double) {
        val currentListeners = synchronized(this) {
            listeners.toList()
        }
        mainHandler.post {
            for (listener in currentListeners) {
                listener(metric, value)
            }
        }
    }

    @Synchronized
    fun clear() {
        metrics.clear()
    }
}