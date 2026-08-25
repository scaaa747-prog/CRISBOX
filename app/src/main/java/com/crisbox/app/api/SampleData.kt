package com.crisbox.app.api

import com.crisbox.app.models.Movie

object SampleData {

    val heroMovie = Movie(
        id = "2197629256807636888",
        title = "Backrooms [Hindi]",
        posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80",
        backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&q=80",
        genre = "Sci-Fi • Thriller • Mystery",
        year = "2024",
        rating = "8.9",
        description = "An immersive journey into the enigmatic liminal labyrinth known as The Backrooms. Survival is uncertain as strange anomalies and entities lurk around every endless yellow hallway.",
        subjectType = 1,
        duration = "1h 58m",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    )

    val trendingMovies = listOf(
        heroMovie,
        Movie(
            id = "5091094358426900488",
            title = "Welcome to the Jungle",
            posterUrl = "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&q=80",
            genre = "Action • Comedy",
            year = "2024",
            rating = "8.7",
            description = "A hilarious and explosive expedition through uncharted terrain with an eccentric cast of characters facing high-stakes wildlife and traps.",
            subjectType = 1,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
        ),
        Movie(
            id = "8826677989518759008",
            title = "Awarapan 2",
            posterUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=1200&q=80",
            genre = "Action • Crime • Drama",
            year = "2024",
            rating = "8.8",
            description = "A gripping tale of loyalty, betrayal, and redemption against the dark underbelly of the urban crime syndicate.",
            subjectType = 1,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        ),
        Movie(
            id = "5803616444852098376",
            title = "Balan: The Boy",
            posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1200&q=80",
            genre = "Adventure • Drama",
            year = "2024",
            rating = "8.6",
            description = "An inspiring and heartfelt story of courage and family resilience following young Balan through extraordinary challenges.",
            subjectType = 1,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        )
    )

    val actionMovies = listOf(
        Movie(
            id = "7520241308863452176",
            title = "Bhikhari Boss",
            posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=1200&q=80",
            genre = "Action • Comedy",
            year = "2024",
            rating = "8.4",
            description = "A street-smart undercover mastermind rises from nothing to challenge corrupt corporations with raw courage and humor.",
            subjectType = 1,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
        ),
        Movie(
            id = "5214661028704913008",
            title = "Thukra ke mera pyaar",
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=1200&q=80",
            genre = "Romantic Action • Drama",
            year = "2024",
            rating = "8.5",
            description = "An epic romance fueled by retribution, passion, and thrilling confrontations.",
            subjectType = 1,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyBlazes.mp4"
        )
    )

    val sciFiMovies = listOf(
        heroMovie,
        Movie(
            id = "3321826263878222784",
            title = "Leanne Chronicles",
            posterUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=500&q=80",
            backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80",
            genre = "Sci-Fi • Cyberpunk",
            year = "2024",
            rating = "9.1",
            description = "In a neon-drenched futuristic megacity, an enigmatic operative uncovers a conspiracy that alters artificial consciousness forever.",
            subjectType = 2,
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
        )
    )
}
