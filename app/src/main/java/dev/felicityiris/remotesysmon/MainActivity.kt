package dev.felicityiris.remotesysmon

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity

import dev.felicityiris.remotesysmon.metrics.MetricStore
import dev.felicityiris.remotesysmon.network.RemoteSysMonWebSocket
import dev.felicityiris.remotesysmon.network.SubscriptionManager
import dev.felicityiris.remotesysmon.widgets.CpuUsageWidget
import dev.felicityiris.remotesysmon.widgets.RemoteSysMonWidget

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var serverIpText: TextView
    private lateinit var toggleCpuButton: Button
    private lateinit var unsubscribeButton: Button
    private lateinit var widgetContainer: LinearLayout

    private lateinit var metricStore: MetricStore
    private lateinit var webSocket: RemoteSysMonWebSocket
    private lateinit var subscriptionManager: SubscriptionManager

    private val serverIP = "10.242.15.203"

    private val widgets = mutableListOf<RemoteSysMonWidget>()
    private var cpuWidget: CpuUsageWidget? = null

    private val metricListener: (String, Double) -> Unit = {
        metric, value ->
            for (widget in widgets) {
                widget.onMetricUpdate(metric, value)
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        serverIpText = findViewById(R.id.serverIpText)
        toggleCpuButton = findViewById(R.id.toggleCpuButton)
        unsubscribeButton = findViewById(R.id.unsubscribeButton)
        widgetContainer = findViewById(R.id.widgetContainer)

        serverIpText.text = "Server IP: $serverIP";

        metricStore = MetricStore()

        webSocket = RemoteSysMonWebSocket(
            onMetricUpdate = { update ->
                metricStore.update(update.data)
            },

            onError = { error ->
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "${error.code}: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },

            onConnectionChanged = { connected ->
                runOnUiThread {
                    statusText.text =
                        if (connected) {
                            "Connected"
                        } else {
                            "Disconnected"
                        }
                }

                subscriptionManager.setConnected(connected)
            }
        )

        subscriptionManager = SubscriptionManager(webSocket)
        metricStore.addListener(metricListener)

        toggleCpuButton.setOnClickListener {
            if (cpuWidget == null) {
                addCpuWidget()
            } else {
                removeCpuWidget()
            }
        }

        unsubscribeButton.setOnClickListener {
            subscriptionManager.stopMetric("cpu.usage")
            Toast.makeText(
                this,
                "CPU updates stopped",
                Toast.LENGTH_SHORT
            ).show()
        }

        webSocket.connect("$serverIP")
    }

    private fun addCpuWidget() {
        if (cpuWidget != null) {
            return
        }

        val widget = CpuUsageWidget(this)
        cpuWidget = widget
        widgets.add(widget)
        widgetContainer.addView(
            widget,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        toggleCpuButton.text = "Remove CPU Widget"

        updateSubscriptions()
    }

    private fun removeCpuWidget() {
        val widget = cpuWidget ?: return

        widgets.remove(widget)
        widgetContainer.removeView(widget)
        cpuWidget = null

        toggleCpuButton.text = "Add CPU Widget"

        updateSubscriptions()
    }

    private fun updateSubscriptions() {
        val requiredMetrics = widgets.flatMap {
            it.requiredMetrics()
        }.toSet()

        subscriptionManager.updateRequiredMetrics(requiredMetrics)
    }

    override fun onDestroy() {
        metricStore.removeListener(metricListener)
        subscriptionManager.clear()
        webSocket.disconnect()
        super.onDestroy()
    }
}