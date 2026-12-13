package com.youplayertube.app.domain

/** PiP is a native-video capability, never inherited by provider references or audio. */
fun supportsLocalVideoPip(record: MediaRecord?): Boolean =
    record?.kind == MediaKind.VIDEO && record.source is LocalUri

/** Android's PiP aspect range. The inner video remains FIT for extreme shapes. */
fun pipAspectRatio(width: Int, height: Int, pixelRatio: Float = 1f): Float {
    if (width <= 0 || height <= 0 || !pixelRatio.isFinite() || pixelRatio <= 0) return 16f / 9f
    return (width.toFloat() * pixelRatio / height).coerceIn(1f / 2.39f, 2.39f)
}
