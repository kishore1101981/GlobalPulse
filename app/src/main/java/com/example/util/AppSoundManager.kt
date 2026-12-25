package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R

/**
 * Plays a crisp 2-second opening sound effect when WorldPulse launches.
 * Exit/close sound effects are intentionally disabled, and users can toggle
 * the opening sound on or off inside Settings.
 */
object AppSoundManager {

    private const val TAG = "AppSoundManager"
    private const val PREFS_NAME = "worldpulse_sound_prefs"
    private const val KEY_OPEN_SOUND_ENABLED = "open_sound_enabled"
    private const val OPEN_PLAY_DURATION_MS = 2_000L

    @Volatile
    private var openPlayer: MediaPlayer? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private var stopOpenRunnable: Runnable? = null

    fun isOpenSoundEnabled(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_OPEN_SOUND_ENABLED, true)
    }

    fun setOpenSoundEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_OPEN_SOUND_ENABLED, enabled).apply()
        if (!enabled) {
            stopOpenSound()
        }
    }

    fun playOpenSound(context: Context) {
        val appContext = context.applicationContext
        if (!isOpenSoundEnabled(appContext)) return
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
                    if (openPlayer === player) stopOpenSound()
                    else runCatching { player.release() }
                }
                setOnErrorListener { player, _, _ ->
                    if (openPlayer === player) stopOpenSound()
                    else runCatching { player.release() }
                    true
                }
                prepareAsync()
                setOnPreparedListener { player ->
                    if (openPlayer === player) {
                        runCatching { player.start() }
                        val stopTask = Runnable { stopOpenSound() }
                        stopOpenRunnable = stopTask
                        mainHandler.postDelayed(stopTask, OPEN_PLAY_DURATION_MS)
                    } else {
                        runCatching { player.release() }
                    }
                }
            }
            openPlayer = mp
        }.onFailure { err ->
            Log.w(TAG, "Unable to play open sound: ${err.message}")
        }
    }

    fun stopOpenSound() {
        stopOpenRunnable?.let { mainHandler.removeCallbacks(it) }
        stopOpenRunnable = null
        val player = openPlayer
        openPlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
    }
}
