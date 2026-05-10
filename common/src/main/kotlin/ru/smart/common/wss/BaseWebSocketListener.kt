package ru.smart.common.wss


import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.apache.logging.log4j.LogManager
import ru.smart.common.SmartInternalErrorException
import java.util.concurrent.TimeUnit

/**
 * ������� ����� ��������� ������ ����� WSS
 */
abstract class BaseWebSocketListener : WebSocketListener() {

    private val LOG = LogManager.getLogger(this::class.java)
    val client: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(2, TimeUnit.SECONDS)
        .build()

    companion object {
        private val NORMAL_CLOSURE_STATUS = 1000
    }

    @Volatile
    var quoteWebSocket: WebSocket? = null
    @Volatile
    var isConnected = false
    @Volatile
    var quoteWssURL = "wss://www"

    override fun onOpen(webSocket: WebSocket, response: Response) {
        isConnected = true
        LOG.info("WSS onOpen response: ${response.code} ${response.message}")
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        LOG.info("WSS onMessage receiving bytes: ${bytes.hex()}")
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        webSocket.close(NORMAL_CLOSURE_STATUS, null)
        LOG.warn("WSS onClosing $code / $reason")
        reconnect()
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        if (t is SmartInternalErrorException) {
            LOG.error("WSS onFailure", t.message)
            return
        }
        //LOG.error("WSS onFailure", t.localizedMessage)
        webSocket.close(NORMAL_CLOSURE_STATUS, "Connection closed")
        close()
        reconnect()
    }

    fun connect() {
        val request = Request.Builder().url(quoteWssURL).build()
        quoteWebSocket = client.newWebSocket(request, this)
        client.connectionPool.evictAll()
    }

    private fun reconnect() {
        isConnected = false
        try {
            Thread.sleep(5000)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        connect()
    }

    fun close() {
        if (quoteWebSocket != null) {
            quoteWebSocket!!.close(NORMAL_CLOSURE_STATUS, "Connection closed")
        }
    }

}