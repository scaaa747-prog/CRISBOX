package com.crisbox.app.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class CoverImage(
    @SerializedName("url") val url: String = "",
    @SerializedName("width") val width: Int = 0,
    @SerializedName("height") val height: Int = 0,
    @SerializedName("thumbnail") val thumbnail: String = ""
) : Serializable

data class PlayUrl(
    @SerializedName("playUrl") val playUrl: String = "",
    @SerializedName("urlType") val urlType: String = ""
) : Serializable

data class TrailerVideo(
    @SerializedName("url") val url: String = "",
    @SerializedName("duration") val duration: Int = 0
) : Serializable

data class TrailerInfo(
    @SerializedName("VideoAddress") val videoAddress: TrailerVideo? = null,
    @SerializedName("cover") val cover: CoverImage? = null
) : Serializable

data class StaffItem(
    @SerializedName("name") val name: String = "",
    @SerializedName("character") val character: String = "",
    @SerializedName("role") val role: String = "",
    @SerializedName("avatar") val avatar: CoverImage? = null
) : Serializable

data class Movie(
    @SerializedName("subjectId")
    val id: String = "",

    @SerializedName("title")
    val title: String = "",

    @SerializedName("cover")
    val cover: CoverImage? = null,

    @SerializedName("horizontalCover")
    val horizontalCover: CoverImage? = null,

    @SerializedName("genre")
    val genre: String = "",

    @SerializedName("releaseDate")
    val releaseDate: String = "",

    @SerializedName("year")
    val year: String = "",

    @SerializedName("imdbRate")
    val imdbRate: String = "",

    @SerializedName("rate")
    val rate: Double = 0.0,

    @SerializedName("imdbRatingValue")
    val imdbRatingValue: String = "",

    @SerializedName("description")
    var description: String = "",

    @SerializedName("subjectType")
    val subjectType: Int = 1, // 1 = Movie, 2 = TV Series

    @SerializedName("duration")
    val duration: String = "",

    @SerializedName("durationSeconds")
    val durationSeconds: Long = 0,

    @SerializedName("seconds")
    val seconds: Long = 0,

    @SerializedName("countryName")
    val countryName: String = "",

    @SerializedName("language")
    val language: String = "",

    @SerializedName("viewers")
    val viewers: Int = 0,

    @SerializedName("corner")
    val corner: String = "",

    @SerializedName("hasResource")
    val hasResource: Boolean = true,

    @SerializedName("detailUrl")
    val detailUrl: String = "",

    @SerializedName("playUrl")
    val playUrlObj: PlayUrl? = null,

    @SerializedName("stills")
    val stills: List<CoverImage>? = null,

    @SerializedName("trailer")
    val trailer: TrailerInfo? = null,

    @SerializedName("staffList")
    val staffList: List<StaffItem>? = null,

    // Mutable: filled when we fetch the actual CDN stream link
    var videoUrl: String = ""
) : Serializable {

    val isSeries: Boolean
        get() = subjectType == 2

    /** Best poster URL from the cover object */
    val posterUrl: String
        get() = cover?.url ?: ""

    /** Best backdrop/banner URL */
    val backdropUrl: String
        get() = horizontalCover?.url ?: cover?.url ?: ""

    val displayYear: String
        get() = when {
            year.isNotEmpty() -> year
            releaseDate.length >= 4 -> releaseDate.substring(0, 4)
            else -> "2024"
        }

    val displayRating: String
        get() {
            val r = imdbRatingValue.ifEmpty { imdbRate }
            return if (r.isNotEmpty() && r != "0" && r != "0.0") "⭐ $r" else if (rate > 0) "⭐ ${"%.1f".format(rate)}" else "⭐ 8.5"
        }

    val durationFormatted: String
        get() {
            if (duration.isNotEmpty()) return duration
            val sec = if (durationSeconds > 0) durationSeconds else seconds
            if (sec <= 0) return ""
            val h = sec / 3600
            val m = (sec % 3600) / 60
            return if (h > 0) "${h}h ${m}m" else "${m}m"
        }
}

data class SeasonData(
    @SerializedName("se")
    val se: Int = 0,

    @SerializedName("maxEp")
    val maxEp: Int = 0,

    @SerializedName("allEp")
    val allEp: String = "",

    @SerializedName("resolutions")
    val resolutions: List<ResolutionItem>? = null
) : Serializable

data class ResolutionItem(
    @SerializedName("resolution")
    val resolution: Int = 720,

    @SerializedName("epNum")
    val epNum: Int = 1
) : Serializable

data class StreamResource(
    @SerializedName("resolution")
    val resolution: Int = 720,

    @SerializedName("fileSize")
    val fileSize: Long? = null,

    @SerializedName("format")
    val format: String = "mp4",

    @SerializedName("resourceLink")
    val resourceLink: String = "",

    @SerializedName("duration")
    val duration: Long? = null
) : Serializable {
    val qualityLabel: String
        get() = when (resolution) {
            2160 -> "4K Ultra HD"
            1080 -> "1080p Full HD"
            720 -> "720p HD"
            480 -> "480p SD"
            360 -> "360p Low"
            else -> "${resolution}p"
        }
}

data class WatchProgress(
    val subjectId: String,
    val title: String,
    val posterUrl: String,
    val season: Int = 0,
    val episode: Int = 0,
    val lastPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable {
    val percent: Int
        get() = if (durationMs > 0) ((lastPositionMs * 100) / durationMs).toInt().coerceIn(0, 100) else 0
}
