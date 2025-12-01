package com.nyandori.dailybreaddevotions

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.nyandori.dailybreaddevotions.databinding.ActivityDailyDevotionBinding
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import java.util.regex.Pattern

class DailyDevotionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDailyDevotionBinding
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var exoPlayer: ExoPlayer? = null // Renamed for clarity
    // This companion object pattern works, but see the "Best Practice Tip" below.
    companion object {
        var dailyDevotion: DailyBreadDevotion = DailyBreadDevotion()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyDevotionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.app_title)


        populateUi()
        setupClickListeners()
    }



    // 4. Handle the toolbar's back button press
    // This function is called when the user presses the back arrow in the toolbar.
    override fun onSupportNavigateUp(): Boolean {
        // This tells the activity to handle the press as if the user pressed the system's back button.
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun populateUi() {
        Log.d("DailyDevotionActivity", "Displaying devotion: ${dailyDevotion.title}")
        binding.devotionTitle.text = dailyDevotion.title
        binding.firstReadings.text = dailyDevotion.first_reading.first_readings
        binding.firstReadingBibleChapter.text = dailyDevotion.first_reading.first_bible_chapter
    }



    private fun setupClickListeners() {
        binding.responsorialPsalm.setOnClickListener {
            val intent = Intent(this, ResponsorialPsalm::class.java)
            // Note: Passing data this way can be risky. See tip below.
            ResponsorialPsalm.dailyDevotion = dailyDevotion
            startActivity(intent)
        }
    }
    // --- ExoPlayer Lifecycle Management (This logic is good and remains the same) ---

    override fun onStart() {
        super.onStart()
        // This single function will now decide which player to set up
        setupMediaViews()
    }


    override fun onStop() {
        super.onStop()
        // Only release ExoPlayer, the YouTube library handles its own lifecycle
        releaseExoPlayer()
    }

    private fun setupMediaViews() {
        val songUrl = dailyDevotion.song
        if (songUrl.isNotBlank()) {
            if (isYouTubeUrl(songUrl)) {
                binding.audioPlayerControls.visibility = View.GONE // Hide audio controls
                initializeYouTubePlayer(songUrl)
            } else {
                initializeExoPlayer(songUrl)
            }
        } else {
            // Hide everything if no URL
            binding.youtubePlayerView.visibility = View.GONE
            binding.audioPlayerControls.visibility = View.GONE
        }
    }

    private fun initializeExoPlayer(url: String) {
        // Show our custom controls, not the PlayerView
        binding.youtubePlayerView.visibility = View.GONE
        binding.audioPlayerControls.visibility = View.VISIBLE

        // The rest of the ExoPlayer setup is the same
        exoPlayer = ExoPlayer.Builder(this).build().apply {
            val mediaItem = MediaItem.fromUri(url.toUri())
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true // Start playing automatically if you want
        }

        // --- Wire up the new UI controls ---
        setupPlayerUi()
    }
    private fun setupPlayerUi() {
        // 1. Play/Pause button listener
        binding.playPauseButton.setOnClickListener {
            if (exoPlayer?.isPlaying == true) {
                exoPlayer?.pause()
            } else {
                exoPlayer?.play()
            }
        }

        // 2. Listen to player state changes to update the button icon
        exoPlayer?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    binding.playPauseButton.setIconResource(R.drawable.ic_pause)
                    updateSeekBar() // Start updating the seekbar
                } else {
                    binding.playPauseButton.setIconResource(R.drawable.ic_play_arrow)
                    handler.removeCallbacksAndMessages(null) // Stop updating
                }
            }
        })

        // 3. Listen to user interaction with the seek bar
        binding.audioSeekBar.addOnChangeListener { slider, value, fromUser ->
            if (fromUser) {
                val position = (exoPlayer?.duration ?: 0) * value / 100
                exoPlayer?.seekTo(position.toLong())
            }
        }
    }

    // 4. Function to periodically update the seek bar's progress
    private fun updateSeekBar() {
        val duration = exoPlayer?.duration ?: 0
        val position = exoPlayer?.currentPosition ?: 0
        if (duration > 0) {
            val progress = (position * 100 / duration).toInt()
            binding.audioSeekBar.value = progress.toFloat()
        }

        // Repeat this check every second
        handler.postDelayed(::updateSeekBar, 1000)
    }
    private fun initializeYouTubePlayer(url: String) {
        // Hide ExoPlayer, show YouTube player
        binding.audioPlayerControls.visibility = View.GONE
        binding.youtubePlayerView.visibility = View.VISIBLE

        val videoId = extractYouTubeVideoId(url)
        if (videoId == null) {
            Log.e("YouTube", "Could not extract video ID from URL: $url")
            binding.youtubePlayerView.visibility = View.GONE
            return
        }



        val youTubePlayerView = binding.youtubePlayerView
        lifecycle.addObserver(youTubePlayerView)

        youTubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                //val videoId = "S0Q4gqBUs7c"
                youTubePlayer.loadVideo(videoId, 0f)
            }
        })


    }

    private fun releaseExoPlayer() {
        handler.removeCallbacksAndMessages(null) // Stop the handler
        exoPlayer?.release()
        exoPlayer = null
    }


    // --- Helper Functions ---

    private fun isYouTubeUrl(url: String): Boolean {
        return url.contains("youtube.com") || url.contains("youtu.be")
    }

    private fun extractYouTubeVideoId(url: String): String? {
        val pattern = "(?<=watch\\?v=|/videos/|embed\\/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%\u200C\u200B2F|youtu.be%2F|%2Fv%2F)[^#\\&\\?\\n]*"
        val compiledPattern = Pattern.compile(pattern)
        val matcher = compiledPattern.matcher(url)
        return if (matcher.find()) matcher.group() else null
    }



}