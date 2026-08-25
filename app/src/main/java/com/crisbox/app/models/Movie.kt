package com.crisbox.app.models

import java.io.Serializable

data class Movie(
    val id: String,
    val title: String,
    val genre: String,
    val rating: String,
    val year: String,
    val posterUrl: String,
    val backdropUrl: String,
    val videoUrl: String,
    val description: String
) : Serializable
