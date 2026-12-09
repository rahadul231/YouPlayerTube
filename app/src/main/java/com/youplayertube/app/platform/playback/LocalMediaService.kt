package com.youplayertube.app.platform.playback

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.*
import androidx.media3.common.Player
import com.youplayertube.app.MainActivity
import com.youplayertube.app.YouPlayerTubeApplication

/** OS media session/foreground notification for the one shared local-media engine. */
class LocalMediaService : Service() {
    private val engine get() = (application as YouPlayerTubeApplication).container.playback
    private lateinit var mediaSession: MediaSession
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) { update() }
    }
    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL,"Local media playback",NotificationManager.IMPORTANCE_LOW))
        mediaSession = MediaSession(this,"YouPlayerTube local media").apply {
            setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
            setSessionActivity(openApp())
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() { if (engine.backgroundEnabled && engine.record != null) { engine.playFromControl(); update() } }
                override fun onPause() { engine.player.pause(); update() }
                override fun onSeekTo(pos: Long) { if (engine.record != null) engine.seekTo(pos) }
                override fun onStop() { stopPlayback() }
                override fun onCustomAction(action: String, extras: Bundle?) { if (action == STOP) stopPlayback() }
            },Handler(Looper.getMainLooper()))
            isActive = true
        }
        engine.player.addListener(listener)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) { stopPlayback(); return START_NOT_STICKY }
        if (!engine.backgroundEnabled || engine.record == null) { stopSelf(); return START_NOT_STICKY }
        if (intent?.action == PLAY) engine.playFromControl()
        if (intent?.action == PAUSE) engine.player.pause()
        val notification = notification()
        if (Build.VERSION.SDK_INT >= 29) startForeground(ID,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(ID,notification)
        update()
        return START_NOT_STICKY // Never resume after force-stop/process loss without user action.
    }
    // MediaStyle notifications attached to an active media session are exempt from Android13 POST_NOTIFICATIONS.
    @android.annotation.SuppressLint("NotificationPermission")
    private fun update() {
        if (!engine.backgroundEnabled || engine.record == null) { stopSelf(); return }
        val p = engine.player
        mediaSession.setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,engine.record!!.title)
            .putLong(MediaMetadata.METADATA_KEY_DURATION,p.duration.coerceAtLeast(0)).build())
        val state = when {
            p.playerError != null -> PlaybackState.STATE_ERROR
            !p.playWhenReady -> PlaybackState.STATE_PAUSED
            p.playbackState == Player.STATE_BUFFERING -> PlaybackState.STATE_BUFFERING
            p.isPlaying -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        mediaSession.setPlaybackState(PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP or PlaybackState.ACTION_SEEK_TO)
            .addCustomAction(STOP,"Stop",android.R.drawable.ic_menu_close_clear_cancel)
            .setState(state,p.currentPosition.coerceAtLeast(0),if(p.isPlaying) 1f else 0f).build())
        getSystemService(NotificationManager::class.java).notify(ID,notification())
    }
    private fun notification(): Notification {
        val playing = engine.player.playWhenReady && engine.player.playbackState != Player.STATE_ENDED
        return Notification.Builder(this,CHANNEL)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(engine.record?.title ?: "Local media")
            .setContentText(if (engine.player.playerError != null) "Unable to play this file" else if (playing) "Playing local media" else "Paused")
            .setContentIntent(openApp()).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(Notification.MediaStyle().setMediaSession(mediaSession.sessionToken).setShowActionsInCompactView(0,1))
            .addAction(Notification.Action.Builder(if(playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if(playing) "Pause" else "Play",action(if(playing) PAUSE else PLAY)).build())
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Stop",action(STOP)).build())
            .setOngoing(playing).setDeleteIntent(action(STOP)).build()
    }
    private fun openApp() = PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun action(name: String) = PendingIntent.getService(this,name.hashCode(),Intent(this,LocalMediaService::class.java).setAction(name),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun stopPlayback() { engine.close(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
    override fun onDestroy() {
        engine.player.removeListener(listener)
        mediaSession.isActive=false; mediaSession.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
    override fun onBind(intent: Intent?) = null
    companion object {
        const val ID=307
        const val CHANNEL="local_media"
        const val STOP="com.youplayertube.app.STOP_LOCAL_PLAYBACK"
        const val PLAY="com.youplayertube.app.PLAY_LOCAL"
        const val PAUSE="com.youplayertube.app.PAUSE_LOCAL"
    }
}
