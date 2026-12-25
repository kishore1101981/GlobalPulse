package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R

/**
 * Plays the bundled airplane takeoff sound effect safely when WorldPulse
 * opens and closes, releasing native MediaPlayer resources automatically.
 */
object AppSoundManager {

    private const val TAG = "AppSoundManager"
    private const val CLOSE_PLAY_DURATION_MS = 2800L

    @Volatile
    private var openPlayer: MediaPlayer? = null

    @Volatile
    private var closePlayer: MediaPlayer? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private var stopCloseRunnable: Runnable? = null

    fun playOpenSound(context: Context) {
        val appContext = context.applicationContext
        stopOpenSound()
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setVolume(0.75f, 0.75f)
                val afd = appContext.resources.openRawResourceFd(R.raw.plane_takeoff)
                afd.use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                setOnCompletionListener { player ->
                    runCatching { player.release() }
                    if (openPlayer === player) openPlayer = null
                }
                setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    if (openPlayer === player) openPlayer = null
                    true
                }
                prepareAsync()
                setOnPreparedListener { player ->
                    runCatching { player.start() }
                }
            }
            openPlayer = mp
        }.onFailure { err ->
            Log.w(TAG, "Unable to play open sound: ${err.message}")
        }
    }

    fun playCloseSound(context: Context) {
        val appContext = context.applicationContext
        stopOpenSound()
        stopCloseSound()
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setVolume(0.65f, 0.65f)
                val afd = appContext.resources.openRawResourceFd(R.raw.plane_takeoff)
                afd.use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                setOnCompletionListener { player ->
                    runCatching { player.release() }
                    if (closePlayer === player) closePlayer = null
                }
                setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    if (closePlayer === player) closePlayer = null
                    true
                }
                prepare()
                // Start briefly into the jet pass for a crisp departure feel on exit
                val seekTarget = (duration / 4).coerceAtLeast(0)
                if (duration > 1000) {
                    seekTo(seekTarget)
                }
                start()
            }
            closePlayer = mp
            val stopRunnable = Runnable { stopCloseSound() }
            stopCloseRunnable = stopRunnable
            mainHandler.postDelayed(stopRunnable, CLOSE_PLAY_DURATION_MS)
        }.onFailure { err ->
            Log.w(TAG, "Unable to play close sound: ${err.message}")
        }
    }

    fun stopOpenSound() {
        val player = openPlayer
        openPlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
    }

    fun stopCloseSound() {
        stopCloseRunnable?.let { mainHandler.removeCallbacks(it) }
        stopCloseRunnable = null
        val player = closePlayer
        closePlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
    }
}
