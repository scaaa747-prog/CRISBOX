package com.crisbox.app.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Movie(
    @SerializedName("subjectId")
    val id: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("cover")
    val posterUrl: String = "",

    @SerializedName("horizontalCover")
    val backdropUrl: String = "",

    @SerializedName("genre")
    val genre: String = "Movie",

    @SerializedName("releaseDate")
    val releaseDate: String = "",

    @SerializedName("year")
    val year: String = "",

    @SerializedName("score")
    val rating: String = "8.5",

    @SerializedName("description")
    val description: String = "",

    @SerializedName("subjectType")
    val subjectType: Int = 1, // 1 = Movie, 2 = TV Series, 5 = Anime

    @SerializedName("duration")
    val duration: String = "",

    var videoUrl: String = ""
) : Serializable {

    val isSeries: Boolean
        get() = subjectType == 2

    val displayYear: String
        get() = when {
            year.isNotEmpty() -> year
            releaseDate.length >= 4 -> releaseDate.substring(0, 4)
            else -> "2024"
        }

    val displayRating: String
        get() = if (rating.isNotEmpty() && rating != "0" && rating != "0.0") "⭐ $rating" else "⭐ 8.5"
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
