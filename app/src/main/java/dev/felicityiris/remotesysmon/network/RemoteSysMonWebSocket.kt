package dev.felicityiris.remotesysmon.network

import com.google.gson.Gson
import com.google.gson.JsonObject

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

import dev.felicityiris.remotesysmon.protocol.ErrorMessage
import dev.felicityiris.remotesysmon.protocol.MetricUpdate
import dev.felicityiris.remotesysmon.protocol.SubscribeMessage
import dev.felicityiris.remotesysmon.protocol.UnsubscribeMessage

class RemoteSysMonWebSocket(
    private val onMetricUpdate: (MetricUpdate) -> Unit,
    private val onError: (ErrorMessage) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit
) {
    private val client = OkHttpClient()
    private val gson = Gson()
    private var webSocket: WebSocket? = null

    fun connect(serverIp: String, port: Int = 8765) {
        val request = Request.Builder().url("ws://$serverIp:8765").build()

        webSocket = client.newWebSocket(
            request,
            object: WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    this@RemoteSysMonWebSocket.webSocket = webSocket
                    onConnectionChanged(true)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleMessage(text)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onConnectionChanged(false)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onConnectionChanged(false)
                    onError(ErrorMessage(
                        type = "error",
                        code = "CONNECTION_FAILED",
                        message = t.message ?: "WebSocket connection failed"
                    ))
                }
            }
        )
    }

    private fun handleMessage(text: String) {
        try {
            val root = gson.fromJson(text, JsonObject::class.java)
            val type = root.get("type")?.asString?: return

            when (type) {
                "metrics" -> {
                    val update = gson.fromJson(text, MetricUpdate::class.java)
                    onMetricUpdate(update)
                }

                "error" -> {
                    val error = gson.fromJson(text, ErrorMessage::class.java)
                    onError(error)
                }

                else -> {
                    println("Unknown server message: $text")
                }
            }
        } catch (e: Exception) {
            onError(ErrorMessage(
                type = "error",
                code = "INVALID_MESSAGE",
                message = e.message ?: "Failed to parse server message"
            ))
        }
    }
    fun subscribe(metrics: Collection<String>, interval: Int = 1000) {
        if (metrics.isEmpty()) {
            return
        }

        val message = SubscribeMessage(metrics = metrics.toList(), interval = interval)
        send(gson.toJson(message))
    }

    fun unsubscribe(metrics: Collection<String>) {
        if (metrics.isEmpty()) {
            return
        }

        val message = UnsubscribeMessage(metrics = metrics.toList())
        send(gson.toJson(message))
    }

    private fun send(message: String) {
        val socket = webSocket

        if (socket == null) {
            onError(ErrorMessage(
                type = "error",
                code = "CONNECTION_FAILED",
                message = "Cannot send message: not connected"
            ))
            return
        }

        if (!socket.send(message)) {
            onError(ErrorMessage(
                type = "error",
                code = "CONNECTION_FAILED",
                message = "Failed to send message"
            ))
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
    }


}