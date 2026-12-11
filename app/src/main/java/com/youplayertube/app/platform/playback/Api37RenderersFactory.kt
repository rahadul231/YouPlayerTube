package com.youplayertube.app.platform.playback

import android.content.Context
import android.os.Handler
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
internal fun api37PlayerBuilder(context: Context): ExoPlayer.Builder =
    ExoPlayer.Builder(context,Api37RenderersFactory(context))

/** Media3 1.8/API37: detachOutputSurface can reach an already released codec on PiP close.
 * Use Media3's existing placeholder-surface path, retaining its decoder/security checks.
 * This factory is selected only on API37+; older Android uses the unmodified factory.
 * Revalidate/remove on a Media3 upgrade only after playing/paused PiP close/reopen,
 * background-window and queue checks pass; this hook is an unstable Media3 API.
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
