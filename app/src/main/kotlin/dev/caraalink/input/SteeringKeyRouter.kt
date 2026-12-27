package dev.caraalink.input

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import dev.caraalink.aa.AaSessionProbe
import dev.caraalink.diagnostics.DiagnosticEventStore
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.settings.AppSettings
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Pure-JVM mapping and parsing helpers for car steering-wheel & media buttons.
 *
 * Normalizes alternate head-unit key codes (CHANNEL_UP/DOWN, NAVIGATE_NEXT/PREVIOUS,
 * MEDIA_SKIP_*, MEDIA_STEP_*) into canonical Android Auto key codes so media apps
 * actually respond, and parses both JSON and binary PXC key payloads.
 */
object SteeringKeyMapper {

    const val KEYCODE_HOME = 3
    const val KEYCODE_BACK = 4
    const val KEYCODE_CALL = 5
    const val KEYCODE_ENDCALL = 6
    const val KEYCODE_DPAD_UP = 19
    const val KEYCODE_DPAD_DOWN = 20
    const val KEYCODE_DPAD_LEFT = 21
    const val KEYCODE_DPAD_RIGHT = 22
    const val KEYCODE_DPAD_CENTER = 23
    const val KEYCODE_ENTER = 66
    const val KEYCODE_HEADSETHOOK = 79
    const val KEYCODE_SEARCH = 84
    const val KEYCODE_MEDIA_PLAY_PAUSE = 85
    const val KEYCODE_MEDIA_STOP = 86
    const val KEYCODE_MEDIA_NEXT = 87
    const val KEYCODE_MEDIA_PREVIOUS = 88
    const val KEYCODE_MEDIA_REWIND = 89
    const val KEYCODE_MEDIA_FAST_FORWARD = 90
    const val KEYCODE_MEDIA_PLAY = 126
    const val KEYCODE_MEDIA_PAUSE = 127
    const val KEYCODE_CHANNEL_UP = 166
    const val KEYCODE_CHANNEL_DOWN = 167
    const val KEYCODE_VOICE_ASSIST = 231
    const val KEYCODE_NAVIGATE_PREVIOUS = 260
    const val KEYCODE_NAVIGATE_NEXT = 261
    const val KEYCODE_MEDIA_SKIP_FORWARD = 272
    const val KEYCODE_MEDIA_SKIP_BACKWARD = 273
    const val KEYCODE_MEDIA_STEP_FORWARD = 274
    const val KEYCODE_MEDIA_STEP_BACKWARD = 275

    /** Key codes declared in Android Auto's InputSourceService.keycodes_supported. */
    val SUPPORTED_AA_KEYCODES: List<Int> = listOf(
        KEYCODE_HOME,
        KEYCODE_BACK,
        KEYCODE_CALL,
        KEYCODE_ENDCALL,
        KEYCODE_DPAD_UP,
        KEYCODE_DPAD_DOWN,
        KEYCODE_DPAD_LEFT,
        KEYCODE_DPAD_RIGHT,
        KEYCODE_DPAD_CENTER,
        KEYCODE_ENTER,
        KEYCODE_HEADSETHOOK,
        KEYCODE_SEARCH,
        KEYCODE_MEDIA_PLAY_PAUSE,
        KEYCODE_MEDIA_STOP,
        KEYCODE_MEDIA_NEXT,
        KEYCODE_MEDIA_PREVIOUS,
        KEYCODE_MEDIA_REWIND,
        KEYCODE_MEDIA_FAST_FORWARD,
        KEYCODE_MEDIA_PLAY,
        KEYCODE_MEDIA_PAUSE,
        KEYCODE_VOICE_ASSIST,
    )

    private val MEDIA_KEYCODES = setOf(
        KEYCODE_HEADSETHOOK,
        KEYCODE_MEDIA_PLAY_PAUSE,
        KEYCODE_MEDIA_STOP,
        KEYCODE_MEDIA_NEXT,
        KEYCODE_MEDIA_PREVIOUS,
        KEYCODE_MEDIA_REWIND,
        KEYCODE_MEDIA_FAST_FORWARD,
        KEYCODE_MEDIA_PLAY,
        KEYCODE_MEDIA_PAUSE,
    )

    private val NAV_AND_CALL_KEYCODES = setOf(
        KEYCODE_HOME,
        KEYCODE_BACK,
        KEYCODE_CALL,
        KEYCODE_ENDCALL,
        KEYCODE_DPAD_UP,
        KEYCODE_DPAD_DOWN,
        KEYCODE_DPAD_LEFT,
        KEYCODE_DPAD_RIGHT,
        KEYCODE_DPAD_CENTER,
        KEYCODE_ENTER,
        KEYCODE_SEARCH,
        KEYCODE_VOICE_ASSIST,
    )

    private val JSON_KEY_REGEX = Regex(
        """"(?:keyCode|keycode|key|mediaKey|code|keyEvent|button|btn)"\s*:\s*(-?\d+)""",
    )

    /** Returns the canonical Android keyCode for Android Auto, or null if unsupported. */
    fun normalize(rawKeyCode: Int): Int? = when (rawKeyCode) {
        KEYCODE_CHANNEL_UP,
        KEYCODE_NAVIGATE_NEXT,
        KEYCODE_MEDIA_SKIP_FORWARD,
        KEYCODE_MEDIA_STEP_FORWARD,
        -> KEYCODE_MEDIA_NEXT

        KEYCODE_CHANNEL_DOWN,
        KEYCODE_NAVIGATE_PREVIOUS,
        KEYCODE_MEDIA_SKIP_BACKWARD,
        KEYCODE_MEDIA_STEP_BACKWARD,
        -> KEYCODE_MEDIA_PREVIOUS

        in MEDIA_KEYCODES,
        in NAV_AND_CALL_KEYCODES,
        -> rawKeyCode

        else -> null
    }

    /** True if [keyCode] (raw or normalized) is a media playback control button. */
    fun isMediaKey(keyCode: Int): Boolean {
        val normalized = normalize(keyCode) ?: return false
        return normalized in MEDIA_KEYCODES
    }

    /** True if [keyCode] is any steering-wheel / navigation / media key we route. */
    fun isSteeringKey(keyCode: Int): Boolean = normalize(keyCode) != null

    /**
     * Extracts a steering/media keyCode from a PXC control message payload.
     * Supports both JSON payloads (`{"keyCode": 87}`, etc.) and binary 4-to-8-byte
     * little-endian integer payloads sent by some CarbitLink / EasyConnection head units.
     */
    fun parsePxcKeyPayload(body: ByteArray): Int? {
        if (body.isEmpty()) return null
        val text = body.toString(Charsets.UTF_8).trim()
        if (text.startsWith("{")) {
            for (match in JSON_KEY_REGEX.findAll(text)) {
                val raw = match.groupValues[1].toIntOrNull() ?: continue
                normalize(raw)?.let { return it }
            }
            return null
        }
        // Binary fallback: accept 4..8 byte LE int32 values matching a known steering/media key.
        if (body.size in 4..8) {
            val bb = ByteBuffer.wrap(body).order(ByteOrder.LITTLE_ENDIAN)
            val first = bb.getInt(0)
            normalize(first)?.let { return it }
            if (body.size >= 8) {
                val second = bb.getInt(4)
                normalize(second)?.let { return it }
            }
        }
        return null
    }
}

/**
 * Unified router for steering-wheel and media button events arriving from:
 * - Bluetooth AVRCP (`SteeringMediaButtonReceiver` / `SteeringMediaSession`)
 * - CarbitLink / EasyConnection mirror key events (`CarSession.onKey`)
 * - PXC control channel key packets (`PxcChannel`)
 * - Foreground activity (`MainActivity.dispatchKeyEvent`)
 */
object SteeringKeyRouter {

    enum class Route { IGNORED_DISABLED, UNMAPPED, IGNORED_UP_OR_REPEAT, AA_INPUT, AUDIO_MANAGER }

    /** Guards against re-entrant loops when dispatching fallback keys through AudioManager. */
    @Volatile
    private var dispatchingFallback = false

    fun handleKeyEvent(context: Context, event: KeyEvent, source: String): Boolean {
        if (dispatchingFallback) return false
        if (!AppSettings.steeringControlsEnabled(context)) return false
        val normalized = SteeringKeyMapper.normalize(event.keyCode) ?: run {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                log(context, "$source UNMAPPED keyCode=${event.keyCode} (${KeyEvent.keyCodeToString(event.keyCode)}) scanCode=${event.scanCode}")
            }
            return false
        }
        // Swallow ACTION_UP for keys we handle on ACTION_DOWN; treat first repeat as long press.
        if (event.action == KeyEvent.ACTION_UP) return true
        if (event.action != KeyEvent.ACTION_DOWN) return false
        if (event.repeatCount > 1) return true
        val longPress = event.repeatCount == 1
        val route = dispatchNormalized(context, event.keyCode, normalized, source, longPress)
        return route == Route.AA_INPUT || route == Route.AUDIO_MANAGER
    }

    /** Handles a raw integer key event from CarbitLink mirror control or PXC. */
    fun handleCarKey(context: Context, rawKeyCode: Int, source: String, longPress: Boolean = false): Boolean {
        if (!AppSettings.steeringControlsEnabled(context)) return false
        val normalized = SteeringKeyMapper.normalize(rawKeyCode) ?: run {
            log(context, "$source UNMAPPED raw=$rawKeyCode (0x%04X)".format(rawKeyCode))
            return false
        }
        val route = dispatchNormalized(context, rawKeyCode, normalized, source, longPress)
        return route == Route.AA_INPUT || route == Route.AUDIO_MANAGER
    }

    /** Parses and dispatches a PXC key message body (JSON or binary). */
    fun handlePxcKey(context: Context, cmd: Int, body: ByteArray): Boolean {
        if (!AppSettings.steeringControlsEnabled(context)) return false
        val normalized = SteeringKeyMapper.parsePxcKeyPayload(body) ?: return false
        val source = "PXC(0x%08X)".format(cmd)
        val route = dispatchNormalized(context, normalized, normalized, source, longPress = false)
        return route == Route.AA_INPUT || route == Route.AUDIO_MANAGER
    }

    /** Sends a synthetic media command (used by the Settings/Diagnostics test buttons). */
    fun sendTestKey(context: Context, keyCode: Int): Route {
        val normalized = SteeringKeyMapper.normalize(keyCode) ?: return Route.UNMAPPED
        return dispatchNormalized(context, keyCode, normalized, source = "TEST", longPress = false)
    }

    private fun dispatchNormalized(
        context: Context,
        rawKeyCode: Int,
        normalized: Int,
        source: String,
        longPress: Boolean,
    ): Route {
        val appCtx = context.applicationContext
        val name = KeyEvent.keyCodeToString(normalized)

        // 1. Primary path: forward normalized key directly to Android Auto INPUT_SOURCE.
        val probe = AaSessionProbe.active
        if (probe != null && probe.isInputReady && probe.sendKey(normalized, longPress)) {
            val detail = "$source -> AA INPUT_SOURCE raw=$rawKeyCode norm=$normalized ($name) longPress=$longPress"
            log(appCtx, detail)
            return Route.AA_INPUT
        }

        // 2. Fallback for media keys when AA isn't ready yet: dispatch to active media player.
        if (SteeringKeyMapper.isMediaKey(normalized)) {
            val am = appCtx.getSystemService(AudioManager::class.java)
            if (am != null) {
                dispatchingFallback = true
                try {
                    val now = SystemClock.uptimeMillis()
                    am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, normalized, 0))
                    am.dispatchMediaKeyEvent(KeyEvent(now, now + 40, KeyEvent.ACTION_UP, normalized, 0))
                } finally {
                    dispatchingFallback = false
                }
                log(appCtx, "$source -> AudioManager raw=$rawKeyCode norm=$normalized ($name)")
                return Route.AUDIO_MANAGER
            }
        }

        log(appCtx, "$source IGNORED (AA not ready) raw=$rawKeyCode norm=$normalized ($name)")
        return Route.IGNORED_UP_OR_REPEAT
    }

    private fun log(context: Context, message: String) {
        DiagnosticLogger(context, "steering").log(message)
        val ui = dev.caraalink.connection.ConnectionManager.uiState.value
        DiagnosticEventStore.record(
            context = context,
            category = "STEERING",
            message = message,
            state = ui.state,
            transport = ui.transport,
        )
    }
}
