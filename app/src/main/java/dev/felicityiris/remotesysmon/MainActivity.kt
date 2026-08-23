package dev.felicityiris.remotesysmon

import android.os.Bundle
import android.widget.TextView
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var messageText: TextView
    private lateinit var serverIpText: TextView
    private lateinit var webSocket: RemoteSysMonWebSocket

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)

        messageText = findViewById(R.id.messageText)
        serverIpText = findViewById(R.id.serverIpText)

        val unsubscribeButton = findViewById<Button>(R.id.unsubscribeButton)

        webSocket = RemoteSysMonWebSocket(
            onMetricUpdate = { update ->
                runOnUiThread {
                    val cpu = update.data["cpu.usage"]
                    if (cpu != null) {
                        messageText.text = "CPU Usage: %.2f%%".format(cpu)
                    }
                }
            },

            onError = { error -> runOnUiThread { messageText.text = "Error: ${error.message}" }},

            onConnectionChanged = { connected ->
                runOnUiThread {
                    statusText.text =
                        if (connected) {
                            "Connected"
                        } else {
                            "Disconnected"
                        }
                }

                if (connected) {
                    webSocket.subscribe(metrics = listOf("cpu.usage"), interval = 1000)
                }
            }
        )

        unsubscribeButton.setOnClickListener {
            webSocket.unsubscribe(listOf("cpu.usage"))
            messageText.text = "CPU updates stopped"
        }

        var testIP = "10.242.15.203"
        webSocket.connect("$testIP")

        if (webSocket != null) {
            serverIpText.text = "Server IP: $testIP";
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        webSocket.disconnect()
    }
}