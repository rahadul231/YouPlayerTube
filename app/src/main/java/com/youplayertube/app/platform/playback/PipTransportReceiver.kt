package com.youplayertube.app.platform.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.youplayertube.app.YouPlayerTubeApplication
import com.youplayertube.app.domain.supportsLocalVideoPip

/** Explicit immutable PiP actions control only the already-active local video. */
class PipTransportReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val engine = (context.applicationContext as YouPlayerTubeApplication).container.playback
        if (!engine.pictureInPicture || !supportsLocalVideoPip(engine.record)) return
        when (intent.action) {
            PLAY -> engine.playFromControl()
            PAUSE -> engine.player.pause()
            BACK -> engine.seekBack()
            FORWARD -> engine.seekForward()
        }
    }
    companion object {
        const val BACK = "com.youplayertube.app.PIP_BACK"
        const val FORWARD = "com.youplayertube.app.PIP_FORWARD"
        const val PLAY = "com.youplayertube.app.PIP_PLAY"
        const val PAUSE = "com.youplayertube.app.PIP_PAUSE"
    }
}
