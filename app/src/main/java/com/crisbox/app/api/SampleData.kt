package com.crisbox.app.api

import com.crisbox.app.models.Movie

/**
 * SampleData provides a curated fallback catalog used only when network is unavailable.
 * All entries use real-looking data structures matching the fixed Movie model.
 * Note: posterUrl / backdropUrl are now computed properties on Movie.
 * For sample data we use the cover object approach.
 */
object SampleData {

    private fun makeMovie(
        id: String, title: String, poster: String, backdrop: String = "",
        genre: String = "Action", year: String = "2024", rating: String = "7.5",
        description: String = "", subjectType: Int = 1
    ) = Movie(
        id = id,
        title = title,
        cover = com.crisbox.app.models.CoverImage(url = poster),
        horizontalCover = if (backdrop.isNotEmpty()) com.crisbox.app.models.CoverImage(url = backdrop) else null,
        genre = genre,
        year = year,
        imdbRatingValue = rating,
        description = description,
        subjectType = subjectType
    )

    val heroMovie = makeMovie(
        id = "sample_1",
        title = "Oppenheimer",
        poster = "https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
        backdrop = "https://image.tmdb.org/t/p/w1280/rLb2cwF3Pazuxaj0sRXQ037tGl1.jpg",
        genre = "Drama, History, Thriller",
        year = "2023",
        rating = "8.9",
        description = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb."
    )

    val trendingMovies = listOf(
        makeMovie("t1", "Dune: Part Two", "https://image.tmdb.org/t/p/w500/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg", genre = "Sci-Fi, Adventure", year = "2024", rating = "8.5"),
        makeMovie("t2", "Oppenheimer", "https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg", genre = "Drama, History", year = "2023", rating = "8.9"),
        makeMovie("t3", "Deadpool & Wolverine", "https://image.tmdb.org/t/p/w500/8cdWjvZQUExUUTzyp4t6EDMubfO.jpg", genre = "Action, Comedy", year = "2024", rating = "7.7"),
        makeMovie("t4", "Furiosa", "https://image.tmdb.org/t/p/w500/iADOJ8Zymht2JPMoy3R7xceZprc.jpg", genre = "Action, Thriller", year = "2024", rating = "7.8"),
        makeMovie("t5", "Inside Out 2", "https://image.tmdb.org/t/p/w500/vpnVM9B6NMmQpWeZvzLvDESb2QY.jpg", genre = "Animation", year = "2024", rating = "7.8"),
        makeMovie("t6", "Alien: Romulus", "https://image.tmdb.org/t/p/w500/b33nnKl1GSFbao4l3fZDDqsMx0F.jpg", genre = "Horror, Sci-Fi", year = "2024", rating = "7.2"),
        makeMovie("t7", "A Quiet Place: Day One", "https://image.tmdb.org/t/p/w500/yrpPYKijwdMHyTGIOd1iK1h0Xno.jpg", genre = "Horror, Drama", year = "2024", rating = "6.9"),
        makeMovie("t8", "Kingdom of the Planet of the Apes", "https://image.tmdb.org/t/p/w500/gKkl37BQuKTanygYQG1pyYgLVgf.jpg", genre = "Sci-Fi, Action", year = "2024", rating = "7.1"),
    )

    val actionMovies = listOf(
        makeMovie("a1", "Mad Max: Fury Road", "https://image.tmdb.org/t/p/w500/8tZYtuWezp8JbcsvHYO0O46tFbo.jpg", genre = "Action, Adventure", year = "2015", rating = "8.1"),
        makeMovie("a2", "John Wick 4", "https://image.tmdb.org/t/p/w500/vZloFAK7NmvMGKE7VkF5UHaz0I.jpg", genre = "Action, Thriller", year = "2023", rating = "7.7"),
        makeMovie("a3", "Top Gun: Maverick", "https://image.tmdb.org/t/p/w500/62HCnUTziyWcpDaBO2i1DX17ljH.jpg", genre = "Action, Drama", year = "2022", rating = "8.3"),
        makeMovie("a4", "Mission: Impossible 7", "https://image.tmdb.org/t/p/w500/NNxYkU70HPurnNCSiCjYAmacwm.jpg", genre = "Action, Thriller", year = "2023", rating = "7.7"),
        makeMovie("a5", "The Batman", "https://image.tmdb.org/t/p/w500/74xTEgt7R36Fpooo50r9T25onhq.jpg", genre = "Action, Drama", year = "2022", rating = "7.8"),
        makeMovie("a6", "Avatar: The Way of Water", "https://image.tmdb.org/t/p/w500/t6HIqrRAclMCA60NsSmeqe9RmNV.jpg", genre = "Sci-Fi, Action", year = "2022", rating = "7.6"),
    )

    val sciFiMovies = listOf(
        makeMovie("s1", "Interstellar", "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", genre = "Sci-Fi, Drama", year = "2014", rating = "8.6"),
        makeMovie("s2", "The Martian", "https://image.tmdb.org/t/p/w500/5BHuvQ6p9kfc091Z8RiFNhCwL4b.jpg", genre = "Sci-Fi, Adventure", year = "2015", rating = "8.0"),
        makeMovie("s3", "Arrival", "https://image.tmdb.org/t/p/w500/x2FJsf1ElAgr63Y3PNPtJrcmpoe.jpg", genre = "Sci-Fi, Drama", year = "2016", rating = "7.9"),
        makeMovie("s4", "Blade Runner 2049", "https://image.tmdb.org/t/p/w500/gajva2L0rPYkEWjzgFlBXCAVBE5.jpg", genre = "Sci-Fi, Thriller", year = "2017", rating = "8.0"),
        makeMovie("s5", "Dune", "https://image.tmdb.org/t/p/w500/d5NXSklpcvweasQiam7X474y9KO.jpg", genre = "Sci-Fi, Adventure", year = "2021", rating = "8.0"),
        makeMovie("s6", "The Matrix", "https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg", genre = "Sci-Fi, Action", year = "1999", rating = "8.7"),
    )
}
