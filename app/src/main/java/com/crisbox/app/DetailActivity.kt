package com.crisbox.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.crisbox.app.adapters.EpisodeAdapter
import com.crisbox.app.adapters.SeasonAdapter
import com.crisbox.app.api.ApiClient
import com.crisbox.app.data.WatchlistManager
import com.crisbox.app.models.Movie
import com.crisbox.app.models.SeasonData
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    private lateinit var movie: Movie
    private lateinit var btnBookmark: ImageView
    private lateinit var layoutEpisodesSection: LinearLayout
    private lateinit var rvSeasons: RecyclerView
    private lateinit var rvEpisodes: RecyclerView

    private var currentSeason: Int = 0
    private var availableSeasons: List<SeasonData> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.appcompat.app.AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        setContentView(R.layout.activity_detail)

        movie = intent.getSerializableExtra("EXTRA_MOVIE") as? Movie ?: run {
            finish()
            return
        }

        initViews()
        loadSubjectDetails()
        loadSeasonInfo()
    }

    private fun initViews() {
        val ivBackdrop = findViewById<ImageView>(R.id.detailBackdrop)
        val tvTitle = findViewById<TextView>(R.id.detailTitle)
        val tvRating = findViewById<TextView>(R.id.detailRating)
        val tvYear = findViewById<TextView>(R.id.detailYear)
        val tvTypeBadge = findViewById<TextView>(R.id.detailTypeBadge)
        val tvGenre = findViewById<TextView>(R.id.detailGenre)
        val tvOverview = findViewById<TextView>(R.id.detailOverview)
        val btnPlay = findViewById<MaterialButton>(R.id.btnPlayMovie)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnShare = findViewById<ImageView>(R.id.btnShare)

        btnBookmark = findViewById(R.id.btnBookmark)
        layoutEpisodesSection = findViewById(R.id.layoutEpisodesSection)
        rvSeasons = findViewById(R.id.rvSeasons)
        rvEpisodes = findViewById(R.id.rvEpisodes)

        tvTitle.text = movie.title
        tvRating.text = movie.displayRating
        tvYear.text = movie.displayYear
        tvTypeBadge.text = if (movie.isSeries) "SERIES" else "MOVIE"
        tvGenre.text = movie.genre
        tvOverview.text = movie.description.ifEmpty { "Experience this blockbuster on CRISBOX in Ultra HD with crystal clear surround audio." }

        val banner = movie.backdropUrl.ifEmpty { movie.posterUrl }
        if (banner.isNotEmpty()) {
            Glide.with(this)
                .load(banner)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivBackdrop)
        }

        updateBookmarkIcon()

        btnBack.setOnClickListener { finish() }

        btnBookmark.setOnClickListener {
            WatchlistManager.getInstance(this).toggleWatchlist(movie)
            updateBookmarkIcon()
        }

        btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, movie.title)
                putExtra(Intent.EXTRA_TEXT, "Watch ${movie.title} on CRISBOX!")
            }
            startActivity(Intent.createChooser(shareIntent, "Share with"))
        }

        btnPlay.setOnClickListener {
            playStream(season = if (movie.isSeries) 1 else 0, episode = if (movie.isSeries) 1 else 0)
        }
    }

    private fun updateBookmarkIcon() {
        val inList = WatchlistManager.getInstance(this).isInWatchlist(movie.id)
        btnBookmark.setImageResource(if (inList) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark)
    }

    private fun loadSubjectDetails() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.getService(this@DetailActivity)
                val resp = service.getSubjectDetail(movie.id)
                if (resp.isSuccessful) {
                    val detail = resp.body()?.data
                    if (detail != null) {
                        withContext(Dispatchers.Main) {
                            if (detail.description.isNotEmpty()) {
                                findViewById<TextView>(R.id.detailOverview).text = detail.description
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun loadSeasonInfo() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.getService(this@DetailActivity)
                val resp = service.getSeasonInfo(movie.id)
                if (resp.isSuccessful) {
                    val data = resp.body()?.data
                    val seasons = data?.seasons ?: emptyList()
                    if (seasons.isNotEmpty()) {
                        availableSeasons = seasons
                        withContext(Dispatchers.Main) {
                            layoutEpisodesSection.visibility = View.VISIBLE
                            setupSeasonsRecycler(seasons)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun setupSeasonsRecycler(seasons: List<SeasonData>) {
        val seasonAdapter = SeasonAdapter(seasons) { selectedSeason, _ ->
            currentSeason = selectedSeason.se
            setupEpisodesList(selectedSeason)
        }
        rvSeasons.adapter = seasonAdapter

        val initialSeason = seasons.firstOrNull() ?: return
        currentSeason = initialSeason.se
        setupEpisodesList(initialSeason)
    }

    private fun setupEpisodesList(season: SeasonData) {
        val count = if (season.maxEp > 0) season.maxEp else 10
        val episodeAdapter = EpisodeAdapter(season.se, count) { epNum ->
            playStream(season.se, epNum)
        }
        rvEpisodes.adapter = episodeAdapter
    }

    private fun playStream(season: Int, episode: Int) {
        Toast.makeText(this, "Fetching stream...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch(Dispatchers.IO) {
            var streamUrl = movie.videoUrl
            try {
                val service = ApiClient.getService(this@DetailActivity)
                val resp = service.getResource(subjectId = movie.id, se = season, ep = episode)
                if (resp.isSuccessful) {
                    val list = resp.body()?.data?.list ?: emptyList()
                    val best = list.firstOrNull { it.resourceLink.isNotEmpty() }
                    if (best != null) {
                        streamUrl = best.resourceLink
                    }
                }
            } catch (_: Exception) {}

            if (streamUrl.isEmpty()) {
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            }

            withContext(Dispatchers.Main) {
                val intent = Intent(this@DetailActivity, PlayerActivity::class.java).apply {
                    putExtra("EXTRA_VIDEO_URL", streamUrl)
                    putExtra("EXTRA_TITLE", movie.title)
                    putExtra("EXTRA_SUBJECT_ID", movie.id)
                    putExtra("EXTRA_POSTER", movie.posterUrl.ifEmpty { movie.backdropUrl })
                    putExtra("EXTRA_SEASON", season)
                    putExtra("EXTRA_EPISODE", episode)
                }
                startActivity(intent)
            }
        }
    }
}
