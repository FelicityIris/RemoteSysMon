package dev.felicityiris.remotesysmon

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var messageText: TextView

    private lateinit var webSocket: RemoteSysMonWebSocket

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        messageText = findViewById(R.id.messageText)

        webSocket = RemoteSysMonWebSocket(
            onMessageReceived = { message ->
                runOnUiThread { messageText.text = message }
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

                if (connected) {
                    webSocket.subscribe(metrics = listOf("cpu.usage"), interval = 1000)
                }
            }
        )

        webSocket.connect("10.242.15.203")
    }

    override fun onDestroy() {
        super.onDestroy()
        webSocket.disconnect()
    }
}