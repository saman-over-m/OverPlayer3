package com.overplayer.app

import android.media.audiofx.BassBoost
import android.os.CountDownTimer
import android.media.audiofx.Equalizer
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    companion object {
        @Volatile private var activeService: PlaybackService? = null
        fun applySoundPreset(name: String, bass: Int) { activeService?.applyPreset(name, bass) }
        fun startSleepTimer(minutes: Int) { activeService?.startTimer(minutes) }
        fun cancelSleepTimer() { activeService?.sleepTimer?.cancel(); activeService?.sleepTimer = null }
    }
    private var mediaSession: MediaSession? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var sleepTimer: CountDownTimer? = null

    override fun onCreate() {
        super.onCreate()
        activeService = this
        val player = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(
                AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true
            )
            setHandleAudioBecomingNoisy(true)
            addAnalyticsListener(object : AnalyticsListener {
                override fun onAudioSessionIdChanged(eventTime: AnalyticsListener.EventTime, audioSessionId: Int) {
                    attachEffects(audioSessionId)
                }
            })
        }
        mediaSession = MediaSession.Builder(this, player).build()
    }

    private fun attachEffects(sessionId: Int) {
        releaseEffects()
        runCatching {
            equalizer = Equalizer(0, sessionId).apply { enabled = true }
            bassBoost = BassBoost(0, sessionId).apply { enabled = true }
        }
    }

    private fun startTimer(minutes: Int) {
        sleepTimer?.cancel()
        if (minutes <= 0) return
        sleepTimer = object : CountDownTimer(minutes * 60_000L, 1_000L) {
            override fun onTick(millisUntilFinished: Long) = Unit
            override fun onFinish() { mediaSession?.player?.pause(); sleepTimer = null }
        }.start()
    }

    private fun applyPreset(name: String, bass: Int) {
        runCatching {
            val eq = equalizer ?: return
            val range = eq.bandLevelRange
            val levels = when (name) {
                "Bass Boost" -> listOf(700, 500, 250, 0, -100)
                "Vocal" -> listOf(-150, 100, 450, 550, 250)
                "Classical" -> listOf(350, 200, -100, 180, 400)
                "Electronic" -> listOf(500, 250, -100, 250, 500)
                else -> listOf(0, 0, 0, 0, 0)
            }
            val bands = eq.numberOfBands.toInt()
            for (i in 0 until bands) {
                val raw = levels.getOrElse(i) { 0 } + (bass - 50) * (if (i < 2) 12 else 2)
                eq.setBandLevel(i.toShort(), raw.coerceIn(range[0].toInt(), range[1].toInt()).toShort())
            }
            bassBoost?.setStrength((bass * 100).coerceIn(0, 1000).toShort())
        }
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }; equalizer = null
        runCatching { bassBoost?.release() }; bassBoost = null
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run { player.release(); release() }
        mediaSession = null
        activeService = null
        sleepTimer?.cancel(); sleepTimer = null
        releaseEffects()
        super.onDestroy()
    }
}
