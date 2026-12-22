package ru.sakura.youtube

import android.util.Base64
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import java.net.URL
import java.nio.charset.StandardCharsets

data class VlessNode(
    val uri: String,
    val host: String,
    val port: Int,
    val name: String
)

object ServerSelector {
    fun loadNodes(subscription: String): List<VlessNode> {
        val raw = if (subscription.trim().startsWith("vless://")) {
            subscription
        } else {
            val response = URL(subscription.trim()).openConnection().run {
                (this as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "SakuraYouTube/1.2")
                }.let { connection ->
                    try {
                        connection.inputStream.bufferedReader().use { it.readText() }
                    } finally {
                        connection.disconnect()
                    }
                }
            }
            decodeSubscription(response)
        }
        return raw.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("vless://", ignoreCase = true) }
            .mapNotNull { parseNode(it) }
            .distinctBy { it.uri }
            .toList()
    }

    private fun decodeSubscription(value: String): String {
        val trimmed = value.trim()
        if (trimmed.startsWith("vless://")) return trimmed
        val compact = trimmed.replace(Regex("\\s+"), "")
        val decoded = runCatching {
            String(Base64.decode(compact, Base64.DEFAULT), StandardCharsets.UTF_8)
        }.getOrNull()
        return if (decoded != null && decoded.contains("vless://")) decoded else value
    }

    private fun parseNode(value: String): VlessNode? = runCatching {
        val uri = URI(value)
        val host = uri.host ?: return null
        val port = uri.port.takeIf { it in 1..65535 } ?: return null
        val label = uri.rawFragment?.let {
            java.net.URLDecoder.decode(it, "UTF-8")
        }?.takeIf { it.isNotBlank() } ?: "$host:$port"
        VlessNode(value, host, port, label)
    }.getOrNull()

    fun chooseFastest(nodes: List<VlessNode>, timeoutMs: Int = 2500): Pair<VlessNode, Long>? {
        return nodes.mapNotNull { node ->
            val start = System.nanoTime()
            val reachable = runCatching {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(node.host, node.port), timeoutMs)
                }
                true
            }.getOrDefault(false)
            if (reachable) node to ((System.nanoTime() - start) / 1_000_000L) else null
        }.minByOrNull { it.second }
    }
}
