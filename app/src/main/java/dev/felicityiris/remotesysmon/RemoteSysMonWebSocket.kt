package dev.felicityiris.remotesysmon

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class RemoteSysMonWebSocket(
    private val onMessageReceived: (String) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit
) {
    private val client = OkHttpClient()
    private var webSocket: WebSocket? = null

    fun connect(serverIp: String) {
        val request = Request.Builder().url("ws://$serverIp:8765").build()

        webSocket = client.newWebSocket(
            request,
            object: WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    onConnectionChanged(true)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    onMessageReceived(text)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onConnectionChanged(false)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onConnectionChanged(false)
                    t.printStackTrace()
                }
            }
        )
    }

    fun subscribe(metrics: List<String>, interval: Int = 1000) {
        val message = """
            {
                "type": "subscribe",
                "metrics": ${metrics.joinToString(prefix = "[\"", separator = "\",\"", postfix = "\"]")},
                "interval": $interval
            }
        """.trimIndent()

        webSocket?.send(message)
    }
    fun disconnect() {
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
    }
}