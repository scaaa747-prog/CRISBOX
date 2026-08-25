package com.crisbox.app.api

import android.util.Base64
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object CryptoUtils {

    const val SECRET_KEY_DEFAULT = "76iRl07s0xSN9jqmEWAt79EBJZulIQIsV64FZr2O"
    const val VERSION_CODE = 50020045
    const val ANDROID_USER_AGENT =
        "com.community.oneroom/50020045 (Linux; U; Android 13; en_US; 22101316G; Build/TQ2A.230405.003; Cronet/135.0.7012.3)"

    private val deviceId = UUID.randomUUID().toString().replace("-", "")
    private val gaid = UUID.randomUUID().toString()

    val CLIENT_INFO_JSON: String = """
        {
            "package_name": "com.community.oneroom",
            "version_name": "3.0.03.0529.03",
            "version_code": $VERSION_CODE,
            "os": "android",
            "os_version": "13",
            "install_ch": "ps",
            "device_id": "$deviceId",
            "install_store": "ps",
            "gaid": "$gaid",
            "brand": "Redmi",
            "model": "22101316G",
            "system_language": "en",
            "net": "NETWORK_WIFI",
            "region": "US",
            "timezone": "America/New_York",
            "sp_code": "40401",
            "X-Play-Mode": "2"
        }
    """.trimIndent().replace("\n", "").replace(" ", "")

    fun md5Hex(data: ByteArray): String {
        val digest = MessageDigest.getInstance("MD5")
        val hash = digest.digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun generateXClientToken(ts: Long): String {
        val reversed = ts.toString().reversed()
        val h = md5Hex(reversed.toByteArray(Charsets.UTF_8))
        return "$ts,$h"
    }

    private fun sortedQueryString(url: String): String {
        val uri = URI(url)
        val rawQuery = uri.rawQuery ?: return ""
        val pairs = rawQuery.split("&").filter { it.isNotEmpty() }.map { param ->
            val idx = param.indexOf("=")
            if (idx != -1) {
                val key = URLDecoder.decode(param.substring(0, idx), "UTF-8")
                val value = URLDecoder.decode(param.substring(idx + 1), "UTF-8")
                key to value
            } else {
                val key = URLDecoder.decode(param, "UTF-8")
                key to ""
            }
        }.sortedBy { it.first }

        return pairs.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
    }

    fun generateXTrSignature(
        method: String,
        accept: String,
        contentType: String,
        url: String,
        bodyBytes: ByteArray?,
        ts: Long
    ): String {
        val uri = URI(url)
        val path = uri.path ?: ""
        val sortedQuery = sortedQueryString(url)
        val canonicalUrl = if (sortedQuery.isNotEmpty()) "$path?$sortedQuery" else path

        var bodyHash = ""
        var bodyLength = ""
        if (bodyBytes != null && bodyBytes.isNotEmpty()) {
            val slice = if (bodyBytes.size > 4096) bodyBytes.copyOf(4096) else bodyBytes
            bodyHash = md5Hex(slice)
            bodyLength = bodyBytes.size.toString()
        }

        val canonicalParts = listOf(
            method.uppercase(),
            accept,
            contentType,
            bodyLength,
            ts.toString(),
            bodyHash,
            canonicalUrl
        )
        val canonicalString = canonicalParts.joinToString("\n")

        val secretBytes = Base64.decode(SECRET_KEY_DEFAULT, Base64.DEFAULT)
        val mac = Mac.getInstance("HmacMD5")
        mac.init(SecretKeySpec(secretBytes, "HmacMD5"))
        val signedBytes = mac.doFinal(canonicalString.toByteArray(Charsets.UTF_8))
        val sigB64 = Base64.encodeToString(signedBytes, Base64.NO_WRAP)

        return "$ts|2|$sigB64"
    }
}
