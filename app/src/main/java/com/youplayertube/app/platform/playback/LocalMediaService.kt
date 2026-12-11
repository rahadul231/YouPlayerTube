package com.youplayertube.app.platform.playback

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.MediaDescription
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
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
    private val scope = CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    // System callbacks can arrive after a reorder/removal. Stable monotonic IDs
    // prevent an old queue selection from targeting the item now at that index.
    private val queueIds = linkedMapOf<String,Long>()
    private var nextQueueId = 1L
    private val notificationHandler = Handler(Looper.getMainLooper())
    private var foregroundStarted = false
    private var notificationPending = false
    private var lastNotificationAt = 0L
    // Native playlist changes can emit several events within one frame. Android
    // rate-limits notification writes; coalesce them so the final title/actions win.
    @android.annotation.SuppressLint("NotificationPermission") // Active MediaStyle session exemption.
    private val postNotification = Runnable {
        notificationPending = false
        if (foregroundStarted && engine.backgroundEnabled && engine.record != null) {
            getSystemService(NotificationManager::class.java).notify(ID,notification())
            lastNotificationAt = SystemClock.elapsedRealtime()
        }
    }
    private fun scheduleNotification() {
        if (!foregroundStarted || notificationPending) return
        notificationPending = true
        val delay = (400L - (SystemClock.elapsedRealtime()-lastNotificationAt)).coerceAtLeast(0)
        notificationHandler.postDelayed(postNotification,delay)
    }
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
                override fun onSkipToNext() { engine.next(); update() }
                override fun onSkipToPrevious() { engine.previous(); update() }
                override fun onSkipToQueueItem(id: Long) {
                    queueIds.entries.firstOrNull { it.value == id }?.key?.let { engine.jumpTo(it,engine.playingIntent) }
                    update()
                }
                override fun onStop() { stopPlayback() }
                override fun onCustomAction(action: String, extras: Bundle?) { if (action == STOP) stopPlayback() }
            },Handler(Looper.getMainLooper()))
            isActive = true
        }
        engine.player.addListener(listener)
        scope.launch { engine.queue.collect { update() } }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) { stopPlayback(); return START_NOT_STICKY }
        if (!engine.backgroundEnabled || engine.record == null) { stopSelf(); return START_NOT_STICKY }
        if (intent?.action == PLAY) engine.playFromControl()
        if (intent?.action == PAUSE) engine.pause()
        if (intent?.action == NEXT) engine.next()
        if (intent?.action == PREVIOUS) engine.previous()
        if (!foregroundStarted) {
            val notification = notification()
            if (Build.VERSION.SDK_INT >= 29) startForeground(ID,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            else startForeground(ID,notification)
            foregroundStarted = true
            lastNotificationAt = SystemClock.elapsedRealtime()
        }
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
        val entries = engine.queue.value.items
        queueIds.keys.retainAll(entries.map { it.id }.toSet())
        mediaSession.setQueue(entries.map { item ->
            val id = queueIds.getOrPut(item.id) { nextQueueId++ }
            MediaSession.QueueItem(MediaDescription.Builder().setMediaId(item.id).setTitle(item.title).build(),id)
        })
        mediaSession.setQueueTitle("Playback queue")
        var actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP or PlaybackState.ACTION_SEEK_TO or PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM
        if (engine.hasNext) actions = actions or PlaybackState.ACTION_SKIP_TO_NEXT
        if (engine.hasPrevious) actions = actions or PlaybackState.ACTION_SKIP_TO_PREVIOUS
        mediaSession.setPlaybackState(PlaybackState.Builder()
            .setActions(actions)
            .setActiveQueueItemId(queueIds[engine.currentId] ?: -1L)
            .addCustomAction(STOP,"Stop",android.R.drawable.ic_menu_close_clear_cancel)
            .setState(state,p.currentPosition.coerceAtLeast(0),if(p.isPlaying) 1f else 0f).build())
        scheduleNotification()
    }
    private fun notification(): Notification {
        val playing = engine.player.playWhenReady && engine.player.playbackState != Player.STATE_ENDED
        val actions = mutableListOf<Notification.Action>()
        if (engine.hasPrevious) actions += Notification.Action.Builder(android.R.drawable.ic_media_previous,"Previous",action(PREVIOUS)).build()
        actions += Notification.Action.Builder(if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            if (playing) "Pause" else "Play",action(if (playing) PAUSE else PLAY)).build()
        if (engine.hasNext) actions += Notification.Action.Builder(android.R.drawable.ic_media_next,"Next",action(NEXT)).build()
        actions += Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Stop",action(STOP)).build()
        val queue = engine.queue.value
        val status = if (engine.player.playerError != null) "Unable to play this file" else if (playing) "Playing" else "Paused"
        val builder = Notification.Builder(this,CHANNEL)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(engine.record?.title ?: "Local media")
            .setContentText("${queue.currentIndex+1} of ${queue.items.size} · $status")
            .setContentIntent(openApp()).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(Notification.MediaStyle().setMediaSession(mediaSession.sessionToken)
                .setShowActionsInCompactView(*actions.indices.take(3).toIntArray()))
            .setOngoing(playing).setDeleteIntent(action(STOP))
        actions.forEach { builder.addAction(it) }
        return builder.build()
    }

    private fun openApp() = PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun action(name: String) = PendingIntent.getService(this,name.hashCode(),Intent(this,LocalMediaService::class.java).setAction(name),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun stopPlayback() { engine.close(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
    override fun onDestroy() {
        scope.cancel()
        foregroundStarted = false
        notificationHandler.removeCallbacksAndMessages(null)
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
        const val NEXT="com.youplayertube.app.NEXT_LOCAL"
        const val PREVIOUS="com.youplayertube.app.PREVIOUS_LOCAL"
    }
}
