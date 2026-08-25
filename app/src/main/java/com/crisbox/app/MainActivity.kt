package com.crisbox.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.crisbox.app.adapters.MovieAdapter
import com.crisbox.app.api.SampleData
import com.crisbox.app.models.Movie

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupHeroBanner()
        setupRecyclerViews()
    }

    private fun setupHeroBanner() {
        val heroMovie = SampleData.trendingMovies.firstOrNull() ?: return
        val heroImage = findViewById<ImageView>(R.id.heroImage)
        val heroTitle = findViewById<TextView>(R.id.heroTitle)
        val heroGenre = findViewById<TextView>(R.id.heroGenre)
        val btnPlay = findViewById<Button>(R.id.btnHeroPlay)

        heroTitle.text = heroMovie.title
        heroGenre.text = heroMovie.genre

        Glide.with(this)
            .load(heroMovie.backdropUrl)
            .centerCrop()
            .into(heroImage)

        btnPlay.setOnClickListener {
            openPlayer(heroMovie)
        }
    }

    private fun setupRecyclerViews() {
        val rvTrending = findViewById<RecyclerView>(R.id.rvTrending)
        val rvAction = findViewById<RecyclerView>(R.id.rvAction)
        val rvSciFi = findViewById<RecyclerView>(R.id.rvSciFi)

        rvTrending.adapter = MovieAdapter(SampleData.trendingMovies) { movie ->
            openDetail(movie)
        }

        rvAction.adapter = MovieAdapter(SampleData.actionMovies) { movie ->
            openDetail(movie)
        }

        rvSciFi.adapter = MovieAdapter(SampleData.sciFiMovies) { movie ->
            openDetail(movie)
        }
    }

    private fun openDetail(movie: Movie) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("EXTRA_MOVIE", movie)
        }
        startActivity(intent)
    }

    private fun openPlayer(movie: Movie) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("EXTRA_VIDEO_URL", movie.videoUrl)
            putExtra("EXTRA_TITLE", movie.title)
        }
        startActivity(intent)
    }
}
