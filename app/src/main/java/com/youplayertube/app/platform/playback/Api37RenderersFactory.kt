package com.youplayertube.app.platform.playback

import android.content.Context
import android.os.Handler
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer
import androidx.media3.exoplayer.video.VideoRendererEventListener

@OptIn(UnstableApi::class)
internal fun modernPlayerBuilder(context: Context): ExoPlayer.Builder {
    val factory = if (Build.VERSION.SDK_INT >= 37) Api37RenderersFactory(context)
        else DefaultRenderersFactory(context)
    // API36/37 can release the async codec during PiP window destruction while
    // queued surface/buffer operations still target it. Use Media3's supported
    // synchronous adapter on these versions; keep the same player/audio/position.
    factory.forceDisableMediaCodecAsynchronousQueueing()
    return ExoPlayer.Builder(context,factory)
}

/** Media3 1.8/API37: detachOutputSurface can reach an already released codec on PiP close.
 * Use Media3's existing placeholder-surface path, retaining its decoder/security checks.
 * This factory is selected only on API37+; older Android uses the unmodified factory.
 */
@OptIn(UnstableApi::class)
internal class Api37RenderersFactory(context: Context) : DefaultRenderersFactory(context) {
    override fun buildVideoRenderers(context: Context, extensionRendererMode: Int,
        mediaCodecSelector: MediaCodecSelector, enableDecoderFallback: Boolean,
        eventHandler: Handler, eventListener: VideoRendererEventListener,
        allowedVideoJoiningTimeMs: Long, out: ArrayList<Renderer>) {
        // No decoder extensions are installed. Preserve the pinned factory's defaults.
        check(extensionRendererMode == EXTENSION_RENDERER_MODE_OFF)
        val builder = MediaCodecVideoRenderer.Builder(context)
            .setCodecAdapterFactory(getCodecAdapterFactory())
            .setMediaCodecSelector(mediaCodecSelector)
            .setAllowedJoiningTimeMs(allowedVideoJoiningTimeMs)
            .setEnableDecoderFallback(enableDecoderFallback)
            .setEventHandler(eventHandler).setEventListener(eventListener)
            .setMaxDroppedFramesToNotify(50)
        out.add(object : MediaCodecVideoRenderer(builder) {
            override fun shouldUseDetachedSurface(codecInfo: MediaCodecInfo): Boolean = false
        })
    }
}
