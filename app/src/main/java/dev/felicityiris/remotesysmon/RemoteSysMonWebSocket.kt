package dev.felicityiris.remotesysmon

import com.google.gson.Gson
import com.google.gson.JsonParser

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

    fun connect(serverIp: String) {
        val request = Request.Builder().url("ws://$serverIp:8765").build()

        webSocket = client.newWebSocket(
            request,
            object: WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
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
                    t.printStackTrace()
                }
            }
        )
    }

    private fun handleMessage(text: String) {
        try {
            val jsonObject = JsonParser.parseString(text).asJsonObject
            val type = jsonObject.get("type")?.asString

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
            e.printStackTrace()
        }
    }
    fun subscribe(metrics: List<String>, interval: Int = 1000) {
        val message = SubscribeMessage(metrics = metrics, interval = interval)
        webSocket?.send(gson.toJson(message))
    }

    fun unsubscribe(metrics: List<String>) {
        val message = UnsubscribeMessage(metrics = metrics)
        webSocket?.send(gson.toJson(message))
    }

    fun disconnect() {
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
    }


}