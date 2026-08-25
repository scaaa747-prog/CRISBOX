package com.crisbox.app.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import org.json.JSONObject
import java.util.Locale
import java.util.TimeZone

/**
 * DeviceInfo collects real device hardware & network data from the user's phone
 * and safely formats/sanitizes it so it never contains illegal HTTP header characters
 * or crashes from missing runtime permissions.
 */
object DeviceInfo {

    private fun sanitizeAscii(input: String, fallback: String = "unknown"): String {
        if (input.isBlank()) return fallback
        // Keep only safe ASCII characters: alphanumeric, underscore, hyphen, dot
        val cleaned = input.filter { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' || it == '-' || it == '.' }
        return cleaned.ifBlank { fallback }
    }

    /**
     * Build a clean, 100% ASCII-safe User-Agent string using the user's real phone hardware.
     */
    fun buildUserAgent(context: Context): String {
        return try {
            val rawModel = Build.MODEL.replace(" ", "_")
            val model = sanitizeAscii(rawModel, fallback = "Android")
            val androidVersion = sanitizeAscii(Build.VERSION.RELEASE, fallback = "13")
            val lang = sanitizeAscii(Locale.getDefault().language, fallback = "en")
            val region = sanitizeAscii(Locale.getDefault().country, fallback = "US")
            val buildId = sanitizeAscii(Build.ID, fallback = "TQ2A.230405.003")

            "com.community.oneroom/${CryptoUtils.VERSION_CODE} " +
            "(Linux; U; Android $androidVersion; ${lang}_$region; $model; " +
            "Build/$buildId; Cronet/135.0.7012.3)"
        } catch (_: Exception) {
            CryptoUtils.ANDROID_USER_AGENT
        }
    }

    /**
     * Returns the real unique device ID (persistent per install/device).
     */
    fun getDeviceId(context: Context): String {
        return try {
            val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            if (!androidId.isNullOrBlank() && androidId != "9774d56d682e549c") {
                sanitizeAscii(androidId)
            } else {
                generateFallbackId(context)
            }
        } catch (_: Exception) {
            generateFallbackId(context)
        }
    }

    /**
     * Real network type: NETWORK_WIFI, NETWORK_MOBILE, or NETWORK_UNKNOWN.
     */
    fun getNetworkType(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork ?: return "NETWORK_WIFI"
            val caps = cm.getNetworkCapabilities(network) ?: return "NETWORK_WIFI"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "NETWORK_WIFI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "NETWORK_MOBILE"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "NETWORK_WIFI"
                else -> "NETWORK_WIFI"
            }
        } catch (_: Exception) {
            "NETWORK_WIFI"
        }
    }

    /**
     * Real device country code (e.g., "IN", "US") without dangerous telephony permissions.
     */
    fun getRegion(): String {
        return try {
            val country = Locale.getDefault().country
            if (!country.isNullOrBlank() && country.length == 2) {
                sanitizeAscii(country.uppercase())
            } else {
                "US"
            }
        } catch (_: Exception) {
            "US"
        }
    }

    /**
     * Real system language (e.g., "en", "hi").
     */
    fun getLanguage(): String {
        return try {
            val lang = Locale.getDefault().language
            if (!lang.isNullOrBlank()) sanitizeAscii(lang.lowercase()) else "en"
        } catch (_: Exception) {
            "en"
        }
    }

    /**
     * Real timezone (e.g., "Asia/Kolkata").
     */
    fun getTimezone(): String {
        return try {
            val tz = TimeZone.getDefault().id
            if (!tz.isNullOrBlank()) tz.replace(" ", "_") else "Asia/Kolkata"
        } catch (_: Exception) {
            "Asia/Kolkata"
        }
    }

    /**
     * Build a 100% valid, strictly-escaped JSON string for X-Client-Info header using real device data.
     */
    fun buildClientInfoJson(context: Context): String {
        return try {
            val deviceId = getDeviceId(context)
            val networkType = getNetworkType(context)
            val region = getRegion()
            val language = getLanguage()
            val timezone = getTimezone()
            val brand = sanitizeAscii(Build.BRAND, fallback = "Android")
            val model = sanitizeAscii(Build.MODEL.replace(" ", "_"), fallback = "Device")
            val osVersion = sanitizeAscii(Build.VERSION.RELEASE, fallback = "13")

            val gaidSeed = deviceId.padEnd(32, '0').take(32)
            val gaid = "${gaidSeed.substring(0, 8)}-${gaidSeed.substring(8, 12)}-" +
                    "${gaidSeed.substring(12, 16)}-${gaidSeed.substring(16, 20)}-" +
                    gaidSeed.substring(20, 32)

            val json = JSONObject().apply {
                put("package_name", "com.community.oneroom")
                put("version_name", "3.0.03.0529.03")
                put("version_code", CryptoUtils.VERSION_CODE)
                put("os", "android")
                put("os_version", osVersion)
                put("install_ch", "ps")
                put("device_id", deviceId)
                put("install_store", "ps")
                put("gaid", gaid)
                put("brand", brand)
                put("model", model)
                put("system_language", language)
                put("net", networkType)
                put("region", region)
                put("timezone", timezone)
                put("sp_code", "40401")
                put("X-Play-Mode", "2")
            }
            json.toString()
        } catch (_: Exception) {
            CryptoUtils.CLIENT_INFO_JSON
        }
    }

    private fun generateFallbackId(context: Context): String {
        return try {
            val prefs = context.getSharedPreferences("crisbox_device", Context.MODE_PRIVATE)
            var id = prefs.getString("device_uuid", null)
            if (id.isNullOrBlank()) {
                id = java.util.UUID.randomUUID().toString().replace("-", "")
                prefs.edit().putString("device_uuid", id).apply()
            }
            id
        } catch (_: Exception) {
            java.util.UUID.randomUUID().toString().replace("-", "")
        }
    }
}
