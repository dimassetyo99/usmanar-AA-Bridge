package dev.caraalink.input

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import dev.caraalink.settings.AppSettings

/**
 * Lightweight platform [MediaSession] that captures Bluetooth AVRCP steering-wheel
 * media buttons *only* while an Android Auto session is live and steering controls
 * are enabled. Deactivated automatically when AA closes so phone media apps
 * (Spotify, YouTube Music, etc.) keep normal button routing outside the car.
 */
object SteeringMediaSession {

    private const val TAG = "ErtigaSteeringSession"
    private const val SUPPORTED_ACTIONS: Long =
        PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_REWIND or
            PlaybackState.ACTION_FAST_FORWARD

    private val mainHandler = Handler(Looper.getMainLooper())
    private var session: MediaSession? = null

    fun setActive(context: Context, active: Boolean) {
        val appCtx = context.applicationContext
        mainHandler.post {
            val shouldBeActive = active && AppSettings.steeringControlsEnabled(appCtx)
            if (!shouldBeActive) {
                session?.let {
                    it.isActive = false
                    it.release()
                }
                session = null
                return@post
            }
            val current = session ?: createSession(appCtx).also { session = it }
            current.setPlaybackState(
                PlaybackState.Builder()
                    .setActions(SUPPORTED_ACTIONS)
                    .setState(PlaybackState.STATE_PLAYING, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f, SystemClock.elapsedRealtime())
                    .build(),
            )
            current.isActive = true
        }
    }

    private fun createSession(appCtx: Context): MediaSession {
        return MediaSession(appCtx, TAG).apply {
            val buttonIntent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                component = ComponentName(appCtx, SteeringMediaButtonReceiver::class.java)
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            setMediaButtonReceiver(PendingIntent.getBroadcast(appCtx, 0, buttonIntent, flags))
            setCallback(object : MediaSession.Callback() {
                override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
                    val event: KeyEvent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        mediaButtonIntent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        mediaButtonIntent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
                    }
                    return event != null && SteeringKeyRouter.handleKeyEvent(appCtx, event, "MEDIA_SESSION")
                }

                override fun onPlay() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_PLAY, "MEDIA_SESSION_CB")
                }

                override fun onPause() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_PAUSE, "MEDIA_SESSION_CB")
                }

                override fun onStop() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_STOP, "MEDIA_SESSION_CB")
                }

                override fun onSkipToNext() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_NEXT, "MEDIA_SESSION_CB")
                }

                override fun onSkipToPrevious() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_PREVIOUS, "MEDIA_SESSION_CB")
                }

                override fun onRewind() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_REWIND, "MEDIA_SESSION_CB")
                }

                override fun onFastForward() {
                    SteeringKeyRouter.handleCarKey(appCtx, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, "MEDIA_SESSION_CB")
                }
            }, mainHandler)
        }
    }
}
