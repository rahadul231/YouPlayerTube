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
internal fun modernPlayerBuilder(context: Context): ExoPlayer.Builder {
    return ExoPlayer.Builder(context,ModernRenderersFactory(context))
}

/** Media3 1.8/API36+: surface changes can target an already released codec on PiP close.
 * Use Media3's codec-recreation fallback, rather than set/detachOutputSurface.
 * It retains the same player, audio, position and normal decoder/security checks.
 * Android26–35 keeps the unmodified factory; review this adapter on Media3 upgrades.
 */
@OptIn(UnstableApi::class)
internal class ModernRenderersFactory(context: Context) : DefaultRenderersFactory(context) {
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
            override fun codecNeedsSetOutputSurfaceWorkaround(name: String): Boolean = true
        })
    }
}
