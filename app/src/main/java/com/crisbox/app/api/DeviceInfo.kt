package com.crisbox.app.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import java.util.Locale
import java.util.TimeZone

/**
 * DeviceInfo collects real device hardware & network data from the user's phone.
 *
 * WHY: The upstream MovieBox API validates X-Client-Info for device fingerprinting.
 * Using real device data makes every request appear as a legitimate unique client,
 * instead of all users appearing as the same hardcoded Redmi device.
 *
 * Each user's:
 *  - Real IP address (from their actual internet connection)
 *  - Real device model / brand / Android version
 *  - Real ANDROID_ID (unique per device per app install)
 *  - Real network type (WiFi / Mobile)
 *  - Real locale & timezone
 * ...all get sent naturally — no spoofing needed.
 */
object DeviceInfo {

    /**
     * Build the User-Agent string using real device data.
     * Format matches the OneRoom Android app exactly.
     */
    fun buildUserAgent(context: Context): String {
        val model = Build.MODEL.replace(" ", "_")
        val androidVersion = Build.VERSION.RELEASE
        val locale = Locale.getDefault().toString().replace("_", "_")
        return "com.community.oneroom/${CryptoUtils.VERSION_CODE} " +
               "(Linux; U; Android $androidVersion; $locale; $model; " +
               "Build/${Build.ID}; Cronet/135.0.7012.3)"
    }

    /**
     * Returns the real unique device ID.
     * ANDROID_ID is stable per (app, device, user) — unique and persistent.
     */
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: generateFallbackId(context)
    }

    /**
     * Real network type: NETWORK_WIFI, NETWORK_MOBILE, or NETWORK_UNKNOWN.
     */
    fun getNetworkType(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "NETWORK_UNKNOWN"
            val caps = cm.getNetworkCapabilities(network) ?: return "NETWORK_UNKNOWN"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "NETWORK_WIFI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "NETWORK_MOBILE"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "NETWORK_WIFI"
                else -> "NETWORK_UNKNOWN"
            }
        } catch (_: Exception) {
            "NETWORK_WIFI"
        }
    }

    /**
     * Real device country / region from SIM card or locale.
     * Falls back to locale country if SIM unavailable.
     */
    fun getRegion(context: Context): String {
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val simCountry = tm.simCountryIso?.uppercase()
            if (!simCountry.isNullOrEmpty() && simCountry.length == 2) {
                simCountry
            } else {
                Locale.getDefault().country.ifEmpty { "US" }
            }
        } catch (_: Exception) {
            Locale.getDefault().country.ifEmpty { "US" }
        }
    }

    /**
     * Real system language from device locale.
     */
    fun getLanguage(): String {
        return Locale.getDefault().language.ifEmpty { "en" }
    }

    /**
     * Real timezone from device settings.
     */
    fun getTimezone(): String {
        return TimeZone.getDefault().id
    }

    /**
     * Build the complete X-Client-Info JSON with real device data.
     * Called once per session; the result is cached in ApiClient.
     */
    fun buildClientInfoJson(context: Context): String {
        val deviceId = getDeviceId(context)
        val networkType = getNetworkType(context)
        val region = getRegion(context)
        val language = getLanguage()
        val timezone = getTimezone()
        val model = Build.MODEL
        val brand = Build.BRAND

        // Build a stable GAID-like UUID from ANDROID_ID (safe, no Play Services needed)
        val gaidSeed = deviceId.padEnd(32, '0').take(32)
        val gaid = "${gaidSeed.substring(0,8)}-${gaidSeed.substring(8,12)}-" +
                   "${gaidSeed.substring(12,16)}-${gaidSeed.substring(16,20)}-" +
                   "${gaidSeed.substring(20,32)}"

        return buildString {
            append("{")
            append("\"package_name\":\"com.community.oneroom\",")
            append("\"version_name\":\"3.0.03.0529.03\",")
            append("\"version_code\":${CryptoUtils.VERSION_CODE},")
            append("\"os\":\"android\",")
            append("\"os_version\":\"${Build.VERSION.RELEASE}\",")
            append("\"install_ch\":\"ps\",")
            append("\"device_id\":\"$deviceId\",")
            append("\"install_store\":\"ps\",")
            append("\"gaid\":\"$gaid\",")
            append("\"brand\":\"$brand\",")
            append("\"model\":\"$model\",")
            append("\"system_language\":\"$language\",")
            append("\"net\":\"$networkType\",")
            append("\"region\":\"$region\",")
            append("\"timezone\":\"$timezone\",")
            append("\"sp_code\":\"40401\",")
            append("\"X-Play-Mode\":\"2\"")
            append("}")
        }
    }

    private fun generateFallbackId(context: Context): String {
        val prefs = context.getSharedPreferences("crisbox_device", Context.MODE_PRIVATE)
        var id = prefs.getString("device_uuid", null)
        if (id == null) {
            id = java.util.UUID.randomUUID().toString().replace("-", "")
            prefs.edit().putString("device_uuid", id).apply()
        }
        return id
    }
}
