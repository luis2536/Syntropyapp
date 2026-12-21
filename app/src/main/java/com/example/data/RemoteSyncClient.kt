package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

data class RemoteConfigPayload(
    val monthlyGoalUsd: Double,
    val defaultRateBs: Double,
    val contactEmail: String,
    val whatsappDisplay: String,
    val whatsappUrl: String,
    val promoBannerText: String,
    val globalDiscountPercent: Double
)

/**
 * Lightweight zero-bloat HTTP/HTTPS sync client (uses stdlib HttpURLConnection)
 * connecting client APKs to the owner's external central port/server/Termux endpoint.
 */
object RemoteSyncClient {

    fun validateEndpointUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim().trimEnd('/')
        if (trimmed.isEmpty()) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https" && scheme != "http") return null
        val host = uri.host?.lowercase() ?: return null
        // Block cloud metadata SSRF endpoint explicitly
        if (host == "169.254.169.254") return null
        return trimmed
    }

    suspend fun testConnection(baseUrl: String, apiToken: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanBase = validateEndpointUrl(baseUrl)
                ?: return@withContext Result.failure(IllegalArgumentException("URL inválida. Usa https:// o http://servidor:puerto"))
            runCatching {
                val conn = openConnection("$cleanBase/api/health", "GET", apiToken)
                try {
                    val code = conn.responseCode
                    if (code in 200..299) {
                        "Conexión activa (HTTP $code)"
                    } else {
                        throw IllegalStateException("Servidor respondió HTTP $code")
                    }
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun pushSale(baseUrl: String, apiToken: String, record: SaleRecordEntity): Result<Boolean> =
        withContext(Dispatchers.IO) {
            val cleanBase = validateEndpointUrl(baseUrl) ?: return@withContext Result.success(false)
            runCatching {
                val payload = JSONObject().apply {
                    put("localId", record.id)
                    put("clientName", record.clientName)
                    put("companyName", record.companyName)
                    put("phone", record.phone)
                    put("itemsSummary", record.itemsSummary)
                    put("categoryTag", record.categoryTag)
                    put("totalUsd", record.totalUsd)
                    put("exchangeRateBs", record.exchangeRateBs)
                    put("totalBs", record.totalBs)
                    put("status", record.status)
                    put("paymentMethod", record.paymentMethod)
                    put("pnlAngle", record.pnlAngle)
                    put("notes", record.notes)
                    put("updatedAtMillis", record.updatedAtMillis)
                }
                val conn = openConnection("$cleanBase/api/sales", "POST", apiToken)
                try {
                    conn.doOutput = true
                    OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(payload.toString())
                    }
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun pushFunnelEvent(baseUrl: String, apiToken: String, event: FunnelEventEntity): Result<Boolean> =
        withContext(Dispatchers.IO) {
            val cleanBase = validateEndpointUrl(baseUrl) ?: return@withContext Result.success(false)
            runCatching {
                val payload = JSONObject().apply {
                    put("eventType", event.eventType)
                    put("detail", event.detail)
                    put("createdAtMillis", event.createdAtMillis)
                }
                val conn = openConnection("$cleanBase/api/funnel", "POST", apiToken)
                try {
                    conn.doOutput = true
                    OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(payload.toString())
                    }
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun pullConfig(baseUrl: String, apiToken: String): Result<RemoteConfigPayload> =
        withContext(Dispatchers.IO) {
            val cleanBase = validateEndpointUrl(baseUrl)
                ?: return@withContext Result.failure(IllegalArgumentException("Endpoint no configurado"))
            runCatching {
                val conn = openConnection("$cleanBase/api/config", "GET", apiToken)
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) throw IllegalStateException("HTTP $code al obtener config")
                    val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val json = JSONObject(text)
                    RemoteConfigPayload(
                        monthlyGoalUsd = json.optDouble("monthlyGoalUsd", 2500.0).coerceAtLeast(1.0),
                        defaultRateBs = json.optDouble("defaultRateBs", 60.0).coerceAtLeast(0.01),
                        contactEmail = json.optString("contactEmail", "contacto@syntropylab.com"),
                        whatsappDisplay = json.optString("whatsappDisplay", "(+58) 0424 302 2807"),
                        whatsappUrl = json.optString("whatsappUrl", "https://wa.me/584243022807"),
                        promoBannerText = json.optString("promoBannerText", ""),
                        globalDiscountPercent = json.optDouble("globalDiscountPercent", 0.0).coerceIn(0.0, 50.0)
                    )
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun pushConfig(baseUrl: String, apiToken: String, config: RemoteConfigPayload): Result<Boolean> =
        withContext(Dispatchers.IO) {
            val cleanBase = validateEndpointUrl(baseUrl)
                ?: return@withContext Result.failure(IllegalArgumentException("Endpoint inválido"))
            runCatching {
                val payload = JSONObject().apply {
                    put("monthlyGoalUsd", config.monthlyGoalUsd)
                    put("defaultRateBs", config.defaultRateBs)
                    put("contactEmail", config.contactEmail)
                    put("whatsappDisplay", config.whatsappDisplay)
                    put("whatsappUrl", config.whatsappUrl)
                    put("promoBannerText", config.promoBannerText)
                    put("globalDiscountPercent", config.globalDiscountPercent)
                }
                val conn = openConnection("$cleanBase/api/config", "POST", apiToken)
                try {
                    conn.doOutput = true
                    OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(payload.toString())
                    }
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun openConnection(urlStr: String, method: String, apiToken: String): HttpURLConnection {
        return (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 4500
            readTimeout = 4500
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            if (apiToken.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${apiToken.trim()}")
            }
        }
    }
}
