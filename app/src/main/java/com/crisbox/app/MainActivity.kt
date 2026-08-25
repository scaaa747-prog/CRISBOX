package com.crisbox.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.crisbox.app.adapters.ContinueWatchingAdapter
import com.crisbox.app.adapters.MovieAdapter
import com.crisbox.app.api.ApiClient
import com.crisbox.app.api.SampleData
import com.crisbox.app.api.SearchRequest
import com.crisbox.app.data.WatchlistManager
import com.crisbox.app.models.Movie
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var swipeRefreshHome: SwipeRefreshLayout
    private lateinit var layoutHome: View
    private lateinit var layoutGridCatalog: View
    private lateinit var layoutSearch: View
    private lateinit var layoutLibrary: View

    // Adapters
    private lateinit var trendingAdapter: MovieAdapter
    private lateinit var actionAdapter: MovieAdapter
    private lateinit var sciFiAdapter: MovieAdapter
    private lateinit var continueWatchingAdapter: ContinueWatchingAdapter
    private lateinit var gridCatalogAdapter: MovieAdapter
    private lateinit var searchResultsAdapter: MovieAdapter
    private lateinit var watchlistAdapter: MovieAdapter

    // Search
    private lateinit var etSearchQuery: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var layoutEmptySearch: View
    private var searchJob: Job? = null

    // Library
    private lateinit var layoutEmptyWatchlist: View

    private var currentHeroMovie: Movie = SampleData.heroMovie
    private var activeTabId: Int = R.id.nav_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupBottomNav()
        setupAdapters()
        setupSearch()
        loadHomeData()
    }

    override fun onResume() {
        super.onResume()
        refreshWatchlistAndHistory()
    }

    private fun initViews() {
        bottomNav = findViewById(R.id.bottomNavigation)
        swipeRefreshHome = findViewById(R.id.swipeRefreshHome)
        layoutHome = findViewById(R.id.scrollHome)
        layoutGridCatalog = findViewById(R.id.layoutGridCatalog)
        layoutSearch = findViewById(R.id.layoutSearch)
        layoutLibrary = findViewById(R.id.layoutLibrary)

        etSearchQuery = findViewById(R.id.etSearchQuery)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        layoutEmptySearch = findViewById(R.id.layoutEmptySearch)
        layoutEmptyWatchlist = findViewById(R.id.layoutEmptyWatchlist)

        findViewById<ImageView>(R.id.btnTopSearch).setOnClickListener {
            bottomNav.selectedItemId = R.id.nav_search
        }

        swipeRefreshHome.setOnRefreshListener {
            loadHomeData()
        }
    }

    private fun setupBottomNav() {
        bottomNav.setOnItemSelectedListener { item ->
            activeTabId = item.itemId
            when (item.itemId) {
                R.id.nav_home -> showTab(layoutHome)
                R.id.nav_movies -> {
                    showTab(layoutGridCatalog)
                    loadCatalog(tabId = 1, isSeries = false)
                }
                R.id.nav_series -> {
                    showTab(layoutGridCatalog)
                    loadCatalog(tabId = 2, isSeries = true)
                }
                R.id.nav_search -> {
                    showTab(layoutSearch)
                    etSearchQuery.requestFocus()
                }
                R.id.nav_library -> {
                    showTab(layoutLibrary)
                    refreshWatchlistAndHistory()
                }
            }
            true
        }
    }

    private fun showTab(activeView: View) {
        layoutHome.visibility = if (activeView == layoutHome) View.VISIBLE else View.GONE
        layoutGridCatalog.visibility = if (activeView == layoutGridCatalog) View.VISIBLE else View.GONE
        layoutSearch.visibility = if (activeView == layoutSearch) View.VISIBLE else View.GONE
        layoutLibrary.visibility = if (activeView == layoutLibrary) View.VISIBLE else View.GONE
    }

    private fun setupAdapters() {
        // Home Rails
        trendingAdapter = MovieAdapter(SampleData.trendingMovies) { openDetail(it) }
        actionAdapter = MovieAdapter(SampleData.actionMovies) { openDetail(it) }
        sciFiAdapter = MovieAdapter(SampleData.sciFiMovies) { openDetail(it) }

        findViewById<RecyclerView>(R.id.rvTrending).adapter = trendingAdapter
        findViewById<RecyclerView>(R.id.rvAction).adapter = actionAdapter
        findViewById<RecyclerView>(R.id.rvSciFi).adapter = sciFiAdapter

        continueWatchingAdapter = ContinueWatchingAdapter(emptyList()) { progress ->
            val movie = Movie(
                id = progress.subjectId,
                title = progress.title,
                posterUrl = progress.posterUrl,
                videoUrl = ""
            )
            openDetail(movie)
        }
        findViewById<RecyclerView>(R.id.rvContinueWatching).adapter = continueWatchingAdapter

        // Grid & Search & Library
        gridCatalogAdapter = MovieAdapter(emptyList(), isGrid = true) { openDetail(it) }
        findViewById<RecyclerView>(R.id.rvGridCatalog).adapter = gridCatalogAdapter

        searchResultsAdapter = MovieAdapter(emptyList(), isGrid = true) { openDetail(it) }
        findViewById<RecyclerView>(R.id.rvSearchResults).adapter = searchResultsAdapter

        watchlistAdapter = MovieAdapter(emptyList(), isGrid = true) { openDetail(it) }
        findViewById<RecyclerView>(R.id.rvWatchlist).adapter = watchlistAdapter

        bindHero(SampleData.heroMovie)
    }

    private fun bindHero(movie: Movie) {
        currentHeroMovie = movie
        val heroImage = findViewById<ImageView>(R.id.heroImage)
        val heroTitle = findViewById<TextView>(R.id.heroTitle)
        val heroGenre = findViewById<TextView>(R.id.heroGenre)
        val btnPlay = findViewById<MaterialButton>(R.id.btnHeroPlay)
        val btnWatchlist = findViewById<MaterialButton>(R.id.btnHeroWatchlist)

        heroTitle.text = movie.title
        heroGenre.text = "${movie.genre} • ${movie.displayYear}"

        val bannerUrl = movie.backdropUrl.ifEmpty { movie.posterUrl }
        if (bannerUrl.isNotEmpty()) {
            Glide.with(this)
                .load(bannerUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(heroImage)
        }

        val inList = WatchlistManager.getInstance(this).isInWatchlist(movie.id)
        btnWatchlist.text = if (inList) getString(R.string.in_watchlist) else getString(R.string.add_to_watchlist)

        btnPlay.setOnClickListener { openDetail(movie) }
        btnWatchlist.setOnClickListener {
            val added = WatchlistManager.getInstance(this).toggleWatchlist(movie)
            btnWatchlist.text = if (added) getString(R.string.in_watchlist) else getString(R.string.add_to_watchlist)
        }
    }

    private fun loadHomeData() {
        swipeRefreshHome.isRefreshing = true
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.getService(this@MainActivity)
                val resp = service.getTabOperating(tabId = 0, page = 1)
                if (resp.isSuccessful) {
                    val tabItems = resp.body()?.data?.items ?: emptyList()
                    val movies = mutableListOf<Movie>()
                    for (item in tabItems) {
                        item.subject?.let { movies.add(it) }
                        item.subjects?.let { movies.addAll(it) }
                    }

                    if (movies.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            val hero = movies.first()
                            bindHero(hero)
                            trendingAdapter.updateList(movies.take(15))
                            actionAdapter.updateList(movies.drop(2).take(15))
                            sciFiAdapter.updateList(movies.drop(5).take(15))
                        }
                    }
                }
            } catch (_: Exception) {
                // Fallback to preloaded sample data
            } finally {
                withContext(Dispatchers.Main) {
                    swipeRefreshHome.isRefreshing = false
                }
            }
        }
    }

    private fun loadCatalog(tabId: Int, isSeries: Boolean) {
        setupChips(if (isSeries) listOf("All", "Trending", "Drama", "Sci-Fi", "Action", "Crime") else listOf("All", "Action", "Comedy", "Sci-Fi", "Horror", "Hindi"))
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val service = ApiClient.getService(this@MainActivity)
                val resp = service.getTabOperating(tabId = tabId, page = 1)
                val movies = mutableListOf<Movie>()
                if (resp.isSuccessful) {
                    val items = resp.body()?.data?.items ?: emptyList()
                    for (item in items) {
                        item.subject?.let { movies.add(it) }
                        item.subjects?.let { movies.addAll(it) }
                    }
                }
                val listToDisplay = if (movies.isNotEmpty()) movies else (if (isSeries) SampleData.sciFiMovies else SampleData.trendingMovies)
                withContext(Dispatchers.Main) {
                    gridCatalogAdapter.updateList(listToDisplay)
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    gridCatalogAdapter.updateList(if (isSeries) SampleData.sciFiMovies else SampleData.trendingMovies)
                }
            }
        }
    }

    private fun setupChips(categories: List<String>) {
        val container = findViewById<LinearLayout>(R.id.genreChipsContainer)
        container.removeAllViews()
        for ((idx, cat) in categories.withIndex()) {
            val chip = TextView(this).apply {
                text = cat
                textSize = 12f
                setPadding(32, 16, 32, 16)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 16 }
                layoutParams = params

                if (idx == 0) {
                    setBackgroundResource(R.drawable.bg_chip_selected)
                    setTextColor(Color.WHITE)
                } else {
                    setBackgroundResource(R.drawable.bg_chip_unselected)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                }
                setOnClickListener {
                    for (i in 0 until container.childCount) {
                        val c = container.getChildAt(i) as TextView
                        c.setBackgroundResource(R.drawable.bg_chip_unselected)
                        c.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                    }
                    setBackgroundResource(R.drawable.bg_chip_selected)
                    setTextColor(Color.WHITE)
                }
            }
            container.addView(chip)
        }
    }

    private fun setupSearch() {
        btnClearSearch.setOnClickListener {
            etSearchQuery.setText("")
            searchResultsAdapter.updateList(emptyList())
            layoutEmptySearch.visibility = View.GONE
        }

        etSearchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                searchJob?.cancel()
                if (query.length >= 2) {
                    searchJob = lifecycleScope.launch {
                        delay(400) // Debounce
                        performSearch(query)
                    }
                } else if (query.isEmpty()) {
                    searchResultsAdapter.updateList(emptyList())
                    layoutEmptySearch.visibility = View.GONE
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private suspend fun performSearch(query: String) {
        withContext(Dispatchers.IO) {
            try {
                val service = ApiClient.getService(this@MainActivity)
                val searchReq = SearchRequest(keyword = query, page = 1, perPage = 20, subjectType = 0)
                val resp = service.search(searchReq)
                val results = resp.body()?.data?.list ?: emptyList()

                val finalResults = if (results.isNotEmpty()) {
                    results
                } else {
                    // Fallback to local catalog search
                    SampleData.trendingMovies.filter { it.title.contains(query, ignoreCase = true) || it.genre.contains(query, ignoreCase = true) }
                }

                withContext(Dispatchers.Main) {
                    searchResultsAdapter.updateList(finalResults)
                    layoutEmptySearch.visibility = if (finalResults.isEmpty()) View.VISIBLE else View.GONE
                }
            } catch (_: Exception) {
                val fallback = SampleData.trendingMovies.filter { it.title.contains(query, ignoreCase = true) }
                withContext(Dispatchers.Main) {
                    searchResultsAdapter.updateList(fallback)
                    layoutEmptySearch.visibility = if (fallback.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun refreshWatchlistAndHistory() {
        val wm = WatchlistManager.getInstance(this)
        val history = wm.getHistory()
        val layoutCw = findViewById<LinearLayout>(R.id.layoutContinueWatching)
        if (history.isNotEmpty()) {
            layoutCw.visibility = View.VISIBLE
            continueWatchingAdapter.updateList(history)
        } else {
            layoutCw.visibility = View.GONE
        }

        val watchlist = wm.getWatchlist()
        watchlistAdapter.updateList(watchlist)
        layoutEmptyWatchlist.visibility = if (watchlist.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openDetail(movie: Movie) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("EXTRA_MOVIE", movie)
        }
        startActivity(intent)
    }
}
