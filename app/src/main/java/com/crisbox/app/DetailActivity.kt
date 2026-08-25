package com.crisbox.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.crisbox.app.models.Movie

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val movie = intent.getSerializableExtra("EXTRA_MOVIE") as? Movie ?: run {
            finish()
            return
        }

        val ivBackdrop = findViewById<ImageView>(R.id.detailBackdrop)
        val tvTitle = findViewById<TextView>(R.id.detailTitle)
        val tvMeta = findViewById<TextView>(R.id.detailMeta)
        val tvOverview = findViewById<TextView>(R.id.detailOverview)
        val btnPlay = findViewById<Button>(R.id.btnPlayMovie)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        tvTitle.text = movie.title
        tvMeta.text = "${movie.year} • ${movie.genre} • ⭐ ${movie.rating}"
        tvOverview.text = movie.description

        Glide.with(this)
            .load(movie.backdropUrl)
            .centerCrop()
            .into(ivBackdrop)

        btnBack.setOnClickListener { finish() }

        btnPlay.setOnClickListener {
            val intent = Intent(this, PlayerActivity::class.java).apply {
                putExtra("EXTRA_VIDEO_URL", movie.videoUrl)
                putExtra("EXTRA_TITLE", movie.title)
            }
            startActivity(intent)
        }
    }
}
