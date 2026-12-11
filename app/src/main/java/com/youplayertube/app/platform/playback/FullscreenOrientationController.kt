package com.youplayertube.app.platform.playback

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.media3.common.Player
import com.youplayertube.app.domain.DisplayedVideoShape
import com.youplayertube.app.domain.MediaKind
import com.youplayertube.app.domain.displayedVideoShape

/** Window policy only: never writes system rotation settings or owns playback. */
class FullscreenOrientationController(
    private val activity: Activity,
    private val engine: PlaybackEngine,
    saved: Bundle?,
) {
    private var previous: Int? = saved?.takeIf { it.containsKey(KEY) }?.getInt(KEY)
    private var fullscreen = false
    private var visible = false
    private var pip = false
    private var released = false
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = sync()
    }

    init { engine.player.addListener(listener) }
    fun setFullscreen(value: Boolean) { fullscreen = value; sync() }
    fun setVisible(value: Boolean) { visible = value; sync() }
    fun setPip(value: Boolean) { pip = value; sync() }
    fun save(out: Bundle) { previous?.let { out.putInt(KEY, it) } }

    private fun request(value: Int) {
        if (activity.requestedOrientation != value) activity.requestedOrientation = value
    }
    private fun restore() {
        previous?.let(::request)
        previous = null
    }
    private fun sync() {
        if (released) return
        if (!fullscreen || !visible || pip || engine.record == null || activity.isFinishing || activity.isDestroyed) {
            restore()
            return
        }
        // Capture once: queue geometry events must not save our own override as
        // the policy to restore when leaving fullscreen or entering PiP.
        if (previous == null) previous = activity.requestedOrientation
        if (engine.record?.kind != MediaKind.VIDEO) return
        // Media3 VideoSize is already rotation-adjusted on our minSdk26+ decoder path.
        // Format.rotationDegrees is encoded metadata; applying it here again is wrong.
        val size = engine.player.videoSize
        // SENSOR axis requests honour explicit fullscreen even with auto-rotate off;
        // USER axis requests would defer to that lock. No global setting is changed.
        when (displayedVideoShape(size.width, size.height, size.pixelWidthHeightRatio)) {
            DisplayedVideoShape.LANDSCAPE -> request(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
            DisplayedVideoShape.PORTRAIT -> request(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT)
            DisplayedVideoShape.SQUARE -> request(ActivityInfo.SCREEN_ORIENTATION_LOCKED)
            DisplayedVideoShape.UNKNOWN -> Unit // Wait for output geometry; never guess an axis.
        }
    }
    fun release() {
        if (released) return
        restore()
        released = true
        engine.player.removeListener(listener)
    }
    companion object { private const val KEY = "fullscreen.orientation.previousPolicy" }
}
