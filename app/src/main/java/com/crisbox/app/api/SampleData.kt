package com.crisbox.app.api

import com.crisbox.app.models.Movie

object SampleData {
    val trendingMovies = listOf(
        Movie(
            id = "1",
            title = "Big Buck Bunny",
            genre = "Animation • Comedy • 4K",
            rating = "8.8",
            year = "2024",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            description = "A large and lovable rabbit deals with bullying forest creatures in this classic high-definition comedy adventure."
        ),
        Movie(
            id = "2",
            title = "Elephant's Dream",
            genre = "Sci-Fi • Cyberpunk • HDR",
            rating = "8.5",
            year = "2024",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            description = "Two people explore a strange mechanical world with mysterious rooms, intricate gears, and hidden secrets."
        ),
        Movie(
            id = "3",
            title = "Tears of Steel",
            genre = "Action • Sci-Fi • 4K",
            rating = "9.1",
            year = "2024",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            description = "Set in a dystopian future Amsterdam, a group of scientists and warriors attempt to save the world from robot destruction."
        )
    )

    val actionMovies = listOf(
        Movie(
            id = "4",
            title = "Sintel: The Dragon",
            genre = "Action • Fantasy • Adventure",
            rating = "8.9",
            year = "2023",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            description = "A lonely young woman searches the dangerous fantasy lands to find her lost baby dragon Scales."
        ),
        Movie(
            id = "5",
            title = "For Bigger Blazes",
            genre = "Action • Thriller",
            rating = "8.2",
            year = "2024",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            description = "Extreme stunts, high-octane speed, and thrilling cinematic action scenes filmed around the world."
        )
    )

    val sciFiMovies = listOf(
        Movie(
            id = "6",
            title = "We Are Going on Bullrun",
            genre = "Sci-Fi • Mystery",
            rating = "8.7",
            year = "2024",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/WeAreGoingOnBullrun.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/WeAreGoingOnBullrun.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            description = "An intense race against time in high-tech vehicles with futuristic AI navigation systems."
        ),
        Movie(
            id = "7",
            title = "For Bigger Escapes",
            genre = "Adventure • Documentary",
            rating = "8.4",
            year = "2023",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            description = "Discover the world's most remote, majestic landscapes and breathtaking outdoor expeditions."
        )
    )
}
