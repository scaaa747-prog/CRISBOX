package com.crisbox.app.api

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.JsonObject

class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("crisbox_auth_prefs", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString(KEY_AUTH_TOKEN, null)
        set(value) {
            prefs.edit().putString(KEY_AUTH_TOKEN, value).apply()
        }

    fun parseAndSaveTokenFromHeader(xUserHeader: String?) {
        if (xUserHeader.isNullOrEmpty()) return
        try {
            val json = Gson().fromJson(xUserHeader, JsonObject::class.java)
            val extractedToken = json.get("token")?.asString
            if (!extractedToken.isNullOrEmpty()) {
                token = extractedToken
            }
        } catch (_: Exception) {}
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_bearer_token"

        @Volatile
        private var instance: TokenManager? = null

        fun getInstance(context: Context): TokenManager {
            return instance ?: synchronized(this) {
                instance ?: TokenManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
