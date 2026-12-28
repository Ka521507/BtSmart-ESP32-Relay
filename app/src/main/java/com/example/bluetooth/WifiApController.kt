package com.example.bluetooth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** HTTP transport for the ESP32 soft-AP firmware. */
class WifiApController {
    @Volatile private var baseUrl: String = "http://192.168.4.1"
    @Volatile var connected: Boolean = false
        private set
    private val relayStates = BooleanArray(8)

    suspend fun connect(ip: String = "192.168.4.1"): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanIp = ip.trim().removePrefix("http://").removeSuffix("/")
            val candidate = "http://$cleanIp"
            val response = request(candidate + "/status")
            val json = JSONObject(response)
            if (!json.has("step") || !json.has("relays")) error("ESP32 status response invalid")
            val arr = json.getJSONArray("relays")
            for (i in 0 until minOf(8, arr.length())) relayStates[i] = arr.optInt(i, 0) == 1
            baseUrl = candidate
            connected = true
            Result.success(candidate)
        } catch (e: Exception) {
            connected = false
            Result.failure(e)
        }
    }

    suspend fun disconnect() { connected = false }

    suspend fun send(command: String): Result<String> = withContext(Dispatchers.IO) {
        if (!connected) return@withContext Result.failure(IllegalStateException("Wi-Fi not connected"))
        try {
            val c = command.trim().lowercase()
            val path = when (c) {
                "a" -> "/next"
                "g" -> "/step?value=1"
                "h" -> "/step?value=2"
                "i" -> "/step?value=3"
                "j" -> "/step?value=4"
                "k" -> "/step?value=0"
                "b", "c", "d", "e", "f" -> {
                    val index = (c[0] - 'b') + 3
                    val status = JSONObject(request(baseUrl + "/status"))
                    val states = status.getJSONArray("relays")
                    val newState = if (states.optInt(index, 0) == 1) 0 else 1
                    "/relay?id=${index + 1}&state=$newState"
                }
                else -> {
                    val step = Regex("step([0-4])").matchEntire(c)
                    val relay = Regex("r([4-8])(on|off)").matchEntire(c)
                    when {
                        step != null -> "/step?value=${step.groupValues[1]}"
                        relay != null -> "/relay?id=${relay.groupValues[1]}&state=${if (relay.groupValues[2] == "on") 1 else 0}"
                        else -> error("Command not supported over ESP32 HTTP: $command")
                    }
                }
            }
            val result = request(baseUrl + path)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun status(): Result<String> = withContext(Dispatchers.IO) {
        try { Result.success(request(baseUrl + "/status")) }
        catch (e: Exception) { Result.failure(e) }
    }

    private fun request(address: String): String {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 3500
            readTimeout = 3500
            useCaches = false
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("HTTP $code: $body")
            body
        } finally { connection.disconnect() }
    }
}
