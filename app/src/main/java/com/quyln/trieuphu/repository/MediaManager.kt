package com.quyln.trieuphu.repository

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.quyln.trieuphu.model.App
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MediaManager private constructor() {
    private var playerBG: MediaPlayer? = null
    private var playerGame: MediaPlayer? = null
    private var isPauseBG = false
    private var isPauseGame = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    @Volatile
    private var currentVolume: Float = CommonUtils.instance!!.getSoundVolume() / 100f

    fun setVolume(value: Float) {
        currentVolume = value.coerceIn(0f, 1f)
        try {
            playerBG?.setVolume(currentVolume, currentVolume)
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        }
        try {
            playerGame?.setVolume(currentVolume, currentVolume)
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        }
    }

    fun playBG(song: Int) {
        playerBG?.release()
        playerBG = MediaPlayer.create(App.instance, song)?.apply {
            isLooping = true
            setVolume(currentVolume, currentVolume)
            start()
        }
    }

    fun playGame(song: Int, event: MediaPlayer.OnCompletionListener?) {
        executor.execute(Runnable execute@{
            try {
                if (playerGame != null) {
                    playerGame!!.release()
                    playerGame = null
                }

                playerGame = MediaPlayer.create(App.instance, song)
                if (playerGame == null) return@execute

                playerGame!!.setVolume(currentVolume, currentVolume)
                playerGame!!.setOnCompletionListener { mp: MediaPlayer? ->
                    mainHandler.post {
                        event?.onCompletion(mp)
                    }
                }

                playerGame!!.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        })
    }

    fun playSong() {
        if (playerBG != null && isPauseBG) {
            isPauseBG = false
            playerBG!!.start()
        }

        if (playerGame != null && isPauseGame) {
            isPauseGame = false
            playerGame!!.start()
        }
    }

    fun pauseSong() {
        if (playerBG != null && playerBG!!.isPlaying) {
            playerBG!!.pause()
            isPauseBG = true
        }
        if (playerGame != null && playerGame!!.isPlaying) {
            playerGame!!.pause()
            isPauseGame = true
        }
    }

    fun stopBG() {
        if (playerBG != null) {
            playerBG!!.reset()
        }
    }

    fun stopPlayGame() {
        if (playerGame != null) {
            playerGame!!.reset()
        }
    }

    companion object {
        @JvmStatic
        var instance: MediaManager? = null
            get() {
                if (field == null) {
                    field = MediaManager()
                }
                return field
            }
            private set
    }
}