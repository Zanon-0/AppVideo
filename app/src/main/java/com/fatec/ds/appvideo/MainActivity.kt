package com.exemplo.videoplayer

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.fatec.ds.appvideo.R

class MainActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var btnPlayPause: Button
    private lateinit var controlsLayout: LinearLayout

    private var isFullScreen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        controlsLayout = findViewById(R.id.controlsLayout)

        val btnVideo1: Button = findViewById(R.id.btnVideo1)
        val btnVideo2: Button = findViewById(R.id.btnVideo2)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        val btnFullScreen: Button = findViewById(R.id.btnFullScreen)

        initPlayer()

        btnVideo1.setOnClickListener {
            playVideoFromRaw(R.raw.video1)
        }

        btnVideo2.setOnClickListener {
            playVideoFromRaw(R.raw.video2)
        }

        btnPlayPause.setOnClickListener {
            player?.let { exoPlayer ->
                if (exoPlayer.isPlaying) {
                    exoPlayer.pause()
                } else {
                    exoPlayer.play()
                }
            }
        }

        btnFullScreen.setOnClickListener {
            toggleFullScreen()
        }
    }

    private fun initPlayer() {
        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
            playerView.player = exoPlayer

            exoPlayer.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    btnPlayPause.text = if (isPlaying) "Pausar" else "Reproduzir"
                }
            })
        }

        playVideoFromRaw(R.raw.video1)
    }

    private fun playVideoFromRaw(rawResId: Int) {
        val uri = Uri.parse("android.resource://$packageName/$rawResId")
        val mediaItem = MediaItem.fromUri(uri)

        player?.apply {
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }

    private fun toggleFullScreen() {
        isFullScreen = !isFullScreen

        if (isFullScreen) {
            controlsLayout.visibility = View.GONE

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.let { controller ->
                    controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                    controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }

            supportActionBar?.hide()
        } else {
            controlsLayout.visibility = View.VISIBLE

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            }

            supportActionBar?.show()
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}