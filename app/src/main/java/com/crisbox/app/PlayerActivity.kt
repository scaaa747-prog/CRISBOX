package com.crisbox.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.crisbox.app.api.ApiClient
import com.crisbox.app.api.CryptoUtils
import com.crisbox.app.api.DeviceInfo
import com.crisbox.app.data.WatchlistManager
import com.crisbox.app.models.WatchProgress
import java.util.Locale
import java.util.concurrent.TimeUnit

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var customControls: View
    private lateinit var progressBar: ProgressBar

    // Transport buttons
    private lateinit var btnPlayPause: ImageView
    private lateinit var btnRewind10: ImageView
    private lateinit var btnForward10: ImageView
    private lateinit var playerSeekBar: SeekBar
    private lateinit var tvCurrentPosition: TextView
    private lateinit var tvTotalDuration: TextView
    private lateinit var btnAspectRatio: TextView
    private lateinit var btnSpeed: TextView
    private lateinit var btnQuality: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isControlsVisible = true
    private var isUserSeeking = false

    private var videoUrl: String = ""
    private var title: String = ""
    private var subjectId: String = ""
    private var posterUrl: String = ""
    private var season: Int = 0
    private var episode: Int = 0

    private val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    private var speedIndex = 1

    private val resizeModes = listOf(
        AspectRatioFrameLayout.RESIZE_MODE_FIT to "FIT",
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "ZOOM",
        AspectRatioFrameLayout.RESIZE_MODE_FILL to "FILL"
    )
    private var resizeIndex = 0

    private val updateProgressRunnable = object : Runnable {
        override fun run() {
            player?.let { p ->
                if (!isUserSeeking && p.isPlaying) {
                    val current = p.currentPosition
                    val duration = p.duration.coerceAtLeast(0L)
                    playerSeekBar.max = duration.toInt()
                    playerSeekBar.progress = current.toInt()
                    tvCurrentPosition.text = formatTime(current)
                    tvTotalDuration.text = formatTime(duration)
                }
            }
            handler.postDelayed(this, 1000)
        }
    }

    private val hideControlsRunnable = Runnable {
        hideControls()
    }

    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.appcompat.app.AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        setContentView(R.layout.activity_player)

        videoUrl = intent.getStringExtra("EXTRA_VIDEO_URL") ?: ""
        title = intent.getStringExtra("EXTRA_TITLE") ?: "CRISBOX"
        subjectId = intent.getStringExtra("EXTRA_SUBJECT_ID") ?: ""
        posterUrl = intent.getStringExtra("EXTRA_POSTER") ?: ""
        season = intent.getIntExtra("EXTRA_SEASON", 0)
        episode = intent.getIntExtra("EXTRA_EPISODE", 0)

        initViews()
        initializePlayer(videoUrl)
    }

    private fun initViews() {
        playerView = findViewById(R.id.playerView)
        customControls = findViewById(R.id.customControls)
        progressBar = findViewById(R.id.playerBuffering)

        val btnBack = customControls.findViewById<ImageView>(R.id.btnPlayerBack)
        val tvTitle = customControls.findViewById<TextView>(R.id.tvPlayerTitle)
        val tvEpisode = customControls.findViewById<TextView>(R.id.tvPlayerEpisode)

        btnPlayPause = customControls.findViewById(R.id.btnPlayPause)
        btnRewind10 = customControls.findViewById(R.id.btnRewind10)
        btnForward10 = customControls.findViewById(R.id.btnForward10)
        playerSeekBar = customControls.findViewById(R.id.playerSeekBar)
        tvCurrentPosition = customControls.findViewById(R.id.tvCurrentPosition)
        tvTotalDuration = customControls.findViewById(R.id.tvTotalDuration)
        btnAspectRatio = customControls.findViewById(R.id.btnAspectRatio)
        btnSpeed = customControls.findViewById(R.id.btnSpeed)
        btnQuality = customControls.findViewById(R.id.btnQuality)

        tvTitle.text = title
        tvEpisode.text = if (season > 0 && episode > 0) "S$season:E$episode" else "HD"

        btnBack.setOnClickListener { finish() }

        btnPlayPause.setOnClickListener {
            player?.let { p ->
                if (p.isPlaying) {
                    p.pause()
                    btnPlayPause.setImageResource(R.drawable.ic_play)
                } else {
                    p.play()
                    btnPlayPause.setImageResource(R.drawable.ic_pause)
                    resetHideControlsTimer()
                }
            }
        }

        btnRewind10.setOnClickListener {
            player?.let { p ->
                val target = (p.currentPosition - 10000).coerceAtLeast(0L)
                p.seekTo(target)
                resetHideControlsTimer()
            }
        }

        btnForward10.setOnClickListener {
            player?.let { p ->
                val target = (p.currentPosition + 10000).coerceAtMost(p.duration)
                p.seekTo(target)
                resetHideControlsTimer()
            }
        }

        btnSpeed.setOnClickListener {
            speedIndex = (speedIndex + 1) % speeds.size
            val sp = speeds[speedIndex]
            btnSpeed.text = "${sp}x"
            player?.playbackParameters = PlaybackParameters(sp)
            resetHideControlsTimer()
        }

        btnAspectRatio.setOnClickListener {
            resizeIndex = (resizeIndex + 1) % resizeModes.size
            val (mode, label) = resizeModes[resizeIndex]
            playerView.resizeMode = mode
            btnAspectRatio.text = label
            resetHideControlsTimer()
        }

        playerSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    tvCurrentPosition.text = formatTime(progress.toLong())
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
                handler.removeCallbacks(hideControlsRunnable)
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
                seekBar?.let { player?.seekTo(it.progress.toLong()) }
                resetHideControlsTimer()
            }
        })

        playerView.setOnClickListener {
            if (isControlsVisible) hideControls() else showControls()
        }
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayer(url: String) {
        try {
            // Use real device User-Agent for CDN requests too — consistent fingerprint across API + CDN
            val realUserAgent = DeviceInfo.buildUserAgent(this)
            val okHttpClient = ApiClient.getOkHttpClient(this).newBuilder()
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", realUserAgent)
                        .build()
                    chain.proceed(req)
                }.build()

            val dataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
                .setUserAgent(realUserAgent)

            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

            player = ExoPlayer.Builder(this)
                .setMediaSourceFactory(mediaSourceFactory)
                .build().apply {
                    playerView.player = this
                    val mediaItem = MediaItem.fromUri(url)
                    setMediaItem(mediaItem)

                    // Resume saved progress
                    if (subjectId.isNotEmpty()) {
                        val saved = WatchlistManager.getInstance(this@PlayerActivity).getProgress(subjectId)
                        if (saved != null && saved.lastPositionMs > 5000 && saved.lastPositionMs < (saved.durationMs - 10000)) {
                            seekTo(saved.lastPositionMs)
                        }
                    }

                    prepare()
                    playWhenReady = true

                    addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(state: Int) {
                            when (state) {
                                Player.STATE_BUFFERING -> progressBar.visibility = View.VISIBLE
                                Player.STATE_READY -> {
                                    progressBar.visibility = View.GONE
                                    btnPlayPause.setImageResource(R.drawable.ic_pause)
                                }
                                Player.STATE_ENDED -> {
                                    progressBar.visibility = View.GONE
                                    btnPlayPause.setImageResource(R.drawable.ic_play)
                                    showControls()
                                }
                                Player.STATE_IDLE -> progressBar.visibility = View.GONE
                            }
                        }

                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            btnPlayPause.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            progressBar.visibility = View.GONE
                        }
                    })
                }

            handler.post(updateProgressRunnable)
            resetHideControlsTimer()
        } catch (_: Exception) {
            progressBar.visibility = View.GONE
        }
    }

    private fun showControls() {
        customControls.visibility = View.VISIBLE
        isControlsVisible = true
        resetHideControlsTimer()
    }

    private fun hideControls() {
        if (player?.isPlaying == true) {
            customControls.visibility = View.GONE
            isControlsVisible = false
        }
    }

    private fun resetHideControlsTimer() {
        handler.removeCallbacks(hideControlsRunnable)
        handler.postDelayed(hideControlsRunnable, 3500)
    }

    private fun formatTime(millis: Long): String {
        val totalSec = TimeUnit.MILLISECONDS.toSeconds(millis)
        val hours = totalSec / 3600
        val minutes = (totalSec % 3600) / 60
        val seconds = totalSec % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    private fun saveCurrentProgress() {
        player?.let { p ->
            val pos = p.currentPosition
            val dur = p.duration
            if (subjectId.isNotEmpty() && dur > 0) {
                val progress = WatchProgress(
                    subjectId = subjectId,
                    title = title,
                    posterUrl = posterUrl,
                    season = season,
                    episode = episode,
                    lastPositionMs = pos,
                    durationMs = dur
                )
                WatchlistManager.getInstance(this).saveProgress(progress)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        saveCurrentProgress()
        player?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        saveCurrentProgress()
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
    }
}
