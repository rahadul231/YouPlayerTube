package com.youplayertube.app.platform.playback

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.util.Rational
import kotlin.math.roundToInt
import androidx.compose.runtime.*
import androidx.media3.common.Player
import com.youplayertube.app.domain.*

/** Activity/window adapter only. Owns no decoder, media item or playback position. */
class LocalVideoPipController(private val activity: Activity, private val engine: PlaybackEngine) {
    private var released = false
    var active by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    internal var actions: List<RemoteAction> = emptyList()
        private set
    internal var windowAspectRatio = 16f / 9f
        private set
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (released || activity.isDestroyed) return
            if (active && engine.record == null) activity.finish()
            else updateParameters()
        }
    }
    init { engine.player.addListener(listener) }
    fun enter(): Boolean {
        if (released || activity.isFinishing || activity.isDestroyed) return false
        message = null
        if (!supportsLocalVideoPip(engine.record)) return unavailable("Picture-in-Picture is available for imported local videos only.")
        if (!activity.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE))
            return unavailable("Picture-in-Picture is not supported on this device.")
        val mode = activity.getSystemService(AppOpsManager::class.java)
            .checkOpNoThrow(AppOpsManager.OPSTR_PICTURE_IN_PICTURE, android.os.Process.myUid(), activity.packageName)
        if (mode != AppOpsManager.MODE_ALLOWED) return unavailable("Picture-in-Picture is disabled. Allow it in Android app settings to use it.")
        if (engine.player.playerError != null || engine.player.videoSize.width <= 0)
            return unavailable("Wait until the video is ready before entering Picture-in-Picture.")
        return try {
            activity.enterPictureInPictureMode(parameters()).also {
                if (!it) unavailable("Picture-in-Picture could not open. The current video has been kept.")
            }
        } catch (_: IllegalStateException) { unavailable("Picture-in-Picture cannot open right now. Please try again.") }
          catch (_: IllegalArgumentException) { unavailable("Picture-in-Picture is unavailable for this video window.") }
          catch (_: SecurityException) { unavailable("Picture-in-Picture is disabled in Android settings.") }
    }
    fun onModeChanged(value: Boolean) {
        if (released) return // A late callback from a closing window cannot re-enable its video.
        if (activity.isFinishing || activity.isDestroyed) { beginWindowClose(); return }
        active = value; engine.markPictureInPicture(value); if (value) message = null
    }
    private fun unavailable(text: String): Boolean { message = text; return false }
    private fun parameters(): PictureInPictureParams {
        val video = engine.player.videoSize
        val ratio = if (engine.record?.kind == MediaKind.VIDEO) pipAspectRatio(video.width, video.height, video.pixelWidthHeightRatio) else windowAspectRatio
        val playing = engine.player.playWhenReady && engine.player.playbackState != Player.STATE_ENDED
        val action = if (playing) PipTransportReceiver.PAUSE else PipTransportReceiver.PLAY
        val control = remoteAction(action, if (playing) "Pause" else "Play",
            if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)
        actions = if (activity.maxNumPictureInPictureActions >= 3 && engine.player.isCurrentMediaItemSeekable)
            listOf(remoteAction(PipTransportReceiver.BACK,"Back 10 seconds",android.R.drawable.ic_media_rew),
                control,remoteAction(PipTransportReceiver.FORWARD,"Forward 10 seconds",android.R.drawable.ic_media_ff))
            else listOf(control)
        windowAspectRatio = ratio
        return PictureInPictureParams.Builder().setAspectRatio(Rational((ratio * 10_000).roundToInt().coerceIn(4185,23900), 10_000))
            .setActions(actions).apply {
                if (Build.VERSION.SDK_INT >= 31) { setAutoEnterEnabled(false); setSeamlessResizeEnabled(true) }
            }.build()
    }
    private fun remoteAction(action: String, label: String, icon: Int): RemoteAction {
        val intent = PendingIntent.getBroadcast(activity, action.hashCode(),
            Intent(activity,PipTransportReceiver::class.java).setAction(action), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return RemoteAction(Icon.createWithResource(activity,icon),label,label,intent)
    }
    private fun updateParameters() {
        if (released || activity.isFinishing || activity.isDestroyed) return
        if ((!active && !supportsLocalVideoPip(engine.record)) || !activity.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return
        try { activity.setPictureInPictureParams(parameters()) }
        catch (_: IllegalStateException) { /* Window is leaving; keep the playback session. */ }
        catch (_: IllegalArgumentException) { /* Device rejected window parameters; explicit entry reports failure. */ }
        catch (_: SecurityException) { /* Permission changed; explicit entry reports disabled PiP. */ }
    }
    fun beginWindowClose() { release(); engine.markPictureInPicture(false) }
    fun release() {
        if (released) return
        released = true
        engine.player.removeListener(listener)
    }
}
