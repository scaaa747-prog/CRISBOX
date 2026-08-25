package com.crisbox.app.data

import android.content.Context
import android.content.SharedPreferences
import com.crisbox.app.models.Movie
import com.crisbox.app.models.WatchProgress
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WatchlistManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("crisbox_user_data", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getWatchlist(): List<Movie> {
        val json = prefs.getString(KEY_WATCHLIST, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Movie>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun isInWatchlist(subjectId: String): Boolean {
        return getWatchlist().any { it.id == subjectId }
    }

    fun toggleWatchlist(movie: Movie): Boolean {
        val current = getWatchlist().toMutableList()
        val index = current.indexOfFirst { it.id == movie.id }
        val added: Boolean
        if (index != -1) {
            current.removeAt(index)
            added = false
        } else {
            current.add(0, movie)
            added = true
        }
        prefs.edit().putString(KEY_WATCHLIST, gson.toJson(current)).apply()
        return added
    }

    fun saveProgress(progress: WatchProgress) {
        val current = getHistory().toMutableList()
        current.removeAll { it.subjectId == progress.subjectId }
        current.add(0, progress)
        // Keep max 30 recent items
        val trimmed = if (current.size > 30) current.subList(0, 30) else current
        prefs.edit().putString(KEY_HISTORY, gson.toJson(trimmed)).apply()
    }

    fun getProgress(subjectId: String): WatchProgress? {
        return getHistory().firstOrNull { it.subjectId == subjectId }
    }

    fun getHistory(): List<WatchProgress> {
        val json = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<WatchProgress>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val KEY_WATCHLIST = "user_watchlist"
        private const val KEY_HISTORY = "user_watch_history"

        @Volatile
        private var instance: WatchlistManager? = null

        fun getInstance(context: Context): WatchlistManager {
            return instance ?: synchronized(this) {
                instance ?: WatchlistManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
